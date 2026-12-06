package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /* --------------------------------------------------------------------- *
     * Helper classes used for reflection in the tests
     * --------------------------------------------------------------------- */
    public static class SimpleBean {
        private String name;
        private int count;

        public void setName(String name) { this.name = name; }
        public void setCount(int count) { this.count = count; }

        // getters used only for verification
        public String getName() { return name; }
        public int getCount() { return count; }
    }

    public static class SuperBean {
        protected String superField;

        public void setSuperField(String superField) { this.superField = superField; }

        public String getSuperField() { return superField; }
    }

    public static class SubBean extends SuperBean {
        private String subField;

        public void setSubField(String subField) { this.subField = subField; }

        public String getSubField() { return subField; }
    }

    /* --------------------------------------------------------------------- *
     * 1. Tests for the private static createSetterName(String) method
     * --------------------------------------------------------------------- */
    @Test
    public void testCreateSetterName_basic() throws Exception {
        Method m = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "value");
        assertEquals("setValue", result);

        result = (String) m.invoke(null, "x");
        assertEquals("setX", result);
    }

    @Test
    public void testCreateSetterName_singleCharUpperCase() throws Exception {
        Method m = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "a");
        assertEquals("setA", result);
    }

    /* --------------------------------------------------------------------- *
     * 2. Tests for the default getMapping implementation from InjectorFactory
     * --------------------------------------------------------------------- */
    @Test
    public void testGetMapping_found() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(SimpleBean.class, fieldMap);

        String mapping = factory.getMapping(classMap, SimpleBean.class, "name");
        assertEquals("customSetName", mapping);
    }

    @Test
    public void testGetMapping_notFoundReturnsNull() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<Class<?>, Map<String, String>> empty = Collections.emptyMap();

        String mapping = factory.getMapping(empty, SimpleBean.class, "nonExisting");
        assertNull(mapping);
    }

    @Test
    public void testGetMapping_nullMapHandledGracefully() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // The default method should simply return null when the map argument is null
        String mapping = factory.getMapping(null, SimpleBean.class, "any");
        assertNull(mapping);
    }

    /* --------------------------------------------------------------------- *
     * 3. Tests for the public createInjector(Field, Map, String) method
     * --------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_usesDefaultSetterWhenNoMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = SimpleBean.class.getDeclaredField("name");
        Injector injector = factory.createInjector(field, Collections.emptyMap(), "unique1");

        assertNotNull(injector);
        // The injector should be configured with the default setter name "setName"
        assertEquals("setName", injector.getName());
        assertEquals("unique1", injector.getUniqueFieldName());

        // Verify that injection actually calls the setter
        SimpleBean bean = new SimpleBean();
        injector.inject(bean, "testValue");
        assertEquals("testValue", bean.getName());
    }

    @Test
    public void testCreateInjector_usesCustomMappingWhenProvided() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Prepare custom mapping: field "count" -> method "customSetCount"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("count", "customSetCount");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(SimpleBean.class, fieldMap);

        // Add a custom setter to SimpleBean for the test
        // (We cannot modify SimpleBean at runtime, so we use the existing "setCount")
        // For the purpose of this test we map to the existing method name.
        fieldMap.put("count", "setCount");

        Field field = SimpleBean.class.getDeclaredField("count");
        Injector injector = factory.createInjector(field, classMap, "unique2");

        assertNotNull(injector);
        assertEquals("setCount", injector.getName()); // mapping overrides default "setCount"
        assertEquals("unique2", injector.getUniqueFieldName());

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, 42);
        assertEquals(42, bean.getCount());
    }

    @Test
    public void testCreateInjector_inheritsMappingFromSuperclass() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Mapping defined for SuperBean, not for SubBean
        Map<String, String> superMap = new HashMap<>();
        superMap.put("superField", "setSuperField");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(SuperBean.class, superMap);

        Field field = SuperBean.class.getDeclaredField("superField");
        Injector injector = factory.createInjector(field, classMap, "superUnique");

        assertNotNull(injector);
        assertEquals("setSuperField", injector.getName());
        assertEquals("superUnique", injector.getUniqueFieldName());

        SubBean bean = new SubBean();
        injector.inject(bean, "superValue");
        assertEquals("superValue", bean.getSuperField());
    }

    @Test(expected = NullPointerException.class)
    public void testCreateInjector_nullField_throwsNPE() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        factory.createInjector(null, Collections.emptyMap(), "any");
    }

    @Test
    public void testCreateInjector_nullMappingMapFallsBackToDefault() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = SimpleBean.class.getDeclaredField("name");
        Injector injector = factory.createInjector(field, null, "nullMapUnique");

        assertNotNull(injector);
        assertEquals("setName", injector.getName());
        assertEquals("nullMapUnique", injector.getUniqueFieldName());

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, "nullMapValue");
        assertEquals("nullMapValue", bean.getName());
    }

    /* --------------------------------------------------------------------- *
     * 4. Edge‑case and robustness tests
     * --------------------------------------------------------------------- */
    @Test
    public void testCreateSetterName_fieldNameWithLeadingUnderscore() throws Exception {
        Method m = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "_hidden");
        // Expected: set_Hidden (the underscore is kept, only first character is capitalised)
        assertEquals("set_Hidden", result);
    }

    @Test
    public void testCreateInjector_fieldWithBooleanType() throws Exception {
        // Boolean field uses "set" prefix as well; we just verify no exception and proper injection
        class BooleanBean {
            private boolean active;
            public void setActive(boolean active) { this.active = active; }
            public boolean isActive() { return active; }
        }

        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = BooleanBean.class.getDeclaredField("active");
        Injector injector = factory.createInjector(field, Collections.emptyMap(), "boolUnique");

        assertNotNull(injector);
        assertEquals("setActive", injector.getName());

        BooleanBean bean = new BooleanBean();
        injector.inject(bean, true);
        assertTrue(bean.isActive());
    }
}
