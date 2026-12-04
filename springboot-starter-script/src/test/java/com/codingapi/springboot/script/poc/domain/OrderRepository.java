package com.codingapi.springboot.script.poc.domain;

/**
 * POC 演示领域仓储接口，由基础设施层实现
 */
public interface OrderRepository {

    void save(Order order);

    Order getOrder(long id);
}
