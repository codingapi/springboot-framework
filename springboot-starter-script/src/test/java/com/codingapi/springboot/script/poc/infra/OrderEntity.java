package com.codingapi.springboot.script.poc.infra;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * POC 演示 JPA 实体：表中只存脚本 key，脚本正文不在业务表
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
     * 脚本 key，业务表中只保留引用
     */
    @Column(name = "rule_key", length = 128)
    private String ruleKey;
}
