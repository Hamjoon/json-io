package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBDTest {

    // Simple bean used for the test
    private static class TestBean {
        private String myField;
        // normal setter – not used directly by the test, but shows the expected default name
        public void setMyField(String myField) { this.myField = myField; }
    }

    /**
     * Verifies that {@link MethodInjectorFactory#createInjector(java.lang.reflect.Field, java.util.Map, String)}
     * chooses a custom method name when a mapping is supplied and falls back to the conventional
     * {@code setXxx} name when no mapping exists.
     */
    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // 1.  Default behaviour – no custom mapping supplied
        // -----------------------------------------------------------------
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = TestBean.class.getDeclaredField("myField");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Injector defaultInjector = factory.createInjector(field, emptyMap, "uid-default");

        // The default setter name for a field called "myField" is "setMyField"
        assertEquals("setMyField", getInjectorMethodName(defaultInjector));
        assertEquals("uid-default", getInjectorUniqueName(defaultInjector));

        // -----------------------------------------------------------------
        // 2.  Custom mapping supplied – the factory must honour it
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> customMap = new HashMap<>();
        Map<String, String> beanMapping = new HashMap<>();
        beanMapping.put("myField", "customSet");          // custom method name for this field
        customMap.put(TestBean.class, beanMapping);

        Injector customInjector = factory.createInjector(field, customMap, "uid-custom");

        assertEquals("customSet", getInjectorMethodName(customInjector));
        assertEquals("uid-custom", getInjectorUniqueName(customInjector));
    }

    // -----------------------------------------------------------------
    // Helper methods – use reflection to read the private fields of the concrete Injector implementation
    // -----------------------------------------------------------------
    private static String getInjectorMethodName(Injector injector) throws Exception {
        // The concrete implementation returned by the factory is MethodInjector,
        // which holds a java.lang.reflect.Method in a private field called "method".
        Field methodField = injector.getClass().getDeclaredField("method");
        methodField.setAccessible(true);
        Method method = (Method) methodField.get(injector);
        return method.getName();
    }

    private static String getInjectorUniqueName(Injector injector) throws Exception {
        // The concrete implementation also stores the unique name in a private field called "uniqueName".
        Field nameField = injector.getClass().getDeclaredField("uniqueName");
        nameField.setAccessible(true);
        return (String) nameField.get(injector);
    }
}
