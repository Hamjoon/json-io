package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SDTest {

    // A simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static field that holds the permanent non‑referenceable classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentNonRefClasses");
        field.setAccessible(true);

        // The field is a Set<Class<?>> – retrieve it
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(null);

        // Ensure a clean state before the test runs
        permanentSet.clear();

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // Verify that the class was added to the internal set
        assertTrue("Dummy class should be registered as permanent non‑ref",
                permanentSet.contains(Dummy.class));

        // Clean up after ourselves to avoid side‑effects on other tests
        permanentSet.clear();
    }
}
