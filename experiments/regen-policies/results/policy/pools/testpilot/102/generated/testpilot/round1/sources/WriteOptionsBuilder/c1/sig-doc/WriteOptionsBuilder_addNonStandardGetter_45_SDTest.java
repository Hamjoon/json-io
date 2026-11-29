package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SDTest {

    // Simple dummy class with a non‑standard getter method
    public static class Dummy {
        public int getFoo() { return 42; }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that the method returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.addNonStandardGetter(Dummy.class, "foo", "getFoo");
        assertSame("addNonStandardGetter should return the same builder for chaining", builder, returned);

        // Build the WriteOptions instance that holds the configuration
        WriteOptions options = builder.build();

        // Use reflection to obtain the private field that stores non‑standard getters
        Field field = WriteOptions.class.getDeclaredField("nonStandardGetters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) field.get(options);

        // The outer map must contain an entry for Dummy.class
        assertTrue("nonStandardGetters should contain an entry for Dummy.class",
                nonStandardGetters.containsKey(Dummy.class));

        // The inner map must map the logical field name "foo" to the method name "getFoo"
        Map<String, String> inner = nonStandardGetters.get(Dummy.class);
        assertNotNull("Inner map for Dummy.class must not be null", inner);
        assertEquals("Method name for field 'foo' should be 'getFoo'",
                "getFoo", inner.get("foo"));
    }
}
