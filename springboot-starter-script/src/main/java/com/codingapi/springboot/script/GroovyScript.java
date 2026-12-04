package com.codingapi.springboot.script;

import com.codingapi.springboot.framework.event.EventPusher;
import com.codingapi.springboot.script.cache.GroovyScriptCacheContext;
import com.codingapi.springboot.script.cache.GroovyScriptCacheEvent;
import com.codingapi.springboot.script.cache.GroovyScriptCacheSyncContext;
import com.codingapi.springboot.script.temp.TempGroovyScriptContext;
import com.codingapi.springboot.script.meta.GroovyMetadata;
import com.codingapi.springboot.script.repository.GroovyScriptRepositoryContext;
import com.codingapi.springboot.script.scanner.GroovyMetadataScannerUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 脚本对象
 */
@Getter
@Setter
@AllArgsConstructor
public class GroovyScript {

    /**
     * 脚本唯一编码
     */
    private final String key;
    /**
     * 脚本内容
     */
    private String script;
    /**
     * 脚本描述信息
     */
    private String description;
    /**
     * 脚本函数名称
     */
    private String method;
    /**
     * 返回数据类型
     */
    private Class<?> returnType;
    /**
     * 绑定数据类型
     */
    private Map<String, Class<?>> binds;
    /**
     * 请求参数对象
     */
    private Map<String, Class<?>> requests;

    /**
     * 一级类型
     */
    private String typeOne;

    /**
     * 二级类型
     */
    private String typeTwo;

    /**
     * 标记参数
     */
    private String tag;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 创建时间
     */
    private long createTime;

    /**
     * 更新时间
     */
    private long updateTime;


    public GroovyScript(String key) {
        this.key = key;
        this.createTime = System.currentTimeMillis();
    }

    public static Builder builder(String key) {
        return new Builder(key);
    }

    public static class Builder {
        private final GroovyScript script;

        public Builder(String key) {
            this.script = new GroovyScript(key);
        }

        public Builder script(String script) {
            this.script.script = script;
            return this;
        }

        public Builder description(String description) {
            this.script.description = description;
            return this;
        }

        public Builder tag(String tag) {
            this.script.tag = tag;
            return this;
        }

        public Builder method(String method) {
            this.script.method = method;
            return this;
        }

        public Builder typeOne(String typeOne) {
            this.script.typeOne = typeOne;
            return this;
        }

        public Builder typeTwo(String typeTwo) {
            this.script.typeTwo = typeTwo;
            return this;
        }

        public Builder remark(String remark) {
            this.script.remark = remark;
            return this;
        }

        public Builder returnType(Class<?> returnType) {
            this.script.returnType = returnType;
            return this;
        }

        public Builder binds(Map<String, Class<?>> binds) {
            this.script.binds = binds;
            return this;
        }

        public Builder requests(Map<String, Class<?>> requests) {
            this.script.requests = requests;
            return this;
        }

        public GroovyScript build() {
            return this.script;
        }

    }

    /**
     * 临时存储
     * 数据将会定时清理
     */
    public void temp() {
        TempGroovyScriptContext.getInstance().save(this);
    }


    /**
     * 保存对象
     * 保存后发布缓存变更事件，其他实例收到事件后失效本地缓存
     */
    public void save() {
        this.updateTime = System.currentTimeMillis();
        GroovyScriptRepositoryContext.getInstance().save(this);
        // 清理临时数据
        TempGroovyScriptContext.getInstance().remove(this.getKey());
        // 刷新本地缓存：同 key 的旧实例（如值对象落库时新建的实例）不得继续被读取
        GroovyScriptCacheContext.getInstance().cache(this);
        // 发布脚本缓存变更事件：跨进程广播由 SPI 实现，进程内监听由框架事件分发
        GroovyScriptCacheEvent event = GroovyScriptCacheEvent.save(this.getKey(),
                GroovyScriptCacheSyncContext.getInstance().getId(), this.updateTime);
        GroovyScriptCacheSyncContext.getInstance().publish(event);
        EventPusher.push(event);
    }

    /**
     * 删除对象
     * 删除后发布缓存变更事件，其他实例收到事件后失效本地缓存
     */
    public void remove() {
        GroovyScriptRepositoryContext.getInstance().delete(this.getKey());
        // 清理临时数据
        TempGroovyScriptContext.getInstance().remove(this.getKey());
        // 移除本地缓存：避免已删除脚本继续被读取
        GroovyScriptCacheContext.getInstance().remove(this.getKey());
        // 发布脚本缓存变更事件：跨进程广播由 SPI 实现，进程内监听由框架事件分发
        GroovyScriptCacheEvent event = GroovyScriptCacheEvent.remove(this.getKey(),
                GroovyScriptCacheSyncContext.getInstance().getId());
        GroovyScriptCacheSyncContext.getInstance().publish(event);
        EventPusher.push(event);
    }

    /**
     * 复制对象
     *
     * @param key 新的key
     * @return 脚本对象
     */
    public GroovyScript copy(String key) {
        return new GroovyScript(key, script, description, method, returnType, binds, requests, typeOne, typeTwo, tag, remark, createTime, updateTime);
    }


    /**
     * 编译脚本 并缓存
     *
     * @param cache 是否缓存
     */
    public void compile(boolean cache) {
        GroovyScriptRuntimeContext.getInstance().compile(this.script, cache);
    }

    /**
     * 编译脚本 非缓存
     */
    public void compile() {
        GroovyScriptRuntimeContext.getInstance().compile(this.script);
    }

    /**
     * 转化为直接运行时对象
     *
     * @param binds 绑定对象
     * @return 运行时对象
     */
    public <T> T run(TransactionMode transactionMode, Map<String, Object> binds) {
        return (T) GroovyScriptRuntimeContext.getInstance().run(this.script, returnType, transactionMode, binds);
    }

    /**
     * 转化为直接运行时对象
     *
     * @param binds 绑定对象
     * @return 运行时对象
     */
    public <T> T run(Map<String, Object> binds) {
        return this.run(TransactionMode.DEFAULT, binds);
    }

    /**
     * 转化为直接运行时对象
     *
     * @return 运行时对象
     */
    public <T> T run(TransactionMode transactionMode) {
        return this.run(transactionMode, null);
    }

    /**
     * 转化为直接运行时对象
     *
     * @return 运行时对象
     */
    public <T> T run() {
        return this.run(TransactionMode.DEFAULT, null);
    }

    /**
     * 转化为函数运行时对象
     *
     * @param transactionMode 事务模式
     * @param binds           绑定对象
     * @param requests        运行参数
     * @return 运行时对象
     */
    public <T> T invoke(TransactionMode transactionMode, Map<String, Object> binds, Object... requests) {
        return (T) GroovyScriptRuntimeContext.getInstance().invoke(this.method, this.script, this.returnType, transactionMode, binds, requests);
    }


    /**
     * 转化为函数运行时对象
     *
     * @param binds    绑定对象
     * @param requests 运行参数
     * @return 运行时对象
     */
    public <T> T invoke(Map<String, Object> binds, Object... requests) {
        return this.invoke(TransactionMode.DEFAULT, binds, requests);
    }


    /**
     * 转化为函数运行时对象
     *
     * @param requests 运行参数
     * @return 运行时对象
     */
    public <T> T invoke(TransactionMode transactionMode, Object... requests) {
        return this.invoke(transactionMode, null, requests);
    }

    /**
     * 转化为函数运行时对象
     *
     * @param requests 运行参数
     * @return 运行时对象
     */
    public <T> T invoke(Object... requests) {
        return this.invoke(TransactionMode.DEFAULT, null, requests);
    }

    /**
     * 转化为函数运行时对象
     *
     * @return 运行时对象
     */
    public <T> T invoke() {
        return this.invoke(TransactionMode.DEFAULT, null, null);
    }

    /**
     * 转化为函数运行时对象
     *
     * @return 运行时对象
     */
    public <T> T invoke(TransactionMode transactionMode) {
        return this.invoke(transactionMode, null, null);
    }


    /**
     * 构建脚本元数据信息
     */
    public GroovyMetadata toMetadata() {
        return GroovyMetadataScannerUtils.scanner(this);
    }


}
