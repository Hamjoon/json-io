package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBTest {

    // A simple test class to use as a marker.
    private static class DummyClass {}

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain the private static Set that holds the permanent not‑custom‑written classes.
        Field setField = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean state before the test.
        baseSet.clear();

        // Verify the set does not contain the test class initially.
        assertFalse("Set should not contain DummyClass before adding", baseSet.contains(DummyClass.class));

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);

        // Verify that the class was added.
        assertTrue("Set should contain DummyClass after adding", baseSet.contains(DummyClass.class));

        // Clean up for any subsequent tests.
        baseSet.clear();
    }
}
