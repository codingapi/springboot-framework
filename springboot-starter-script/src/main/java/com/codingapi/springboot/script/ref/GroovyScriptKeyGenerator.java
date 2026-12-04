package com.codingapi.springboot.script.ref;

import java.util.UUID;

/**
 * 脚本 key 生成策略
 *
 * <p>默认使用 UUID。业务可按需替换为可用性更强的策略（例如按聚合根主键 + 字段名派生），
 * 从而让 key 具备确定性；注意内容摘要类策略不适用，否则「修改内容」会连带更换 key。</p>
 */
@FunctionalInterface
public interface GroovyScriptKeyGenerator {

    /**
     * 生成脚本 key
     *
     * @return 脚本唯一编码
     */
    String generate();

    /**
     * 默认策略：UUID（去掉分隔符）
     */
    static GroovyScriptKeyGenerator uuid() {
        return () -> UUID.randomUUID().toString().replace("-", "");
    }
}
