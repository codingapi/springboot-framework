package com.codingapi.springboot.script.persistence;

import com.codingapi.springboot.script.GroovyScript;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;

/**
 * 默认脚本持久化仓库实现：基于脚本仓储完成正文与 key 的映射
 *
 * <p>key 生命周期：key 为空时由 {@link GroovyScriptKeyGeneratorContext} 生成，非空时复用并覆盖内容。</p>
 */
public class GroovyScriptRepositoryImpl implements GroovyScriptRepository {

    /**
     * 保存脚本正文
     *
     * @param key     已有 key，null 表示新建
     * @param content 脚本正文
     * @return 最终使用的 key
     */
    @Override
    public String save(String key, String content) {
        String targetKey = (key == null || key.isBlank())
                ? GroovyScriptKeyGeneratorContext.getInstance().generate()
                : key;
        GroovyScript.builder(targetKey).script(content).build().save();
        return targetKey;
    }

    /**
     * 按 key 读取脚本正文
     *
     * @param key 脚本 key
     * @return 脚本正文，不存在时返回空串
     */
    @Override
    public String getScript(String key) {
        if (key == null || key.isBlank()) {
            return "";
        }
        GroovyScript groovyScript = GroovyScriptRepositoryContext.getInstance().get(key);
        return groovyScript == null ? "" : groovyScript.getScript();
    }
}
