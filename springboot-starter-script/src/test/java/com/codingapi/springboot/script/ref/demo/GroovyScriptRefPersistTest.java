package com.codingapi.springboot.script.ref.demo;

import com.codingapi.springboot.script.cache.GroovyScriptCacheContext;
import com.codingapi.springboot.script.ref.GroovyScriptRef;
import com.codingapi.springboot.script.ref.demo.domain.Order;
import com.codingapi.springboot.script.ref.demo.domain.OrderRepository;
import com.codingapi.springboot.script.ref.demo.infra.OrderJpaRepository;
import com.codingapi.springboot.script.ref.demo.infra.OrderRepositoryImpl;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 脚本字段持久化 POC：验证「库中存 key、业务对象拿正文」的双向转换
 */
@DataJpaTest
class GroovyScriptRefPersistTest {

    private static final String TABLE = "demo_order";

    private static final String COLUMN = "rule_script";

    @Autowired
    private OrderJpaRepository orderJpaRepository;

    @Autowired
    private EntityManager entityManager;

    private final List<String> keys = new ArrayList<>();

    private OrderRepository repository() {
        return new OrderRepositoryImpl(orderJpaRepository);
    }

    @AfterEach
    void tearDown() {
        for (String key : keys) {
            GroovyScriptRepositoryContext.getInstance().delete(key);
            GroovyScriptCacheContext.getInstance().remove(key);
        }
        keys.clear();
    }

    @Test
    void saveShouldStoreKeyInDatabaseAndContentInScriptStore() {
        String script = "def run(){ return 1 }";
        Order order = Order.create("订单A", script);

        repository().save(order);
        entityManager.flush();

        String storedKey = rawColumn(order.getId());
        keys.add(storedKey);

        assertNotNull(storedKey);
        assertNotEquals(script, storedKey);
        assertEquals(script, GroovyScriptCacheContext.getInstance().getScript(storedKey));
    }

    @Test
    void loadShouldAssembleScriptContentIntoDomainObject() {
        String script = "def run(){ return 2 }";
        Order order = Order.create("订单B", script);
        repository().save(order);
        entityManager.flush();
        keys.add(rawColumn(order.getId()));

        // 清一级缓存，强制从数据库重新读取
        entityManager.clear();
        Order loaded = repository().getOrder(order.getId());

        assertNotNull(loaded);
        assertEquals(script, loaded.getRule().getScript());
        assertEquals(rawColumn(order.getId()), loaded.getRule().getKey());
    }

    @Test
    void updateShouldReusePreviousKeyAndOnlyChangeContent() {
        Order order = Order.create("订单C", "return 1;");
        repository().save(order);
        entityManager.flush();
        String key = rawColumn(order.getId());
        keys.add(key);

        entityManager.clear();
        Order loaded = repository().getOrder(order.getId());
        loaded.changeScript("return 2;");
        repository().save(loaded);
        entityManager.flush();

        // 库中 key 不变，脚本内容被覆盖
        assertEquals(key, rawColumn(order.getId()));
        assertEquals("return 2;", GroovyScriptCacheContext.getInstance().getScript(key));
    }

    @Test
    void detachedObjectWithoutPreviousKeyShouldCreateAnotherKey() {
        Order order = Order.create("订单D", "return 1;");
        repository().save(order);
        entityManager.flush();
        String key = rawColumn(order.getId());
        keys.add(key);

        // 反例：不先查库、直接 new 一个同主键的领域对象，值对象上没有 key，落库会新建一份脚本
        Order detached = new Order(order.getId(), "订单D", GroovyScriptRef.of("return 9;"));
        repository().save(detached);
        entityManager.flush();

        String newKey = rawColumn(order.getId());
        keys.add(newKey);

        assertNotEquals(key, newKey);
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
