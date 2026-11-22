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

    // -----------------------------------------------------------------
    // Helper classes used for reflection tests
    // -----------------------------------------------------------------
    public static class Sample {
        public String name;
        private int value;

        public void setName(String name) { this.name = name; }
        public void setValue(int value) { this.value = value; }
        // a non‑standard method that we will refer to via a mapping
        public void customSetVal(int v) { this.value = v; }
    }

    // -----------------------------------------------------------------
    // Tests for the public createInjector(...) method
    // -----------------------------------------------------------------
    @Test
    public void testCreateInjectorUsesDefaultSetterWhenNoMappingPresent() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field nameField = Sample.class.getDeclaredField("name");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Injector injector = factory.createInjector(nameField, emptyMap, "uid-1");

        // The default setter for field "name" is "setName"
        assertEquals("setName", injector.getName());
        assertEquals("uid-1", injector.getUniqueFieldName());
    }

    @Test
    public void testCreateInjectorUsesCustomMappingWhenProvided() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field valueField = Sample.class.getDeclaredField("value");

        // Build a mapping: Sample.class -> ("value" -> "customSetVal")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSetVal");
        Map<Class<?>, Map<String, String>> mapping = new HashMap<>();
        mapping.put(Sample.class, fieldMap);

        Injector injector = factory.createInjector(valueField, mapping, "uid-2");

        // The custom mapping should be honoured
        assertEquals("customSetVal", injector.getName());
        assertEquals("uid-2", injector.getUniqueFieldName());
    }

    @Test
    public void testCreateInjectorFallsBackToDefaultWhenMappingForOtherField() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field nameField = Sample.class.getDeclaredField("name");

        // Mapping contains a custom name for a *different* field ("value")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSetVal");
        Map<Class<?>, Map<String, String>> mapping = new HashMap<>();
        mapping.put(Sample.class, fieldMap);

        Injector injector = factory.createInjector(nameField, mapping, "uid-3");

        // Since there is no entry for "name", the default setter is used
        assertEquals("setName", injector.getName());
        assertEquals("uid-3", injector.getUniqueFieldName());
    }

    // -----------------------------------------------------------------
    // Tests for the private static createSetterName(String) method
    // -----------------------------------------------------------------
    @Test
    public void testCreateSetterNameGeneratesCorrectMethod() throws Exception {
        Method m = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "foo");
        assertEquals("setFoo", result);
    }

    @Test
    public void testCreateSetterNameHandlesAlreadyCapitalizedField() throws Exception {
        Method m = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "Bar");
        // First character stays capitalised, rest unchanged
        assertEquals("setBar", result);
    }

    @Test
    public void testCreateSetterNameThrowsExceptionForEmptyString() throws Exception {
        Method m = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);

        try {
            m.invoke(null, "");
            fail("Expected an exception for empty field name");
        } catch (Exception e) {
            // The reflective invocation wraps the original exception in an InvocationTargetException
            Throwable cause = e.getCause();
            assertTrue(cause instanceof StringIndexOutOfBoundsException);
        }
    }

    // -----------------------------------------------------------------
    // Additional sanity check: ensure the Injector returned can actually
    // inject a value by invoking the underlying method.
    // -----------------------------------------------------------------
    @Test
    public void testInjectorCanInjectValueUsingDefaultSetter() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field nameField = Sample.class.getDeclaredField("name");
        Injector injector = factory.createInjector(nameField, new HashMap<>(), "uid-4");

        Sample instance = new Sample();
        injector.inject(instance, "injected-value");

        assertEquals("injected-value", instance.name);
    }

    @Test
    public void testInjectorCanInjectValueUsingCustomMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field valueField = Sample.class.getDeclaredField("value");

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSetVal");
        Map<Class<?>, Map<String, String>> mapping = new HashMap<>();
        mapping.put(Sample.class, fieldMap);

        Injector injector = factory.createInjector(valueField, mapping, "uid-5");

        Sample instance = new Sample();
        injector.inject(instance, 42);

        // Verify that the custom method was called
        assertEquals(42, instance.value);
    }
}
