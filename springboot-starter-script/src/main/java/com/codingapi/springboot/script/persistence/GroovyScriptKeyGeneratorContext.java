package com.codingapi.springboot.script.persistence;

import lombok.Getter;

/**
 * 脚本 key 生成策略上下文
 *
 * <p>业务在启动时通过 {@link #setGenerator(GroovyScriptKeyGenerator)} 注入自己的策略，
 * 未注入时使用默认 UUID 策略。</p>
 */
public class GroovyScriptKeyGeneratorContext {

    @Getter
    private final static GroovyScriptKeyGeneratorContext instance = new GroovyScriptKeyGeneratorContext();

    private GroovyScriptKeyGenerator generator = GroovyScriptKeyGenerator.uuid();

    private GroovyScriptKeyGeneratorContext() {
    }

    /**
     * 替换 key 生成策略，入参为 null 时回退为默认 UUID 策略
     *
     * @param generator key 生成策略
     */
    public void setGenerator(GroovyScriptKeyGenerator generator) {
        this.generator = (generator == null) ? GroovyScriptKeyGenerator.uuid() : generator;
    }

    /**
     * 生成脚本 key
     *
     * @return 脚本唯一编码
     */
    public String generate() {
        return this.generator.generate();
    }
}
