package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertNotNull;

public class MethodInjectorFactory_createInjector_1_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        // custom setter used when a non‑standard name is supplied
        public void customSetName(String name) {
            this.name = "custom:" + name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify default behaviour – the factory should generate a setter
        //    named "set" + capitalised field name.
        // -----------------------------------------------------------------
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field nameField = Sample.class.getDeclaredField("name");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Injector defaultInjector = factory.createInjector(nameField, emptyMap, "default");
        assertNotNull("Injector should not be null for default mapping", defaultInjector);

        Sample defaultSample = new Sample();
        defaultInjector.inject(defaultSample, "Bob");
        assertThat("Default injector should use setName()", defaultSample.getName(), equalTo("Bob"));

        // -----------------------------------------------------------------
        // 2. Verify custom mapping – the factory should honour the entry in
        //    nonStandardNames and use the supplied method name.
        // -----------------------------------------------------------------
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");               // custom method name
        Map<Class<?>, Map<String, String>> customMap = new HashMap<>();
        customMap.put(Sample.class, fieldMap);

        Injector customInjector = factory.createInjector(nameField, customMap, "custom");
        assertNotNull("Injector should not be null for custom mapping", customInjector);

        Sample customSample = new Sample();
        customInjector.inject(customSample, "Alice");
        assertThat("Custom injector should use customSetName()", customSample.getName(),
                equalTo("custom:Alice"));
    }
}
