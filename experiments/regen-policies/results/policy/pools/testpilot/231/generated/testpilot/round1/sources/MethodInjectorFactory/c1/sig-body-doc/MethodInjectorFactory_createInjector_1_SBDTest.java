package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBDTest {

    // Simple bean used for reflection in the test
    private static class SampleBean {
        private String myField;
    }

    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // 1) Verify default setter name generation when no custom mapping is supplied
        // -----------------------------------------------------------------
        Field defaultField = SampleBean.class.getDeclaredField("myField");
        Map<Class<?>, Map<String, String>> emptyMappings = new HashMap<>();

        MethodInjectorFactory factory = new MethodInjectorFactory();
        Injector defaultInjector = factory.createInjector(defaultField, emptyMappings, "default-uid");

        // Expected default setter name: "setMyField"
        assertEquals("setMyField", defaultInjector.getMethod());
        assertEquals("default-uid", defaultInjector.getUniqueName());
        assertEquals(defaultField, defaultInjector.getField());

        // -----------------------------------------------------------------
        // 2) Verify that a custom method name mapping overrides the default name
        // -----------------------------------------------------------------
        // Build a custom mapping: SampleBean.myField -> "myCustomSetter"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myField", "myCustomSetter");
        Map<Class<?>, Map<String, String>> customMappings = new HashMap<>();
        customMappings.put(SampleBean.class, fieldMap);

        Injector customInjector = factory.createInjector(defaultField, customMappings, "custom-uid");

        // Expected custom setter name: "myCustomSetter"
        assertEquals("myCustomSetter", customInjector.getMethod());
        assertEquals("custom-uid", customInjector.getUniqueName());
        assertEquals(defaultField, customInjector.getField());
    }
}
