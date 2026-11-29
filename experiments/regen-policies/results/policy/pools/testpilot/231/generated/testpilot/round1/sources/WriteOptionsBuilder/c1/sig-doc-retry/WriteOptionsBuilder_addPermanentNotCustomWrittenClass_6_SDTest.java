package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;

/**
 * Regression test for {@link WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class)}.
 * <p>
 * The implementation stores the classes in a private static {@code Set}.  The exact
 * field name in the current version of json‑io is {@code PERMANENT_NOT_CUSTOM_WRITTEN_CLASSES}.
 * If the implementation changes the test will fail, which is the intended behaviour for
 * this regression test.
 */
public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SDTest {

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Access the internal static Set that holds the permanent not‑custom‑written classes.
        java.lang.reflect.Field field = WriteOptionsBuilder.class
                .getDeclaredField("PERMANENT_NOT_CUSTOM_WRITTEN_CLASSES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(null);

        // Ensure a clean start for the test.
        permanentSet.clear();

        // Define a dummy class to use in the test.
        class Dummy {}

        // Verify the class is not present before the call.
        assertFalse("Set should not contain Dummy before adding", permanentSet.contains(Dummy.class));

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);

        // Verify the class was added.
        assertTrue("Set should contain Dummy after adding", permanentSet.contains(Dummy.class));

        // Adding the same class again must not create duplicates.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);
        assertEquals("Set should contain exactly one entry for Dummy", 1, permanentSet.size());

        // Clean up after test to avoid side‑effects on other tests.
        permanentSet.clear();
    }
}
