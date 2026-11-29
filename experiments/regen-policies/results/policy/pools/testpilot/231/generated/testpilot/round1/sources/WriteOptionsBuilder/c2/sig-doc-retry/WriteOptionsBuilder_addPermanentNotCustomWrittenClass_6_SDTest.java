package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SDTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    /**
     * Retrieves the private static {@code Set<Class<?>>} that holds the permanent
     * not‑custom‑written classes from {@link WriteOptionsBuilder}.  The field name
     * has changed between library versions (it was {@code PERMANENT_NOT_CUSTOM_WRITTEN}
     * in older releases and {@code PERMANENT_NOT_CUSTOM_WRITTEN_CLASSES} in newer
     * ones).  This helper tries both names and fails fast if neither is present.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getPermanentSet() throws Exception {
        Class<?> clazz = WriteOptionsBuilder.class;
        Field field;
        try {
            field = clazz.getDeclaredField("PERMANENT_NOT_CUSTOM_WRITTEN");
        } catch (NoSuchFieldException e) {
            // Try the newer name used in recent releases
            field = clazz.getDeclaredField("PERMANENT_NOT_CUSTOM_WRITTEN_CLASSES");
        }
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(null);
    }

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain the private static set that holds the permanent not‑custom‑written classes.
        Set<Class<?>> permanentSet = getPermanentSet();

        // Ensure a clean state before the test runs.
        permanentSet.clear();

        // Add the Dummy class using the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);

        // Verify that the class was added.
        assertTrue("Dummy class should be present after first addition",
                permanentSet.contains(Dummy.class));

        // Adding the same class again should not create duplicates.
        int sizeAfterFirstAdd = permanentSet.size();
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);
        assertEquals("Set size should remain unchanged when adding the same class again",
                sizeAfterFirstAdd, permanentSet.size());

        // Clean up after test to avoid side‑effects on other tests.
        permanentSet.clear();
    }
}
