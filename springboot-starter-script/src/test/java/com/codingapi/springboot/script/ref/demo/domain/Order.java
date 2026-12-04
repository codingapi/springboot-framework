package com.codingapi.springboot.script.ref.demo.domain;

import com.codingapi.springboot.script.ref.GroovyScriptRef;
import lombok.Getter;

/**
 * 演示用领域对象：带脚本的业务对象
 *
 * <p>领域层只持有脚本正文（{@link GroovyScriptRef}），不感知 key 与存储位置。</p>
 */
@Getter
public class Order {

    private long id;

    private final String name;

    private final GroovyScriptRef rule;

    public Order(long id, String name, GroovyScriptRef rule) {
        this.id = id;
        this.name = name;
        this.rule = rule;
    }

    /**
     * 新建订单（脚本尚未落库，key 为空）
     */
    public static Order create(String name, String script) {
        return new Order(0, name, GroovyScriptRef.of(script));
    }

    /**
     * 修改脚本正文（key 若已存在则保持不变）
     */
    public void changeScript(String script) {
        this.rule.setScript(script);
    }

    /**
     * 持久化后回填主键
     */
    public void setId(long id) {
        this.id = id;
    }
}
