package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /* -------------------------------------------------------------
     * Helper classes used in the tests
     * ------------------------------------------------------------- */
    public static class SimpleBean {
        private int value;
        private String name;

        public void setValue(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        // non‑standard setter name
        public void customSetName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    // -----------------------------------------------------------------
    // 1️⃣  Basic functionality – default setter name generation & injection
    // -----------------------------------------------------------------
    @Test
    public void testCreateInjector_DefaultSetter_InjectionWorks() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // obtain the private field "value"
        Field field = SimpleBean.class.getDeclaredField("value");

        // no custom mapping, unique name arbitrary
        Injector injector = factory.createInjector(field, null, "uniqueValue");

        // sanity checks on the injector
        assertNotNull("Injector should not be null", injector);
        assertEquals("Display name should be the generated setter", "setValue", injector.getDisplayName());

        // perform injection
        SimpleBean bean = new SimpleBean();
        injector.inject(bean, 123);

        // verify that the setter was called
        assertEquals("Bean field should be set via the generated setter", 123, bean.getValue());
    }

    // -----------------------------------------------------------------
    // 2️⃣  Custom method mapping overrides the default setter name
    // -----------------------------------------------------------------
    @Test
    public void testCreateInjector_CustomMapping_UsesCustomMethod() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = SimpleBean.class.getDeclaredField("name");

        // build a non‑standard mapping: SimpleBean -> ("name" -> "customSetName")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(SimpleBean.class, fieldMap);

        Injector injector = factory.createInjector(field, nonStandardNames, "uniqueName");

        assertNotNull(injector);
        assertEquals("Injector should use the custom method name from the map",
                "customSetName", injector.getDisplayName());

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, "testName");

        assertEquals("Custom setter should have been invoked", "testName", bean.getName());
    }

    // -----------------------------------------------------------------
    // 3️⃣  Null nonStandardNames map – should fall back to default setter
    // -----------------------------------------------------------------
    @Test
    public void testCreateInjector_NullNonStandardNames_FallsBackToDefault() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = SimpleBean.class.getDeclaredField("value");

        Injector injector = factory.createInjector(field, null, "id123");

        assertNotNull(injector);
        assertEquals("setValue", injector.getDisplayName());

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, 77);
        assertEquals(77, bean.getValue());
    }

    // -----------------------------------------------------------------
    // 4️⃣  Edge case – empty mapping for the declaring class (no entry for field)
    // -----------------------------------------------------------------
    @Test
    public void testCreateInjector_EmptyMappingForClass_UsesDefaultSetter() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = SimpleBean.class.getDeclaredField("value");

        // map contains the class but the inner map is empty
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(SimpleBean.class, new HashMap<>());

        Injector injector = factory.createInjector(field, nonStandardNames, "emptyMap");

        assertNotNull(injector);
        assertEquals("setValue", injector.getDisplayName());

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, 55);
        assertEquals(55, bean.getValue());
    }

    // -----------------------------------------------------------------
    // 5️⃣  Null field argument – should throw NullPointerException
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testCreateInjector_NullField_ThrowsNPE() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        factory.createInjector(null, null, "any");
    }

    // -----------------------------------------------------------------
    // 6️⃣  Direct tests of the default method getMapping (inherited from InjectorFactory)
    // -----------------------------------------------------------------
    @Test
    public void testGetMapping_NullClassToMapping_ReturnsNull() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        String result = factory.getMapping(null, SimpleBean.class, "value");
        assertNull("Mapping should be null when classToMapping is null", result);
    }

    @Test
    public void testGetMapping_NoEntryForClass_ReturnsNull() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        // map does NOT contain SimpleBean.class
        String result = factory.getMapping(map, SimpleBean.class, "value");
        assertNull("Mapping should be null when class entry is missing", result);
    }

    @Test
    public void testGetMapping_NoEntryForField_ReturnsNull() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<String, String> inner = new HashMap<>(); // empty inner map
        Map<Class<?>, Map<String, String>> outer = new HashMap<>();
        outer.put(SimpleBean.class, inner);

        String result = factory.getMapping(outer, SimpleBean.class, "value");
        assertNull("Mapping should be null when field entry is missing", result);
    }

    @Test
    public void testGetMapping_FoundMapping_ReturnsMethodName() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<String, String> inner = new HashMap<>();
        inner.put("value", "customSetValue");
        Map<Class<?>, Map<String, String>> outer = new HashMap<>();
        outer.put(SimpleBean.class, inner);

        String result = factory.getMapping(outer, SimpleBean.class, "value");
        assertEquals("customSetValue", result);
    }

    // -----------------------------------------------------------------
    // 7️⃣  Edge case – field name starting with an uppercase letter
    // -----------------------------------------------------------------
    public static class UpperCaseFieldBean {
        private String URL;

        public void setURL(String URL) {
            this.URL = URL;
        }

        public String getURL() {
            return URL;
        }
    }

    @Test
    public void testCreateInjector_FieldNameStartsWithUpperCase_ProducesCorrectSetter() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = UpperCaseFieldBean.class.getDeclaredField("URL");
        Injector injector = factory.createInjector(field, null, "upper");

        assertNotNull(injector);
        assertEquals("setURL", injector.getDisplayName());

        UpperCaseFieldBean bean = new UpperCaseFieldBean();
        injector.inject(bean, "http://example.com");
        assertEquals("http://example.com", bean.getURL());
    }
}
