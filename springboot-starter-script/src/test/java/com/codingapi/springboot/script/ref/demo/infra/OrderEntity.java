package com.codingapi.springboot.script.ref.demo.infra;

import com.codingapi.springboot.script.ref.GroovyScriptRef;
import com.codingapi.springboot.script.ref.GroovyScriptRefConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 演示用 JPA 实体：表中只存脚本 key，字段上是脚本正文
 */
@Getter
@Setter
@Entity
@Table(name = "demo_order")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String name;

    /**
     * 数据库列 rule_script 存 key；实体属性是脚本值对象（正文）
     */
    @Convert(converter = GroovyScriptRefConverter.class)
    @Column(name = "rule_script", length = 128)
    private GroovyScriptRef rule;
}
