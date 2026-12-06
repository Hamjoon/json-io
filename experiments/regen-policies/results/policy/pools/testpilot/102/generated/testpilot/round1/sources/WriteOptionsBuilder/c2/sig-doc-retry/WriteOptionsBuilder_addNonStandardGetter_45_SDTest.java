package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SDTest {

    // Simple dummy class with a non‑standard getter method
    public static class Dummy {
        public String getFooBar() {
            return "baz";
        }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – register a non‑standard getter for Dummy.myField -> getFooBar()
        builder.addNonStandardGetter(Dummy.class, "myField", "getFooBar");

        // Build the WriteOptions instance that actually holds the configuration
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores the non‑standard getters.
        // The map lives inside WriteOptions (not the builder). The field name is
        // "nonStandardGetters" in the current json‑io implementation.
        java.lang.reflect.Field mapField = WriteOptions.class.getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Accessor>> outerMap =
                (Map<Class<?>, Map<String, Accessor>>) mapField.get(options);

        // Assert that the outer map contains an entry for Dummy.class
        assertNotNull("nonStandardGetters map should not be null", outerMap);
        assertTrue("nonStandardGetters should contain Dummy.class", outerMap.containsKey(Dummy.class));

        // Retrieve the inner map for Dummy.class
        Map<String, Accessor> innerMap = outerMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy should not be null", innerMap);
        assertTrue("Inner map should contain the field name 'myField'", innerMap.containsKey("myField"));

        // Verify that the stored Accessor points to the correct method
        Accessor accessor = innerMap.get("myField");
        assertNotNull("Accessor for 'myField' should not be null", accessor);

        // The Accessor implementation typically exposes the underlying Method.
        // We fall back to reflection on the Accessor class if the direct API is not present.
        Method method = null;
        try {
            // Preferred: Accessor has a getMethod() accessor.
            java.lang.reflect.Method getMethod = Accessor.class.getMethod("getMethod");
            method = (Method) getMethod.invoke(accessor);
        } catch (NoSuchMethodException ignored) {
            // Fallback: try to locate a private field named "method"
            java.lang.reflect.Field methodField = accessor.getClass().getDeclaredField("method");
            methodField.setAccessible(true);
            method = (Method) methodField.get(accessor);
        }

        assertNotNull("Underlying method should be obtainable from Accessor", method);
        assertEquals("Underlying method name must match the registered name",
                "getFooBar", method.getName());
        assertEquals("Underlying method must belong to Dummy class",
                Dummy.class, method.getDeclaringClass());
    }
}
