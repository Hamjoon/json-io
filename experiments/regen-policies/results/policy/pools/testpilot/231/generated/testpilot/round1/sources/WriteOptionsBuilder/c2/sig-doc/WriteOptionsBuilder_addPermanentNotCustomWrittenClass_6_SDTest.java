package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SDTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain the private static field that holds the permanent not‑custom‑written classes.
        Field field = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NOT_CUSTOM_WRITTEN");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(null);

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
