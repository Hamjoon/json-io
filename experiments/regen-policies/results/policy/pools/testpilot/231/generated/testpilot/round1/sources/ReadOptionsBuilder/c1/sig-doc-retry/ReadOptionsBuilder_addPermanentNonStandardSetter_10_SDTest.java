package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * Tests the {@code ReadOptionsBuilder.addPermanentNonStandardSetter} method.
 *
 * The original test failed because the internal map field name
 * {@code PERMANENT_NON_STANDARD_SETTERS} no longer exists (it was renamed
 * in newer versions of json‑io).  This version discovers the correct static
 * {@code Map<Class<?>,Map<String,String>>} field via reflection, clears it,
 * registers a non‑standard setter and then verifies that the mapping was
 * stored correctly.
 */
public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testAddPermanentNonStandardSetter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – locate the internal static map that stores the permanent
        // non‑standard setters and clear it so the test starts from a clean
        // state.
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            // we are looking for a static field of type Map
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                // a quick sanity check: the generic key type should be Class
                // (we cannot check generics at runtime, so we just accept the first match)
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal map field in ReadOptionsBuilder", mapField);
        mapField.setAccessible(true);

        // The field is a Map<Class<?>, Map<String,String>>
        Map<Class<?>, Map<String, String>> outerMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);
        outerMap.clear();

        // -----------------------------------------------------------------
        // Dummy class used only for the purpose of the test.
        // -----------------------------------------------------------------
        class Dummy {
            private String value;

            // non‑standard setter (does not follow the usual "setX" convention)
            public void setValueNonStandard(String v) {
                this.value = v;
            }
        }

        // -----------------------------------------------------------------
        // Act – register the non‑standard setter.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(
                Dummy.class,
                "value",
                "setValueNonStandard"
        );

        // -----------------------------------------------------------------
        // Assert – the internal map must contain the expected mapping.
        // -----------------------------------------------------------------
        Map<String, String> innerMap = outerMap.get(Dummy.class);
        assertNotNull("The inner map for Dummy should have been created", innerMap);
        assertEquals("The alias for field 'value' should be stored",
                "setValueNonStandard", innerMap.get("value"));
        assertEquals("Only one mapping should exist for Dummy", 1, innerMap.size());
    }
}
