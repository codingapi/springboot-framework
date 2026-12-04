package com.codingapi.springboot.script.poc.domain;

import lombok.Getter;

/**
 * POC 演示领域对象：带脚本的业务对象
 *
 * <p>领域层只保存脚本正文（String），不依赖脚本框架的任何类型，也不感知 key 与存储位置。</p>
 */
@Getter
public class Order {

    private long id;

    private final String name;

    private String rule;

    public Order(long id, String name, String rule) {
        this.id = id;
        this.name = name;
        this.rule = rule;
    }

    /**
     * 新建订单（脚本正文由领域自己决定怎么存）
     */
    public static Order create(String name, String rule) {
        return new Order(0, name, rule);
    }

    /**
     * 修改脚本正文
     */
    public void changeRule(String rule) {
        this.rule = rule;
    }

    public void setId(long id) {
        this.id = id;
    }
}
