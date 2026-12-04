package com.codingapi.springboot.script.poc.infra;

/**
 * POC 演示：脚本 key 的生成策略由业务（持久化装配层）决定，框架不参与
 */
@FunctionalInterface
public interface OrderScriptKeyGenerator {

    /**
     * 生成脚本 key
     *
     * @param orderId 业务主键
     * @return 脚本 key
     */
    String generate(long orderId);

    /**
     * 演示策略：key 由业务主键派生，天然可重复计算
     */
    static OrderScriptKeyGenerator byOrderId() {
        return orderId -> "demo-order-" + orderId + "-rule";
    }
}
