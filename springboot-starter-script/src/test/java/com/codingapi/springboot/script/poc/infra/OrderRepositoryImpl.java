package com.codingapi.springboot.script.poc.infra;

import com.codingapi.springboot.script.poc.domain.Order;
import com.codingapi.springboot.script.poc.domain.OrderRepository;

/**
 * POC 演示：持久化层完成「脚本正文 <-> key」的转换
 *
 * <p>业务表只存 key；保存时先确定 key（更新复用实体上的 key，新建按业务策略生成），
 * 再按 key 覆盖脚本正文；查询时按 key 回填正文。</p>
 */
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    private final OrderScriptStore scriptStore;

    public OrderRepositoryImpl(OrderJpaRepository orderJpaRepository, OrderScriptStore scriptStore) {
        this.orderJpaRepository = orderJpaRepository;
        this.scriptStore = scriptStore;
    }

    @Override
    public void save(Order order) {
        OrderEntity entity = order.getId() > 0
                ? orderJpaRepository.findById(order.getId()).orElseGet(OrderEntity::new)
                : new OrderEntity();
        entity.setName(order.getName());

        if (entity.getId() == 0) {
            // 新建：先落库拿到主键，业务 key 策略依赖主键
            entity = orderJpaRepository.saveAndFlush(entity);
        }

        // 更新时实体上已有 key，直接复用；新建时为 null，由业务策略生成
        String key = scriptStore.save(entity.getId(), entity.getRuleKey(), order.getRule());
        entity.setRuleKey(key);

        OrderEntity saved = orderJpaRepository.save(entity);
        order.setId(saved.getId());
    }

    @Override
    public Order getOrder(long id) {
        OrderEntity entity = orderJpaRepository.findById(id).orElse(null);
        if (entity == null) {
            return null;
        }
        return new Order(entity.getId(), entity.getName(), scriptStore.getScript(entity.getRuleKey()));
    }
}
