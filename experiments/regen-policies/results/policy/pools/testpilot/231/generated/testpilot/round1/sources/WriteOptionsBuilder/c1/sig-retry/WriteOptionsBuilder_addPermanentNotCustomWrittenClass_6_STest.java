package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_STest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Find the private static Set that holds the permanent not‑custom‑written classes.
        // The exact field name may change between library versions, so we locate it
        // by looking for a static field of type Set<?>.
        Field setField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Set.class.isAssignableFrom(f.getType())) {
                setField = f;
                break;
            }
        }
        assertNotNull("Could not locate the static Set field in WriteOptionsBuilder", setField);
        setField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean state for this test – remove the Dummy class if it was left over from a previous run
        permanentSet.remove(Dummy.class);

        // Verify that the set does not contain Dummy before the call
        assertFalse("Set should not contain Dummy before adding", permanentSet.contains(Dummy.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);

        // Verify that Dummy is now present in the set
        assertTrue("Set should contain Dummy after adding", permanentSet.contains(Dummy.class));

        // Capture the size after first addition
        int sizeAfterFirstAdd = permanentSet.size();

        // Call the method again with the same class – the set should not grow (no duplicates)
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);
        assertEquals("Set size should remain unchanged after adding the same class again",
                sizeAfterFirstAdd, permanentSet.size());

        // Clean up – remove Dummy so other tests are not affected
        permanentSet.remove(Dummy.class);
        assertFalse("Set should be cleaned up after test", permanentSet.contains(Dummy.class));
    }
}
