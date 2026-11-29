package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_STest {

    // Simple class used for testing
    private static class TestClass {}

    /**
     * Verifies that {@code WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class<?>)} correctly
     * registers the supplied class in the builder's internal permanent‑not‑custom‑written set.
     * The test also checks that adding the same class twice does not create duplicate entries.
     */
    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain a fresh builder instance (using the public constructor – the static builder() method
        // does not exist in the version of WriteOptionsBuilder used for this test).
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The internal set should start empty
        Set<Class<?>> initialSet = getPermanentNotCustomWrittenClasses(builder);
        assertTrue("Initial permanentNotCustomWrittenClasses set should be empty", initialSet.isEmpty());

        // Add a class and verify it appears in the set
        builder.addPermanentNotCustomWrittenClass(TestClass.class);
        Set<Class<?>> afterFirstAdd = getPermanentNotCustomWrittenClasses(builder);
        assertEquals("Set should contain exactly one entry after first add", 1, afterFirstAdd.size());
        assertTrue("Set should contain TestClass after first add", afterFirstAdd.contains(TestClass.class));

        // Add the same class again and verify the set size does not increase (no duplicates)
        builder.addPermanentNotCustomWrittenClass(TestClass.class);
        Set<Class<?>> afterSecondAdd = getPermanentNotCustomWrittenClasses(builder);
        assertEquals("Set size should remain 1 after adding the same class again", 1, afterSecondAdd.size());
        assertTrue("Set should still contain TestClass after second add", afterSecondAdd.contains(TestClass.class));
    }

    /**
     * Uses reflection to obtain the private {@code permanentNotCustomWrittenClasses} field from the builder.
     *
     * @param builder the WriteOptionsBuilder instance
     * @return the mutable Set holding the permanent‑not‑custom‑written classes
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getPermanentNotCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentNotCustomWrittenClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(builder);
    }
}
