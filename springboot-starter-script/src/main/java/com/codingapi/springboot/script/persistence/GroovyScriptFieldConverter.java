package com.codingapi.springboot.script.persistence;

import com.codingapi.springboot.script.GroovyScript;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 脚本字段转换器：数据库列存 key，实体属性是脚本持久化对象
 *
 * <p>标注 {@code autoApply = true}，实体字段只要是 {@link GroovyScriptField} 类型即自动生效，
 * 业务侧无需为每个字段写转换代码。</p>
 *
 * <p>读写直接走脚本仓储，不经过运行时缓存 —— 缓存用于脚本执行时的性能优化，不承担持久化缓冲。</p>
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
        return attribute.persist(GroovyScriptKeyGenerator.uuid());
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
        GroovyScript groovyScript = GroovyScriptRepositoryContext.getInstance().get(dbData);
        String content = groovyScript == null ? "" : groovyScript.getScript();
        return GroovyScriptField.of(dbData, content);
    }
}
