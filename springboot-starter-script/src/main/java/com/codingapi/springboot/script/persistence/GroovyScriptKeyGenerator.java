package com.codingapi.springboot.script.persistence;

import java.util.UUID;

/**
 * 脚本 key 生成策略
 *
 * <p>业务可以先自行决定 key（{@link GroovyScriptField#of(String, String)}），
 * 只有业务未指定 key 时才由该策略兜底。默认 UUID。</p>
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
