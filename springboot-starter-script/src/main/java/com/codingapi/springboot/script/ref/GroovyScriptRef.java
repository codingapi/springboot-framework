package com.codingapi.springboot.script.ref;

import com.codingapi.springboot.script.GroovyScript;
import lombok.Getter;
import lombok.Setter;

/**
 * 脚本值对象：承载脚本正文，key 仅作为持久化细节存在
 *
 * <p>生命周期约定：</p>
 * <ul>
 *     <li>新建：{@link #of(String)}，key 为空，处于「未落库」状态；</li>
 *     <li>落库：{@link #persist(GroovyScriptKeyGenerator)}，key 为空时生成，非空时复用；</li>
 *     <li>修改：直接改正文后再次 persist，key 保持不变，覆盖同一份存储；</li>
 *     <li>还原：{@link #of(String, String)}，由基础设施层把库中的 key 与正文组装成值对象。</li>
 * </ul>
 *
 * <p>因此业务对象在内存中始终持有脚本正文，落库那一刻才转换为 key，读取时再还原为正文。</p>
 */
@Getter
public class GroovyScriptRef {

    /**
     * 脚本唯一编码，null 表示尚未落库
     */
    private String key;

    /**
     * 脚本内容
     */
    @Setter
    private String script;

    /**
     * 脚本描述信息
     */
    @Setter
    private String description;

    /**
     * 脚本函数名称
     */
    @Setter
    private String method;

    /**
     * 返回数据类型
     */
    @Setter
    private Class<?> returnType;

    private GroovyScriptRef(String key, String script) {
        this.key = key;
        this.script = script;
    }

    /**
     * 新建脚本（尚未落库）
     *
     * @param script 脚本内容
     * @return 脚本值对象
     */
    public static GroovyScriptRef of(String script) {
        return new GroovyScriptRef(null, script);
    }

    /**
     * 还原脚本（已落库）
     *
     * @param key    脚本唯一编码
     * @param script 脚本内容
     * @return 脚本值对象
     */
    public static GroovyScriptRef of(String key, String script) {
        return new GroovyScriptRef(key, script);
    }

    /**
     * 是否尚未落库
     */
    public boolean isNew() {
        return this.key == null;
    }

    /**
     * 使用默认策略落库
     *
     * @return 脚本 key
     */
    public String persist() {
        return persist(GroovyScriptKeyGenerator.uuid());
    }

    /**
     * 落库：key 为空时生成，非空时复用同一 key 覆盖内容
     *
     * @param keyGenerator key 生成策略，仅在首次落库时生效
     * @return 脚本 key
     */
    public synchronized String persist(GroovyScriptKeyGenerator keyGenerator) {
        if (this.key == null) {
            this.key = keyGenerator.generate();
        }
        this.toGroovyScript().save();
        return this.key;
    }

    /**
     * 转换为框架脚本对象，供基础设施层执行或持久化
     *
     * @return 脚本对象
     */
    public GroovyScript toGroovyScript() {
        return GroovyScript.builder(this.key)
                .script(this.script)
                .description(this.description)
                .method(this.method)
                .returnType(this.returnType)
                .build();
    }
}
