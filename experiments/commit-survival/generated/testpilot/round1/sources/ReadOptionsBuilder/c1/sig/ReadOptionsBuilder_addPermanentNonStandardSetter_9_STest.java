package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_STest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple dummy class to use as the target of the non‑standard setter
        class Dummy {}

        // locate the private static map that holds the permanent non‑standard setters
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("nonstandard")) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the permanent non‑standard setter map in ReadOptionsBuilder", mapField);
        mapField.setAccessible(true);

        // ensure a clean state for the test
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);
        permanentMap.clear();

        // ----- act -----------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "fieldName", "jsonAlias");

        // ----- assert --------------------------------------------------------
        assertTrue("The permanent map should contain an entry for Dummy.class", permanentMap.containsKey(Dummy.class));

        Map<String, String> inner = permanentMap.get(Dummy.class);
        assertNotNull("The inner map for Dummy.class should not be null", inner);
        assertEquals("The alias for 'fieldName' should be stored as 'jsonAlias'", "jsonAlias", inner.get("fieldName"));
    }
}
