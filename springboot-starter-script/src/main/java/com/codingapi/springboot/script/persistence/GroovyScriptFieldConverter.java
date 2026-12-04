package com.codingapi.springboot.script.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 脚本字段转换器：数据库列存 key，实体属性是脚本持久化对象
 *
 * <p>标注 {@code autoApply = true}，实体字段只要是 {@link GroovyScriptField} 类型即自动生效，
 * 业务侧无需为每个字段写转换代码。</p>
 *
 * <p>key 的生成、复用与内容存取都委托给 {@link GroovyScriptPersistenceContext}，
 * 因此非 JPA 的持久化实现可以复用同一套抽象，而不是绑死在 JPA 上。</p>
 */
@Converter(autoApply = true)
public class GroovyScriptFieldConverter implements AttributeConverter<GroovyScriptField, String> {

    /**
     * 落库：脚本持久化对象转换为 key
     *
     * @param attribute 脚本持久化对象
     * @return 脚本 key
     */
    @Override
    public String convertToDatabaseColumn(GroovyScriptField attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.persist();
    }

    /**
     * 读取：key 还原为脚本持久化对象
     *
     * @param dbData 脚本 key
     * @return 脚本持久化对象
     */
    @Override
    public GroovyScriptField convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        String content = GroovyScriptPersistenceContext.getInstance().getScript(dbData);
        return GroovyScriptField.of(dbData, content);
    }
}
