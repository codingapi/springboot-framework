package com.codingapi.springboot.script.ref.demo.domain;

/**
 * 演示用领域仓储接口（由基础设施层实现）
 */
public interface OrderRepository {

    void save(Order order);

    Order getOrder(long id);
}
