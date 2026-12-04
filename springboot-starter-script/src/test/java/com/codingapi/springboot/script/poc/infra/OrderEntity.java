package com.codingapi.springboot.script.poc.infra;

import com.codingapi.springboot.script.persistence.GroovyScriptField;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * POC 演示 JPA 实体：脚本字段声明为 {@link GroovyScriptField}，数据库列只存 key
 *
 * <p>字段类型本身就是「需要按脚本处理」的显式标识，转换由框架的
 * {@code GroovyScriptFieldConverter} 自动完成，业务不需要写转换代码。</p>
 */
@Getter
@Setter
@Entity
@Table(name = "poc_order")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String name;

    /**
     * 脚本字段：数据库列 rule_key 存 key，属性上是脚本持久化对象
     */
    @Column(name = "rule_key", length = 128)
    private GroovyScriptField rule;

    /**
     * 更新脚本正文：沿用已落库的 key，未落库时由框架生成
     */
    public void changeRule(String content) {
        this.rule = GroovyScriptField.carry(this.rule, content);
    }

    /**
     * 脚本正文
     */
    public String getRuleContent() {
        return this.rule == null ? "" : this.rule.getContent();
    }
}
