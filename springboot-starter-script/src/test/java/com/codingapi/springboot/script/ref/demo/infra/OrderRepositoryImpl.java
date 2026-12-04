package com.codingapi.springboot.script.ref.demo.infra;

import com.codingapi.springboot.script.ref.demo.domain.Order;
import com.codingapi.springboot.script.ref.demo.domain.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 演示用仓储实现：落库/读取都经过装配器，脚本 key 的转换由 JPA 转换器完成
 */
@Repository
@AllArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    @Override
    public void save(Order order) {
        OrderEntity entity = orderJpaRepository.save(OrderConvertor.convert(order));
        order.setId(entity.getId());
    }

    @Override
    public Order getOrder(long id) {
        return OrderConvertor.convert(orderJpaRepository.findById(id).orElse(null));
    }
}
