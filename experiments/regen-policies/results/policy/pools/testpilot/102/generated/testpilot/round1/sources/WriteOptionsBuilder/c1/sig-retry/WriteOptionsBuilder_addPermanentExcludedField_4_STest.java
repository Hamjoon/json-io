package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIo;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_STest {

    // Simple dummy class used for testing the permanent exclusion mechanism
    public static class Dummy {
        public String secret;
        public String visible;
    }

    /**
     * After each test we clean any static map that might have been modified by the test.
     * The exact name of the map is an implementation detail, therefore we locate it
     * by type (Map) and clear the entry for {@link Dummy}.
     */
    @After
    public void cleanUp() throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) f.get(null);
                if (map != null) {
                    map.remove(Dummy.class);
                }
            }
        }
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Ensure a clean state before the test runs.
        cleanUp();

        // Call the method under test.
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");

        // Verify that the permanent exclusion works when serialising.
        Dummy d = new Dummy();
        d.secret = "top‑secret";
        d.visible = "public";

        String json = JsonIo.toJson(d);
        assertNotNull("JSON output should not be null", json);
        assertFalse("JSON should not contain the permanently excluded field 'secret'",
                json.contains("secret"));
        assertTrue("JSON should contain the non‑excluded field 'visible'",
                json.contains("visible"));
        assertTrue("JSON should contain the value of the visible field",
                json.contains("public"));

        // Adding the same field again must not cause any side‑effects.
        // We inspect the internal map via reflection (field name is not relied upon).
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal permanent‑exclusion map", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> permanentMap = (Map<Class<?>, Set<String>>) mapField.get(null);
        Set<String> excluded = permanentMap.get(Dummy.class);
        assertNotNull("Excluded set for Dummy should exist", excluded);
        int sizeBefore = excluded.size();

        // Add the same field again.
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");
        int sizeAfter = excluded.size();

        assertEquals("Adding the same field again must not change the set size",
                sizeBefore, sizeAfter);
    }
}
