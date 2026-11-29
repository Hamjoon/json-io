package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBDTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain the private static field that holds the permanent not‑custom‑written classes.
        Field setField = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        setField.setAccessible(true);

        // The field is expected to be a Set<Class<?>>. Clear it to have a clean start.
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) setField.get(null);
        if (baseSet != null) {
            baseSet.clear();
        } else {
            // If the field is null (unlikely), initialise it via reflection.
            // This mirrors the builder's internal behaviour – create a new HashSet.
            java.util.HashSet<Class<?>> newSet = new java.util.HashSet<>();
            setField.set(null, newSet);
            baseSet = newSet;
        }

        // Verify the set is empty before the call.
        assertTrue("Set should be empty before test", baseSet.isEmpty());

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);

        // After the call the set must contain the Dummy class.
        assertTrue("Set should contain Dummy class after addition",
                baseSet.contains(Dummy.class));

        // Adding the same class again must not create duplicates.
        int sizeAfterFirstAdd = baseSet.size();
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);
        assertEquals("Set size should remain unchanged when adding duplicate class",
                sizeAfterFirstAdd, baseSet.size());

        // Clean up: remove the test class to avoid side‑effects on other tests.
        baseSet.remove(Dummy.class);
    }
}
