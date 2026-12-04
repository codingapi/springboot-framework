package com.codingapi.springboot.script.poc.infra;

import com.codingapi.springboot.script.GroovyScript;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;

/**
 * POC 演示：持久化层的脚本 key 生命周期
 *
 * <p>key 为空（新建）时按业务策略生成，key 非空（更新）时复用并覆盖内容；
 * 读写都直接走脚本仓储，不经过运行时缓存。</p>
 */
public class OrderScriptStore {

    private final OrderScriptKeyGenerator keyGenerator;

    public OrderScriptStore(OrderScriptKeyGenerator keyGenerator) {
        this.keyGenerator = keyGenerator;
    }

    /**
     * 保存脚本内容，返回对应的 key
     *
     * @param orderId 业务主键
     * @param key     已有 key，新建时为空
     * @param script  脚本正文
     * @return 最终使用的 key
     */
    public String save(long orderId, String key, String script) {
        String targetKey = (key == null || key.isBlank()) ? keyGenerator.generate(orderId) : key;
        GroovyScript.builder(targetKey).script(script).build().save();
        return targetKey;
    }

    /**
     * 按 key 读取脚本正文
     *
     * @param key 脚本 key
     * @return 脚本正文，不存在时返回空串
     */
    public String getScript(String key) {
        if (key == null || key.isBlank()) {
            return "";
        }
        GroovyScript groovyScript = GroovyScriptRepositoryContext.getInstance().get(key);
        return groovyScript == null ? "" : groovyScript.getScript();
    }
}
