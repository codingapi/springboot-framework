package com.codingapi.springboot.script.persistence;

/**
 * 脚本持久化仓库抽象：对外只暴露「脚本正文」，内部负责 key 的生成、复用与存储
 *
 * <p>JPA 场景由 {@link GroovyScriptFieldConverter} 委托本仓库实现；
 * 非 JPA 场景（文档库、缓存库、自定义表结构等）可直接通过
 * {@link GroovyScriptPersistenceContext} 使用同一套能力，无需自己处理 key。</p>
 */
public interface GroovyScriptRepository {

    /**
     * 保存脚本正文
     *
     * @param key     已有 key，null 表示新建
     * @param content 脚本正文
     * @return 最终使用的 key
     */
    String save(String key, String content);

    /**
     * 按 key 读取脚本正文
     *
     * @param key 脚本 key
     * @return 脚本正文，不存在时返回空串
     */
    String getScript(String key);
}
