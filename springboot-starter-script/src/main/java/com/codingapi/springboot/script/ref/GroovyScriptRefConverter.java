package com.codingapi.springboot.script.ref;

import com.codingapi.springboot.script.cache.GroovyScriptCacheContext;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 脚本字段的持久化转换器：数据库列存 key，实体属性是脚本正文
 *
 * <p>落库方向：{@link GroovyScriptRef#persist()} 幂等处理 key —— 值对象带着从库中读出的 key 时为「修改」，
 * 未带 key 时为「新建」，因此不需要在保存时额外查询上一次的 key。</p>
 *
 * <p>查询方向：按库中的 key 从脚本存储回填正文，业务对象拿到的是可直接执行的脚本内容。</p>
 *
 * <p>说明：本转换器由 JPA 实例化，不参与 Spring 依赖注入，因此使用框架既有的上下文单例访问脚本存储。</p>
 */
@Converter
public class GroovyScriptRefConverter implements AttributeConverter<GroovyScriptRef, String> {

    /**
     * 业务对象 -> 数据库列：内容转换为 key
     *
     * @param attribute 脚本值对象
     * @return 脚本 key
     */
    @Override
    public String convertToDatabaseColumn(GroovyScriptRef attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.persist();
    }

    /**
     * 数据库列 -> 业务对象：key 还原为正文
     *
     * @param dbData 脚本 key
     * @return 脚本值对象
     */
    @Override
    public GroovyScriptRef convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        String script = GroovyScriptCacheContext.getInstance().getScript(dbData);
        return GroovyScriptRef.of(dbData, script);
    }
}
