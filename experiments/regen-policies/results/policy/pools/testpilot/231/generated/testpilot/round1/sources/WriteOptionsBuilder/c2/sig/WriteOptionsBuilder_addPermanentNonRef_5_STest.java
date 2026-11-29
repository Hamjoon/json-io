package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    // Simple dummy class used for testing
    public static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static Set that holds the permanent non‑ref classes.
        Field setField = WriteOptionsBuilder.class.getDeclaredField("permanentNonRefClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean state before the test runs.
        permanentSet.clear();
        assertFalse("Set should be empty before test", permanentSet.contains(Dummy.class));

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // Verify that the class was added.
        assertTrue("Set should contain Dummy after addPermanentNonRef", permanentSet.contains(Dummy.class));
        assertEquals("Set should contain exactly one entry", 1, permanentSet.size());

        // Adding the same class again must not create duplicates.
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertEquals("Set size should remain 1 after adding the same class again", 1, permanentSet.size());
    }
}
