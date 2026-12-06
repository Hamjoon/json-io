package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBDTest {

    // Simple bean used for reflection in the test
    private static class TestBean {
        private String name;

        // conventional setter – used by the default‑mapping test
        public void setName(String name) {
            this.name = name;
        }

        // custom setter – used by the custom‑mapping test
        public void customSetName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – obtain the field we will create an injector for
        // --------------------------------------------------------------------
        Field field = TestBean.class.getDeclaredField("name");

        // --------------------------------------------------------------------
        // Arrange – custom non‑standard name mapping
        // --------------------------------------------------------------------
        Map<Class<?>, Map<String, String>> customMap = new HashMap<>();
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");          // user‑defined setter name
        customMap.put(TestBean.class, fieldMap);

        MethodInjectorFactory factory = new MethodInjectorFactory();

        // --------------------------------------------------------------------
        // Act – create injector with a custom mapping
        // --------------------------------------------------------------------
        Injector customInjector = factory.createInjector(field, customMap, "uid‑custom");

        // --------------------------------------------------------------------
        // Assert – the injector should use the custom method name
        // --------------------------------------------------------------------
        String customMethodName = (String) getPrivateField(customInjector, "method");
        assertEquals("customSetName", customMethodName);
        String customUniqueName = (String) getPrivateField(customInjector, "uniqueName");
        assertEquals("uid‑custom", customUniqueName);

        // --------------------------------------------------------------------
        // Act – create injector with no custom mapping (default setter name)
        // --------------------------------------------------------------------
        Injector defaultInjector = factory.createInjector(field, Collections.emptyMap(), "uid‑default");

        // --------------------------------------------------------------------
        // Assert – the injector should use the conventional setter name
        // --------------------------------------------------------------------
        String defaultMethodName = (String) getPrivateField(defaultInjector, "method");
        assertEquals("setName", defaultMethodName);
        String defaultUniqueName = (String) getPrivateField(defaultInjector, "uniqueName");
        assertEquals("uid‑default", defaultUniqueName);
    }

    /**
     * Helper that uses reflection to read a private field from an object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value stored in the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
