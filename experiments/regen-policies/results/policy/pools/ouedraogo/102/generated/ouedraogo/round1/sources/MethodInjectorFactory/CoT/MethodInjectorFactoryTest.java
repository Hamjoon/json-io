package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /* --------------------------------------------------------------------- *
     *  Helper classes used in the tests
     * --------------------------------------------------------------------- */

    /** Simple bean with a standard JavaBean setter */
    public static class StandardBean {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /** Bean that uses a non‑standard method name for injection */
    public static class CustomBean {
        private int count;

        // non‑standard method name (not “setCount”)
        public void assignCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }
    }

    /* --------------------------------------------------------------------- *
     *  1.  List of public methods in MethodInjectorFactory
     * --------------------------------------------------------------------- *
     *
     *  - Injector createInjector(Field field,
     *                           Map<Class<?>, Map<String, String>> nonStandardNames,
     *                           String uniqueName)
     *
     *  - (inherited default) String getMapping(Map<Class<?>, Map<String, String>> classToMapping,
     *                                         Class<?> c,
     *                                         String fieldName)
     *
     *  The private static helper `createSetterName(String)` is exercised indirectly.
     */

    /* --------------------------------------------------------------------- *
     *  2.  Basic functionality tests
     * --------------------------------------------------------------------- */

    @Test
    public void testCreateInjector_WithStandardSetter_InjectsValue() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        StandardBean bean = new StandardBean();
        Field field = StandardBean.class.getDeclaredField("name");

        // Act
        Injector injector = factory.createInjector(field, Collections.emptyMap(), "uniqueName");
        injector.inject(bean, "John Doe");

        // Assert
        assertEquals("John Doe", bean.getName());
        // The unique field name is stored inside the injector and can be retrieved via getUniqueFieldName()
        assertEquals("uniqueName", injector.getUniqueFieldName());
    }

    @Test
    public void testCreateInjector_WithCustomMapping_UsesCustomMethod() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        CustomBean bean = new CustomBean();
        Field field = CustomBean.class.getDeclaredField("count");

        // Build a non‑standard name mapping: for CustomBean, field "count" → method "assignCount"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("count", "assignCount");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(CustomBean.class, fieldMap);

        // Act
        Injector injector = factory.createInjector(field, nonStandard, "cnt");
        injector.inject(bean, 42);

        // Assert
        assertEquals(42, bean.getCount());
        assertEquals("cnt", injector.getUniqueFieldName());
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge‑case and exception handling tests
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testCreateInjector_NullField_ThrowsNPE() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        // Passing null for the Field should provoke a NPE inside the method (field.getName())
        factory.createInjector(null, Collections.emptyMap(), "any");
    }

    @Test
    public void testCreateInjector_NullNonStandardNames_UsesDefaultSetter() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        StandardBean bean = new StandardBean();
        Field field = StandardBean.class.getDeclaredField("name");

        // Act – give a null map (the method should treat it as empty)
        Injector injector = factory.createInjector(field, null, "def");
        injector.inject(bean, "Default");

        // Assert
        assertEquals("Default", bean.getName());
        assertEquals("def", injector.getUniqueFieldName());
    }

    @Test
    public void testGetMapping_PresentMapping_ReturnsMethodName() {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("age", "setMyAge");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(Person.class, fieldMap);

        // Act
        String result = factory.getMapping(classMap, Person.class, "age");

        // Assert
        assertEquals("setMyAge", result);
    }

    @Test
    public void testGetMapping_MissingClass_ReturnsNull() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>(); // empty
        String result = factory.getMapping(classMap, Person.class, "age");
        assertNull(result);
    }

    @Test
    public void testGetMapping_MissingField_ReturnsNull() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("height", "setHeight");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(Person.class, fieldMap);

        String result = factory.getMapping(classMap, Person.class, "weight");
        assertNull(result);
    }

    @Test
    public void testCreateInjector_FieldNameStartingWithUpperCase() throws Exception {
        // Arrange – a bean whose field name already starts with an uppercase letter
        UpperCaseBean bean = new UpperCaseBean();
        Field field = UpperCaseBean.class.getDeclaredField("URL");

        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Act
        Injector injector = factory.createInjector(field, Collections.emptyMap(), "url");
        injector.inject(bean, "http://example.com");

        // Assert
        assertEquals("http://example.com", bean.getURL());
    }

    /* --------------------------------------------------------------------- *
     *  4.  Supporting types for the edge‑case test above
     * --------------------------------------------------------------------- */

    public static class Person {
        private int age;
        public void setMyAge(int age) { this.age = age; }
    }

    public static class UpperCaseBean {
        private String URL;

        public void setURL(String URL) { this.URL = URL; }

        public String getURL() { return URL; }
    }
}
