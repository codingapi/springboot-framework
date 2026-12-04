package com.codingapi.springboot.script.poc.infra;

import com.codingapi.springboot.script.poc.domain.Order;
import com.codingapi.springboot.script.poc.domain.OrderRepository;

/**
 * POC 演示：持久化层只做「脚本正文 <-> 脚本持久化对象」的搬运，key 的生成与复用完全由框架处理
 */
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    public OrderRepositoryImpl(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }

    @Override
    public void save(Order order) {
        OrderEntity entity = order.getId() > 0
                ? orderJpaRepository.findById(order.getId()).orElseGet(OrderEntity::new)
                : new OrderEntity();
        entity.setName(order.getName());
        // 已有 key 沿用时不需要额外查询；新建时由框架在落库时生成
        entity.changeRule(order.getRule());

        OrderEntity saved = orderJpaRepository.save(entity);
        order.setId(saved.getId());
    }

    @Override
    public Order getOrder(long id) {
        OrderEntity entity = orderJpaRepository.findById(id).orElse(null);
        if (entity == null) {
            return null;
        }
        return new Order(entity.getId(), entity.getName(), entity.getRuleContent());
    }
}
