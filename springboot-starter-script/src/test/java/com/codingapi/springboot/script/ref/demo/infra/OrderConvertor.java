package com.codingapi.springboot.script.ref.demo.infra;

import com.codingapi.springboot.script.ref.demo.domain.Order;

/**
 * 演示用装配器：领域对象 <-> JPA 实体
 *
 * <p>这里只做字段搬运，脚本内容的 key 转换交给 {@code GroovyScriptRefConverter} 在 JPA 落库/读取时完成。</p>
 */
public class OrderConvertor {

    public static OrderEntity convert(Order order) {
        if (order == null) {
            return null;
        }
        OrderEntity entity = new OrderEntity();
        entity.setId(order.getId());
        entity.setName(order.getName());
        entity.setRule(order.getRule());
        return entity;
    }

    public static Order convert(OrderEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Order(entity.getId(), entity.getName(), entity.getRule());
    }
}
