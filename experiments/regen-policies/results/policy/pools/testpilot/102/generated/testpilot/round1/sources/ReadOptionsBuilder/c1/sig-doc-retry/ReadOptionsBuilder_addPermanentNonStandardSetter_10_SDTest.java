package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // The internal map that stores the permanent non‑standard setters may have
        // different names depending on the library version.  Try the known names.
        Field mapField;
        try {
            mapField = ReadOptionsBuilder.class.getDeclaredField("NON_STANDARD_SETTERS");
        } catch (NoSuchFieldException e) {
            // Fallback for newer/older versions where the field was renamed.
            mapField = ReadOptionsBuilder.class.getDeclaredField("NON_STANDARD_SETTERS_MAP");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardSetters =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the class we are going to test.
        nonStandardSetters.remove(Throwable.class);

        // Call the method under test.
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");

        // Verify that the mapping was added correctly.
        Map<String, String> classMap = nonStandardSetters.get(Throwable.class);
        assertNotNull("The inner map for Throwable should have been created", classMap);
        assertEquals("The alias for field 'cause' should be 'initCause'",
                "initCause", classMap.get("cause"));
    }
}
