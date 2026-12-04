package com.codingapi.springboot.script.ref;

import com.codingapi.springboot.script.GroovyScript;
import com.codingapi.springboot.script.cache.GroovyScriptCacheContext;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;
import com.codingapi.springboot.script.temp.TempGroovyScriptContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GroovyScriptRef 单元测试
 * 覆盖 key 生命周期（新建 / 首次生成 / 二次复用 / 还原）与本地缓存一致性
 */
class GroovyScriptRefTest {

    private final List<String> keys = new ArrayList<>();

    @AfterEach
    void tearDown() {
        for (String key : keys) {
            GroovyScriptRepositoryContext.getInstance().delete(key);
            GroovyScriptCacheContext.getInstance().remove(key);
            TempGroovyScriptContext.getInstance().remove(key);
        }
        keys.clear();
    }

    @Test
    void newRefShouldBeNewWithoutKey() {
        GroovyScriptRef ref = GroovyScriptRef.of("return 1;");

        assertTrue(ref.isNew());
        assertNull(ref.getKey());
        assertEquals("return 1;", ref.getScript());
    }

    @Test
    void persistShouldGenerateKeyAndSaveScript() {
        GroovyScriptRef ref = GroovyScriptRef.of("return 1;");
        ref.setDescription("desc");
        ref.setMethod("run");
        ref.setReturnType(Integer.class);

        String key = ref.persist();
        keys.add(key);

        assertNotNull(key);
        assertFalse(ref.isNew());
        assertEquals(key, ref.getKey());

        GroovyScript saved = GroovyScriptRepositoryContext.getInstance().get(key);
        assertNotNull(saved);
        assertEquals("return 1;", saved.getScript());
        assertEquals("desc", saved.getDescription());
        assertEquals("run", saved.getMethod());
        assertEquals(Integer.class, saved.getReturnType());
    }

    @Test
    void persistAgainShouldReuseKeyAndUpdateContent() {
        GroovyScriptRef ref = GroovyScriptRef.of("return 1;");
        String key = ref.persist();
        keys.add(key);

        ref.setScript("return 2;");
        String secondKey = ref.persist();

        assertEquals(key, secondKey);
        assertEquals("return 2;", GroovyScriptRepositoryContext.getInstance().get(key).getScript());
    }

    @Test
    void restoredRefShouldKeepKeyWhenContentChanged() {
        GroovyScriptRef origin = GroovyScriptRef.of("return 1;");
        String key = origin.persist();
        keys.add(key);

        // 模拟基础设施层从库中还原：key 已存在，正文来自脚本存储
        GroovyScriptRef restored = GroovyScriptRef.of(key, GroovyScriptCacheContext.getInstance().getScript(key));
        assertFalse(restored.isNew());

        restored.setScript("return 3;");
        assertEquals(key, restored.persist());
        assertEquals("return 3;", GroovyScriptRepositoryContext.getInstance().get(key).getScript());
    }

    @Test
    void persistShouldRefreshLocalCacheForSameKey() {
        GroovyScriptRef origin = GroovyScriptRef.of("return 1;");
        String key = origin.persist();
        keys.add(key);

        // 读取一次，让本地 LRU 缓存持有旧实例
        assertEquals("return 1;", GroovyScriptCacheContext.getInstance().getScript(key));

        // 另一个值对象（模拟另一业务对象/请求）修改了同一 key 的内容
        GroovyScriptRef another = GroovyScriptRef.of(key, "return 2;");
        another.persist();

        // 未刷新本地缓存时会读到旧内容
        assertEquals("return 2;", GroovyScriptCacheContext.getInstance().getScript(key));
    }

    @Test
    void customKeyGeneratorShouldBeUsedOnFirstPersist() {
        GroovyScriptRef ref = GroovyScriptRef.of("return 1;");

        String key = ref.persist(() -> "ref-custom-key");
        keys.add(key);

        assertEquals("ref-custom-key", key);
        assertNotNull(GroovyScriptRepositoryContext.getInstance().get("ref-custom-key"));
    }

    @Test
    void persistShouldClearLegacyTempScript() {
        GroovyScript temp = GroovyScript.builder("ref-temp-key").script("return 0;").build();
        temp.temp();
        assertNotNull(TempGroovyScriptContext.getInstance().getGroovyScript("ref-temp-key"));

        GroovyScriptRef ref = GroovyScriptRef.of("ref-temp-key", "return 1;");
        ref.persist();
        keys.add("ref-temp-key");

        assertNull(TempGroovyScriptContext.getInstance().getGroovyScript("ref-temp-key"));
        assertEquals("return 1;", GroovyScriptRepositoryContext.getInstance().get("ref-temp-key").getScript());
    }

    @Test
    void legacySaveShouldStillWorkAndRefreshLocalCache() {
        GroovyScript first = GroovyScript.builder("ref-legacy-key").script("return 1;").build();
        first.save();
        keys.add("ref-legacy-key");
        assertEquals("return 1;", GroovyScriptCacheContext.getInstance().getScript("ref-legacy-key"));

        GroovyScript second = GroovyScript.builder("ref-legacy-key").script("return 2;").build();
        second.save();

        assertEquals("return 2;", GroovyScriptCacheContext.getInstance().getScript("ref-legacy-key"));
    }

    @Test
    void legacyRemoveShouldInvalidateLocalCache() {
        GroovyScript script = GroovyScript.builder("ref-remove-key").script("return 1;").build();
        script.save();
        keys.add("ref-remove-key");
        assertNotNull(GroovyScriptCacheContext.getInstance().getGroovyScript("ref-remove-key"));

        script.remove();

        assertNull(GroovyScriptCacheContext.getInstance().getGroovyScript("ref-remove-key"));
    }
}
