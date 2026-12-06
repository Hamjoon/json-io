package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /**
     * Simple POJO used for reflection in the tests.
     */
    public static class Sample {
        public int value;
        public String name;
        public boolean flag;

        public int getValue() {
            return value;
        }

        public String getName() {
            return name;
        }

        // Both forms are present – the factory will pick the name we tell it to use.
        public boolean getFlag() {
            return flag;
        }

        public boolean isFlag() {
            return flag;
        }

        // Custom getter used only for the “name” field in a non‑standard map.
        public String customGetName() {
            return name;
        }
    }

    /**
     * Verify the private static {@code createGetterName} method builds the expected standard
     * getter name for a simple lower‑case field.
     */
    @Test
    public void testCreateGetterNameSimple() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "value");
        assertEquals("getValue", result);
    }

    /**
     * Verify that an already‑capitalised field name is handled correctly (no double‑capitalisation).
     */
    @Test
    public void testCreateGetterNameUppercaseField() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "URL");
        assertEquals("getURL", result);
    }

    /**
     * When no non‑standard getter mapping is supplied the factory should generate a standard
     * getter name and create a method‑based {@link Accessor}.
     */
    @Test
    public void testBuildAccessorUsesStandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> nonStandard = Collections.emptyMap();

        Accessor accessor = factory.buildAccessor(field, nonStandard, "uniqueValue");

        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should be method based", accessor.isMethod());
        assertEquals("Method name must be the standard getter", "getValue", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be passed through unchanged", "uniqueValue", accessor.getUniqueFieldName());
    }

    /**
     * When a non‑standard getter is present in the map the factory must use that name instead
     * of the conventional one.
     */
    @Test
    public void testBuildAccessorUsesNonStandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = Sample.class.getDeclaredField("name");

        // Build a map that says the field “name” is accessed via “customGetName”.
        Map<String, String> inner = new HashMap<>();
        inner.put("name", "customGetName");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Sample.class, inner);

        Accessor accessor = factory.buildAccessor(field, map, "uniqueName");

        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should be method based", accessor.isMethod());
        assertEquals("Method name must be the custom getter from the map", "customGetName", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be passed through unchanged", "uniqueName", accessor.getUniqueFieldName());
    }

    /**
     * If a map entry exists for the class but does not contain the specific field, the factory
     * must fall back to the standard getter name.
     */
    @Test
    public void testBuildAccessorFallbackWhenMapDoesNotContainField() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = Sample.class.getDeclaredField("flag");

        // Map contains a different field name – the factory should ignore it.
        Map<String, String> inner = new HashMap<>();
        inner.put("otherField", "irrelevantGetter");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Sample.class, inner);

        Accessor accessor = factory.buildAccessor(field, map, "uniqueFlag");

        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should be method based", accessor.isMethod());
        // Standard getter for “flag” is “getFlag” (the factory does not apply JavaBeans “is” rule)
        assertEquals("Method name must be the standard getter", "getFlag", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be passed through unchanged", "uniqueFlag", accessor.getUniqueFieldName());
    }
}
