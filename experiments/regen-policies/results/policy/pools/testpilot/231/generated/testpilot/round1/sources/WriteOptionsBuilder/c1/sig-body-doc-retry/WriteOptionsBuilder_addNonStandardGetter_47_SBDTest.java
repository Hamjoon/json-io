package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#addNonStandardGetter(Class, String, String)}.
 */
public class WriteOptionsBuilder_addNonStandardGetter_47_SBDTest {

    /** Simple class used only for the test – it does not need any real logic. */
    private static class Dummy {
        public String getFoo() { return "bar"; }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a non‑standard getter for Dummy.class
        builder.addNonStandardGetter(Dummy.class, "foo", "getFoo");

        // Build the WriteOptions instance that holds the configuration
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores the non‑standard getters.
        // The field name has changed in different library versions, so we try the known
        // possibilities before failing.
        Field mapField;
        try {
            mapField = WriteOptions.class.getDeclaredField("nonStandardGetters");
        } catch (NoSuchFieldException e) {
            // Fallback for newer/older versions of json‑io where the field is named differently
            mapField = WriteOptions.class.getDeclaredField("nonStandardGetterMap");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) mapField.get(options);

        // Assert: the outer map contains the Dummy class key
        assertTrue("nonStandardGetters should contain the Dummy class",
                nonStandardGetters.containsKey(Dummy.class));

        // Assert: the inner map contains the expected field‑to‑method mapping
        Map<String, String> inner = nonStandardGetters.get(Dummy.class);
        assertEquals("Inner map should contain exactly one entry", 1, inner.size());
        assertEquals("Method name should be stored correctly", "getFoo", inner.get("foo"));
    }
}
