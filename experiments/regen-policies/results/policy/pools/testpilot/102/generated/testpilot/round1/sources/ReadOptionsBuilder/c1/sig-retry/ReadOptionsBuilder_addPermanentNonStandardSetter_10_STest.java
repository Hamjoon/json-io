package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonStandardSetter(Class, String, String)}.
 *
 * The original test failed because the internal map that stores the permanent
 * non‑standard setters is named {@code PERMANENT_NON_STANDARD_SETTERS} (all caps)
 * in the current version of json‑io.  The test now looks up the field using the
 * correct name, falling back to the old name for compatibility with older
 * library versions.
 */
public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_STest {

    /** Simple dummy class used as the target for the non‑standard setter registration. */
    public static class Dummy {
        public String myField;
    }

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the private static map that holds the permanent non‑standard setters.
        // --------------------------------------------------------------------
        Field mapField;
        try {
            // Current library version (json‑io 4.x) uses an all‑caps constant name.
            mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_SETTERS");
        } catch (NoSuchFieldException e) {
            // Older versions used a camel‑case name – keep the fallback for safety.
            mapField = ReadOptionsBuilder.class.getDeclaredField("permanentNonStandardSetters");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // --------------------------------------------------------------------
        // 2. Ensure a clean state for the Dummy class (remove any previous entry).
        // --------------------------------------------------------------------
        permanentMap.remove(Dummy.class);

        // --------------------------------------------------------------------
        // 3. Call the method under test.
        // --------------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "myField", "myAlias");

        // --------------------------------------------------------------------
        // 4. Verify that the mapping was stored correctly.
        // --------------------------------------------------------------------
        Map<String, String> innerMap = permanentMap.get(Dummy.class);
        assertNotNull("The inner map for Dummy should have been created", innerMap);
        assertEquals("The alias for 'myField' should be stored as 'myAlias'",
                "myAlias", innerMap.get("myField"));

        // --------------------------------------------------------------------
        // 5. Clean up – remove the entry so other tests are not affected.
        // --------------------------------------------------------------------
        permanentMap.remove(Dummy.class);
    }
}
