package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    // -----------------------------------------------------------------------
    // Helper classes used for reflection in the tests
    // -----------------------------------------------------------------------
    private static class Sample {
        private String value;
        // Normal getter – not used directly by the factory, but present so that a
        // MethodHandle can be created without IllegalAccessException.
        public String getValue() { return value; }
    }

    private static class SampleWithUppercase {
        private int URL;               // field name already starts with upper‑case
        public int getURL() { return URL; }
    }

    // -----------------------------------------------------------------------
    // Test the default getter name generation (no non‑standard getter supplied)
    // -----------------------------------------------------------------------
    @Test
    public void testBuildAccessorUsesDefaultGetterName() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        String uniqueName = "uniqueField1";
        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);

        // The accessor should represent a method, not a field
        assertTrue("Accessor should be a method accessor", accessor.isMethod());

        // Expected default getter name is "get" + capitalised field name
        assertEquals("getValue", accessor.getFieldOrMethodName());

        // Unique field name must be propagated unchanged
        assertEquals(uniqueName, accessor.getUniqueFieldName());

        // Declaring class and field type should match the reflected field
        assertEquals(Sample.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getFieldType());
    }

    // -----------------------------------------------------------------------
    // Test that a non‑standard getter supplied via the map overrides the default
    // -----------------------------------------------------------------------
    @Test
    public void testBuildAccessorUsesNonStandardGetterFromMap() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = Sample.class.getDeclaredField("value");

        // Build a non‑standard getter map: field "value" -> method "retrieveValue"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "retrieveValue");
        Map<Class<?>, Map<String, String>> nonStandardMap = new HashMap<>();
        nonStandardMap.put(Sample.class, fieldMap);

        String uniqueName = "uniqueField2";
        Accessor accessor = factory.buildAccessor(field, nonStandardMap, uniqueName);

        assertTrue("Accessor should be a method accessor", accessor.isMethod());
        assertEquals("retrieveValue", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());

        // Verify that the default getter is NOT used
        assertNotEquals("getValue", accessor.getFieldOrMethodName());
    }

    // -----------------------------------------------------------------------
    // Verify that the default getter generation works correctly when the field
    // name already starts with an upper‑case character.
    // -----------------------------------------------------------------------
    @Test
    public void testCreateGetterNameHandlesUppercaseField() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SampleWithUppercase.class.getDeclaredField("URL");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Accessor accessor = factory.buildAccessor(field, emptyMap, "uniqueUpper");

        // Expected getter name is "getURL" – the first character is already upper case
        assertEquals("getURL", accessor.getFieldOrMethodName());
        assertTrue(accessor.isMethod());
    }

    // -----------------------------------------------------------------------
    // Directly test the default implementation of getPossibleMethodName from
    // AccessorFactory – it should return null when the map does not contain an entry.
    // -----------------------------------------------------------------------
    @Test
    public void testGetPossibleMethodNameReturnsNullWhenNoMapping() {
        AccessorFactory factory = new GetMethodAccessorFactory();

        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        String result = factory.getPossibleMethodName(emptyMap, Sample.class, "nonExistingField");

        assertNull("Should return null when there is no mapping for the field", result);
    }

    // -----------------------------------------------------------------------
    // Ensure that the unique field name supplied to the factory is exactly the
    // one returned by the created Accessor.
    // -----------------------------------------------------------------------
    @Test
    public void testUniqueFieldNameIsPreserved() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        String uniqueName = "myUniqueName";
        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);

        assertEquals("Unique field name should be preserved", uniqueName, accessor.getUniqueFieldName());
    }
}
