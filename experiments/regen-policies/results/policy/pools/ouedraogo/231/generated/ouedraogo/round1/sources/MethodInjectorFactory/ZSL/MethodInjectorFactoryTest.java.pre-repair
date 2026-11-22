package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /** Simple bean used for injection tests */
    public static class TestBean {
        private int value;
        private String text;

        public void setValue(int v) {
            this.value = v;
        }

        public void customSetValue(int v) {
            this.value = v;
        }

        public void setText(String t) {
            this.text = t;
        }

        public int getValue() {
            return value;
        }

        public String getText() {
            return text;
        }
    }

    /**
     * Verify that the factory creates an {@link Injector} that uses the default
     * setter name (set + capitalised field name) when no custom mapping is supplied.
     */
    @Test
    public void testCreateInjectorUsesDefaultSetterName() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // No custom mappings
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();

        // Target field is "value" -> expected default method name: setValue
        Field field = TestBean.class.getDeclaredField("value");

        Injector injector = factory.createInjector(field, nonStandardNames, "uniqueDefault");

        // Verify that the injector reports the expected method name and unique name
        assertEquals("setValue", injector.getName());
        assertEquals("uniqueDefault", injector.getUniqueFieldName());

        // Use the injector to set a value and verify the bean reflects the change
        TestBean bean = new TestBean();
        injector.inject(bean, 42);
        assertEquals(42, bean.getValue());
    }

    /**
     * Verify that a custom method name supplied via the {@code nonStandardNames}
     * map overrides the default generated setter name.
     */
    @Test
    public void testCreateInjectorUsesCustomMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Build custom mapping: for TestBean, field "value" -> method "customSetValue"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSetValue");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(TestBean.class, fieldMap);

        Field field = TestBean.class.getDeclaredField("value");

        Injector injector = factory.createInjector(field, nonStandardNames, "uniqueCustom");

        // The injector should now reference the custom method name
        assertEquals("customSetValue", injector.getName());
        assertEquals("uniqueCustom", injector.getUniqueFieldName());

        // Inject a value using the custom setter and verify it took effect
        TestBean bean = new TestBean();
        injector.inject(bean, 99);
        assertEquals(99, bean.getValue());
    }

    /**
     * Directly test the private static {@code createSetterName} helper method
     * using reflection. This ensures that the naming convention is exactly as
     * documented for a variety of field name patterns.
     */
    @Test
    public void testCreateSetterNameGeneratesCorrectNames() throws Exception {
        Method method = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);

        // Simple lower‑case field
        assertEquals("setX", method.invoke(null, "x"));

        // Field with mixed case
        assertEquals("setMyField", method.invoke(null, "myField"));

        // Field that already starts with an uppercase character
        assertEquals("setURL", method.invoke(null, "URL"));

        // Single character field
        assertEquals("setA", method.invoke(null, "a"));
    }

    /**
     * Ensure that the factory correctly handles a field of a different type
     * (e.g., String) and that the injector can inject that value using the
     * default setter name.
     */
    @Test
    public void testCreateInjectorWithStringField() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Field field = TestBean.class.getDeclaredField("text");
        Injector injector = factory.createInjector(field, emptyMap, "uniqueString");

        // Expected method name based on field "text"
        assertEquals("setText", injector.getName());

        TestBean bean = new TestBean();
        injector.inject(bean, "hello world");
        assertEquals("hello world", bean.getText());
    }
}
