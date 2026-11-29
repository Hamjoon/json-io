package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code ReadOptionsBuilder.addPermanentNonStandardSetter} method.
 */
public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – obtain the internal map that stores the permanent
        // non‑standard setters and clear it so the test starts from a clean
        // state.
        // -----------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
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
