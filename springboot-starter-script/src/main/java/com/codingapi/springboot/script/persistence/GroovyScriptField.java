package com.codingapi.springboot.script.persistence;

import com.codingapi.springboot.script.GroovyScript;
import lombok.Getter;

/**
 * 脚本持久化对象：实体字段上是脚本对象，数据库列上是 key
 *
 * <p>实体字段声明为 {@code GroovyScriptField} 即可被 {@link GroovyScriptFieldConverter} 自动转换，
 * 业务侧不需要在转换器里处理 key，也不会因为字段是普通 String 而漏掉处理。</p>
 *
 * <p>key 生命周期：</p>
 * <ul>
 *     <li>业务已指定 key：{@link #of(String, String)}，落库直接使用业务 key；</li>
 *     <li>业务未指定 key：{@link #of(String)}，落库时由策略生成；</li>
 *     <li>更新：{@link #carry(GroovyScriptField, String)} 沿用上一版本的 key，只替换正文。</li>
 * </ul>
 */
@Getter
public class GroovyScriptField {

    /**
     * 脚本唯一编码，null 表示尚未落库
     */
    private String key;

    /**
     * 脚本正文
     */
    private String content;

    private GroovyScriptField(String key, String content) {
        this.key = key;
        this.content = content;
    }

    /**
     * 新建脚本（key 由框架按策略生成）
     *
     * @param content 脚本正文
     * @return 脚本持久化对象
     */
    public static GroovyScriptField of(String content) {
        return new GroovyScriptField(null, content);
    }

    /**
     * 业务指定 key 的脚本（或从库中还原）
     *
     * @param key     脚本唯一编码
     * @param content 脚本正文
     * @return 脚本持久化对象
     */
    public static GroovyScriptField of(String key, String content) {
        return new GroovyScriptField(key, content);
    }

    /**
     * 沿用上一版本已持久化的 key，替换脚本正文
     *
     * @param previous 上一版本，null 表示新建
     * @param content  新的脚本正文
     * @return 脚本持久化对象
     */
    public static GroovyScriptField carry(GroovyScriptField previous, String content) {
        if (previous == null) {
            return of(content);
        }
        return new GroovyScriptField(previous.key, content);
    }

    /**
     * 是否尚未落库
     */
    public boolean isNew() {
        return this.key == null;
    }

    /**
     * 落库：key 为空时生成，非空时复用同一 key 覆盖内容
     *
     * @param keyGenerator key 生成策略
     * @return 脚本 key
     */
    public String persist(GroovyScriptKeyGenerator keyGenerator) {
        if (this.key == null) {
            this.key = keyGenerator.generate();
        }
        GroovyScript.builder(this.key).script(this.content).build().save();
        return this.key;
    }
}
