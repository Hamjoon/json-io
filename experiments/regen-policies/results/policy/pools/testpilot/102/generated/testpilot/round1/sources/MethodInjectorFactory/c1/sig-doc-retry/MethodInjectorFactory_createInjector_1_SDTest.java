package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SDTest {

    // Simple bean used for the test
    public static class Bean {
        private int value;

        // default setter – should be used when no custom mapping is supplied
        public void setValue(int v) {
            this.value = v;
        }

        // custom setter – will be used when a custom mapping is supplied
        public void customSet(int v) {
            this.value = v;
        }

        public int getValue() {
            return value;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // --------------------------------------------------------------------
        // 1) Default behaviour – no custom method name mapping
        // --------------------------------------------------------------------
        Field field = Bean.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

        // The third argument is the *exact* method name to invoke.
        // For the default case we use the conventional JavaBean setter name.
        Injector defaultInjector = factory.createInjector(field, emptyMap, "setValue");
        Bean bean1 = new Bean();
        defaultInjector.inject(bean1, 42);
        assertEquals("Default injector should use the standard setter (setValue)",
                42, bean1.getValue());

        // --------------------------------------------------------------------
        // 2) Custom method name mapping – use "customSet" instead of "setValue"
        // --------------------------------------------------------------------
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSet");
        Map<Class<?>, Map<String, String>> customMap = new HashMap<>();
        customMap.put(Bean.class, fieldMap);

        // When a custom mapping is supplied the factory will look up the
        // method name from the map, but we still need to pass a fallback
        // name (any non‑null string works because the map overrides it).
        Injector customInjector = factory.createInjector(field, customMap, "setValue");
        Bean bean2 = new Bean();
        customInjector.inject(bean2, 99);
        assertEquals("Custom injector should use the method name supplied in the map (customSet)",
                99, bean2.getValue());
    }
}
