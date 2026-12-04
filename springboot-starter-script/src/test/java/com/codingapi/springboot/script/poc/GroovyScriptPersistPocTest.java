package com.codingapi.springboot.script.poc;

import com.codingapi.springboot.script.persistence.GroovyScriptField;
import com.codingapi.springboot.script.persistence.GroovyScriptKeyGeneratorContext;
import com.codingapi.springboot.script.persistence.GroovyScriptPersistenceContext;
import com.codingapi.springboot.script.persistence.GroovyScriptRepository;
import com.codingapi.springboot.script.poc.domain.Order;
import com.codingapi.springboot.script.poc.domain.OrderRepository;
import com.codingapi.springboot.script.poc.infra.OrderEntity;
import com.codingapi.springboot.script.poc.infra.OrderJpaRepository;
import com.codingapi.springboot.script.poc.infra.OrderRepositoryImpl;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * POC：验证「数据库列存 key、实体字段是脚本对象、领域对象是正文」的自动转换
 *
 * <p>实体字段类型为 {@link GroovyScriptField}，转换由框架的 autoApply 转换器完成，
 * 业务侧没有针对 key 的代码。</p>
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
        Order order = Order.create("订单A", script);

        repository().save(order);
        entityManager.flush();

        String storedKey = rawColumn(order.getId());
        keys.add(storedKey);

        assertNotNull(storedKey);
        assertNotEquals(script, storedKey);
        assertEquals(script, GroovyScriptRepositoryContext.getInstance().get(storedKey).getScript());
    }

    @Test
    void loadShouldAssembleScriptContentIntoDomainObject() {
        String script = "def run(){ return 2 }";
        Order order = Order.create("订单B", script);
        repository().save(order);
        entityManager.flush();
        keys.add(rawColumn(order.getId()));

        entityManager.clear();
        Order loaded = repository().getOrder(order.getId());

        assertNotNull(loaded);
        assertEquals(script, loaded.getRule());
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
        loaded.changeRule("return 2;");
        repository().save(loaded);
        entityManager.flush();

        // 列里的 key 不变，脚本内容被覆盖
        assertEquals(key, rawColumn(order.getId()));
        assertEquals("return 2;", GroovyScriptRepositoryContext.getInstance().get(key).getScript());
    }

    @Test
    void businessSuppliedKeyShouldBeUsedDirectly() {
        OrderEntity entity = new OrderEntity();
        entity.setName("订单D");
        entity.setRule(GroovyScriptField.of("business-rule-key", "return 3;"));
        orderJpaRepository.saveAndFlush(entity);
        keys.add("business-rule-key");

        // 业务给的 key 优先级高于框架生成策略
        assertEquals("business-rule-key", rawColumn(entity.getId()));
        assertEquals("return 3;", GroovyScriptRepositoryContext.getInstance().get("business-rule-key").getScript());
    }

    @Test
    void nullScriptFieldShouldStayNull() {
        OrderEntity entity = new OrderEntity();
        entity.setName("订单E");
        orderJpaRepository.saveAndFlush(entity);

        assertNull(rawColumn(entity.getId()));

        entityManager.clear();
        OrderEntity loaded = orderJpaRepository.findById(entity.getId()).orElseThrow();
        assertNull(loaded.getRule());
    }

    @Test
    void keyGeneratorShouldBeReplaceableThroughContext() {
        GroovyScriptKeyGeneratorContext.getInstance().setGenerator(() -> "context-generated-key");
        try {
            Order order = Order.create("订单F", "return 4;");
            repository().save(order);
            entityManager.flush();
            keys.add(rawColumn(order.getId()));

            // 业务注入的策略优先于默认 UUID
            assertEquals("context-generated-key", rawColumn(order.getId()));
        } finally {
            GroovyScriptKeyGeneratorContext.getInstance().setGenerator(null);
        }
    }

    @Test
    void nonJpaPersistenceShouldReuseRepositoryAbstraction() {
        Map<String, String> documents = new HashMap<>();
        GroovyScriptPersistenceContext.getInstance().setRepository(new GroovyScriptRepository() {
            @Override
            public String save(String key, String content) {
                String targetKey = (key == null) ? "document-" + documents.size() : key;
                documents.put(targetKey, content);
                return targetKey;
            }

            @Override
            public String getScript(String key) {
                return documents.getOrDefault(key, "");
            }
        });
        try {
            String key = GroovyScriptPersistenceContext.getInstance().save(null, "return 5;");
            assertEquals("return 5;", GroovyScriptPersistenceContext.getInstance().getScript(key));

            String sameKey = GroovyScriptPersistenceContext.getInstance().save(key, "return 6;");
            assertEquals(key, sameKey);
            assertEquals("return 6;", documents.get(key));
        } finally {
            GroovyScriptPersistenceContext.getInstance().setRepository(null);
        }
    }

    private OrderRepository repository() {
        return new OrderRepositoryImpl(orderJpaRepository);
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
