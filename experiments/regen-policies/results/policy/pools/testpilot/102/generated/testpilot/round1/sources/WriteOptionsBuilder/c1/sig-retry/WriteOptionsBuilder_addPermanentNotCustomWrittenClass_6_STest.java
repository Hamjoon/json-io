package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_STest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add the same class twice (the method should behave like a Set)
        builder.addPermanentNotCustomWrittenClass(Dummy.class);
        builder.addPermanentNotCustomWrittenClass(Dummy.class);

        // Build the WriteOptions instance to inspect the internal state
        WriteOptions options = builder.build();

        // --------------------------------------------------------------------
        // The WriteOptions class does not expose a public getter for the
        // permanent‑not‑custom‑written class set.  Use reflection to obtain the
        // private field directly.  This keeps the test in the same package
        // (com.cedarsoftware.io) and works regardless of the exact getter name.
        // --------------------------------------------------------------------
        java.lang.reflect.Field field = WriteOptions.class
                .getDeclaredField("permanentNotCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(options);

        // Assert – the class should be present exactly once in the set
        assertNotNull("Permanent not‑custom‑written set must not be null", permanentSet);
        assertThat("Set should contain the Dummy class", permanentSet, Matchers.hasItem(Dummy.class));
        assertEquals("Set should contain exactly one entry", 1, permanentSet.size());
    }
}
