package com.codingapi.springboot.script.persistence;

import lombok.Getter;

/**
 * 脚本持久化仓库上下文
 *
 * <p>默认使用 {@link GroovyScriptRepositoryImpl}；非 JPA 的持久化实现（文档库、缓存库等）
 * 可以通过 {@link #setRepository(GroovyScriptRepository)} 替换为自己的实现。</p>
 */
public class GroovyScriptPersistenceContext {

    @Getter
    private final static GroovyScriptPersistenceContext instance = new GroovyScriptPersistenceContext();

    private GroovyScriptRepository repository = new GroovyScriptRepositoryImpl();

    private GroovyScriptPersistenceContext() {
    }

    /**
     * 替换脚本持久化仓库实现，入参为 null 时回退为默认实现
     *
     * @param repository 脚本持久化仓库
     */
    public void setRepository(GroovyScriptRepository repository) {
        this.repository = (repository == null) ? new GroovyScriptRepositoryImpl() : repository;
    }

    /**
     * 保存脚本正文
     *
     * @param key     已有 key，null 表示新建
     * @param content 脚本正文
     * @return 最终使用的 key
     */
    public String save(String key, String content) {
        return this.repository.save(key, content);
    }

    /**
     * 按 key 读取脚本正文
     *
     * @param key 脚本 key
     * @return 脚本正文，不存在时返回空串
     */
    public String getScript(String key) {
        return this.repository.getScript(key);
    }
}
