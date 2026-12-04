package com.codingapi.springboot.script.poc;

import com.codingapi.springboot.script.poc.domain.Order;
import com.codingapi.springboot.script.poc.domain.OrderRepository;
import com.codingapi.springboot.script.poc.infra.OrderJpaRepository;
import com.codingapi.springboot.script.poc.infra.OrderRepositoryImpl;
import com.codingapi.springboot.script.poc.infra.OrderScriptKeyGenerator;
import com.codingapi.springboot.script.poc.infra.OrderScriptStore;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * POC：验证「业务表存 key、领域对象存正文」的双向转换
 *
 * <p>框架侧不改任何代码，key 生命周期完全由持久化层承担。</p>
 */
@DataJpaTest
class GroovyScriptPersistPocTest {

    private static final String TABLE = "poc_order";

    private static final String COLUMN = "rule_key";

    @Autowired
    private OrderJpaRepository orderJpaRepository;

    @Autowired
    private EntityManager entityManager;

    private final List<String> keys = new ArrayList<>();

    @AfterEach
    void tearDown() {
        for (String key : keys) {
            GroovyScriptRepositoryContext.getInstance().delete(key);
        }
        keys.clear();
    }

    @Test
    void saveShouldStoreKeyInsteadOfScriptContent() {
        String script = "def run(){ return 1 }";
        OrderRepository repository = repository(OrderScriptKeyGenerator.byOrderId());

        Order order = Order.create("订单A", script);
        repository.save(order);
        entityManager.flush();

        String storedKey = rawColumn(order.getId());
        keys.add(storedKey);

        assertNotNull(storedKey);
        assertNotEquals(script, storedKey);
        assertEquals(script, new OrderScriptStore(OrderScriptKeyGenerator.byOrderId()).getScript(storedKey));
    }

    @Test
    void keyShouldBeDecidedByBusinessStrategy() {
        OrderRepository repository = repository(OrderScriptKeyGenerator.byOrderId());

        Order order = Order.create("订单B", "return 2;");
        repository.save(order);
        entityManager.flush();

        String storedKey = rawColumn(order.getId());
        keys.add(storedKey);

        assertEquals("demo-order-" + order.getId() + "-rule", storedKey);
    }

    @Test
    void loadShouldAssembleScriptContentIntoDomainObject() {
        String script = "def run(){ return 3 }";
        OrderRepository repository = repository(OrderScriptKeyGenerator.byOrderId());

        Order order = Order.create("订单C", script);
        repository.save(order);
        entityManager.flush();
        keys.add(rawColumn(order.getId()));

        entityManager.clear();
        Order loaded = repository.getOrder(order.getId());

        assertNotNull(loaded);
        assertEquals(script, loaded.getRule());
    }

    @Test
    void updateShouldReusePreviousKeyAndOnlyChangeContent() {
        OrderRepository repository = repository(OrderScriptKeyGenerator.byOrderId());

        Order order = Order.create("订单D", "return 1;");
        repository.save(order);
        entityManager.flush();
        String key = rawColumn(order.getId());
        keys.add(key);

        entityManager.clear();
        Order loaded = repository.getOrder(order.getId());
        loaded.changeRule("return 2;");
        repository.save(loaded);
        entityManager.flush();

        // 业务表 key 不变，脚本内容被覆盖
        assertEquals(key, rawColumn(order.getId()));
        assertEquals("return 2;", new OrderScriptStore(OrderScriptKeyGenerator.byOrderId()).getScript(key));
    }

    @Test
    void updateShouldReuseKeyEvenWhenStrategyIsNotDeterministic() {
        OrderRepository repository = repository(orderId -> UUID.randomUUID().toString());

        Order order = Order.create("订单E", "return 1;");
        repository.save(order);
        entityManager.flush();
        String key = rawColumn(order.getId());
        keys.add(key);

        entityManager.clear();
        Order loaded = repository.getOrder(order.getId());
        loaded.changeRule("return 9;");
        repository.save(loaded);
        entityManager.flush();

        assertEquals(key, rawColumn(order.getId()));
        assertEquals("return 9;", new OrderScriptStore(orderId -> UUID.randomUUID().toString()).getScript(key));
    }

    private OrderRepository repository(OrderScriptKeyGenerator keyGenerator) {
        return new OrderRepositoryImpl(orderJpaRepository, new OrderScriptStore(keyGenerator));
    }

    /**
     * 直接读取数据库列，确认列里存的是 key 而不是脚本正文
     */
    private String rawColumn(long id) {
        Object value = entityManager
                .createNativeQuery("select " + COLUMN + " from " + TABLE + " where id = ?1")
                .setParameter(1, id)
                .getSingleResult();
        return value == null ? null : value.toString();
    }
}
