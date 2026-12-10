package com.codingapi.springboot.fast.script;

import com.codingapi.springboot.fast.jdbc.JdbcQuery;
import com.codingapi.springboot.fast.jdbc.JdbcQueryContext;
import com.codingapi.springboot.fast.jpa.JpaQuery;
import com.codingapi.springboot.fast.jpa.JpaQueryContext;
import com.codingapi.springboot.framework.crypto.SHA256;
import groovy.lang.GroovyClassLoader;
import groovy.lang.GroovyShell;
import groovy.lang.Script;
import lombok.Getter;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;


public class ScriptRuntime {

    private static final int MAX_CACHE_SIZE = 1000;

    @Getter
    private final static ScriptRuntime instance = new ScriptRuntime();

    private final GroovyShell shell;

    private final Map<String, Script> cache;

    private ScriptRuntime() {
        GroovyClassLoader groovyClassLoader = new GroovyClassLoader(getClass().getClassLoader());
        this.shell = new GroovyShell(groovyClassLoader);
        this.cache = new LinkedHashMap<String, Script>(16, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Script> eldest) {
                return size() > MAX_CACHE_SIZE;
            }
        };
    }

    Object running(String script) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        ScriptRequest request = new ScriptRequest(attributes.getRequest());
        JdbcQuery jdbcQuery = JdbcQueryContext.getInstance().getJdbcQuery();
        JpaQuery jpaQuery = JpaQueryContext.getInstance().getJpaQuery();

        Map<String,Object> bindBuilder = new HashMap<>();
        bindBuilder.put("$request", request);
        bindBuilder.put("$jpa", jpaQuery);
        bindBuilder.put("$jdbc", jdbcQuery);

        String key = SHA256.sha256(script);
        Script runtime = this.cache.get(key);
        if (runtime == null) {
            runtime = this.shell.parse(script);
            this.cache.put(key, runtime);
        }

        for (Map.Entry<String, Object> entry : bindBuilder.entrySet()) {
            runtime.setProperty(entry.getKey(), entry.getValue());
        }

        return runtime.run();
    }
}
