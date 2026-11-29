package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBTest {

    // A simple dummy class used for testing
    private static class DummyClass {}

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain the private static Set that holds the permanent not‑custom‑written classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNotCustomWritten = (Set<Class<?>>) field.get(null);

        // Ensure the test class is not already present
        assertFalse("DummyClass should not be present before the test", baseNotCustomWritten.contains(DummyClass.class));

        int sizeBefore = baseNotCustomWritten.size();

        // Call the method under test
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);

        // Verify that the class was added
        assertTrue("DummyClass should have been added", baseNotCustomWritten.contains(DummyClass.class));
        assertEquals("Set size should have increased by one", sizeBefore + 1, baseNotCustomWritten.size());

        // Clean up: remove the class so other tests are not affected
        try {
            // nothing – cleanup is performed in finally block
        } finally {
            baseNotCustomWritten.remove(DummyClass.class);
        }

        // Verify cleanup
        assertFalse("DummyClass should have been removed during cleanup", baseNotCustomWritten.contains(DummyClass.class));
    }
}
