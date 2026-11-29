package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SDTest {

    // a simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain the private static set that holds the permanent “not‑custom‑written” classes.
        // The field name has changed in different library versions, so try both possible names.
        Field field;
        try {
            field = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NOT_CUSTOM_WRITTEN_CLASSES");
        } catch (NoSuchFieldException e) {
            // fallback for older/ newer versions where the field name is singular
            field = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NOT_CUSTOM_WRITTEN_CLASS");
        }
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(null);

        // Ensure a clean start – the set must not already contain Dummy
        permanentSet.remove(Dummy.class);
        assertFalse("Pre‑condition failed: set already contains Dummy", permanentSet.contains(Dummy.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);

        // Verify that Dummy has been added to the permanent set
        assertTrue("Dummy should have been added to the permanent not‑custom‑written set",
                permanentSet.contains(Dummy.class));

        // Clean‑up: remove Dummy so that other tests are not affected
        permanentSet.remove(Dummy.class);
    }
}
