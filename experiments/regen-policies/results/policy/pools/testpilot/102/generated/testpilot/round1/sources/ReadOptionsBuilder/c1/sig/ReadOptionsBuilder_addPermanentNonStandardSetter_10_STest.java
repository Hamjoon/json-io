package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonStandardSetter(Class, String, String)}.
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
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentNonStandardSetters");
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
