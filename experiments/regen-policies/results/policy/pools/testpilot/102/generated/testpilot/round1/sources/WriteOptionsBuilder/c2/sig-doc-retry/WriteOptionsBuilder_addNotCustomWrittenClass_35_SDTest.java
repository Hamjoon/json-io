package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_35_SDTest {

    // Simple dummy class used for testing
    private static class DummyClass {}

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Create a builder instance directly (the static builder() method is not available)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that the method returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(DummyClass.class);
        assertSame("addNotCustomWrittenClass should return the same builder for chaining", builder, returned);

        // Build the options
        WriteOptions options = builder.build();
        assertNotNull("WriteOptions should not be null", options);

        // Use reflection to obtain the internal not‑custom‑written‑class set
        Field field = options.getClass().getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomWrittenClasses = (Set<Class<?>>) field.get(options);

        // The set must be initialized and contain the class we added
        assertNotNull("Not‑custom written class set should be initialized", notCustomWrittenClasses);
        assertTrue("The not‑custom written class set must contain DummyClass",
                notCustomWrittenClasses.contains(DummyClass.class));
    }
}
