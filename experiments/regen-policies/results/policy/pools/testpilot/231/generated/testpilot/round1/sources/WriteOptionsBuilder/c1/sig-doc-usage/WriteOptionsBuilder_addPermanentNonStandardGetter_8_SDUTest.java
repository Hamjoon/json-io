package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDUTest {

    /**
     * Verifies that {@code WriteOptionsBuilder.addPermanentNonStandardGetter} stores the
     * supplied class/field/method triple in the builder's internal permanent‑getter map.
     *
     * The test accesses the private static {@code permanentNonStandardGetters} field via
     * reflection, adds a known entry, checks that the entry is present, and finally removes
     * the entry so that other tests are not affected.
     */
    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // --- arrange ---------------------------------------------------------
        Class<?> targetClass = String.class;          // any concrete class with a known method
        String fieldName   = "len";                  // arbitrary logical field name
        String methodName  = "length";               // existing method on String

        // Obtain the private static map that holds the permanent non‑standard getters.
        // The field name in the current JSON‑IO source is "permanentNonStandardGetters".
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentNonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the class under test.
        Map<String, String> previous = permanentMap.remove(targetClass);

        try {
            // --- act -----------------------------------------------------------
            WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, fieldName, methodName);

            // --- assert --------------------------------------------------------
            Map<String, String> inner = permanentMap.get(targetClass);
            assertNotNull("The inner map for the target class should have been created", inner);
            assertEquals("The method name stored for the field is incorrect",
                    methodName, inner.get(fieldName));
        } finally {
            // --- cleanup --------------------------------------------------------
            // Restore the original state to avoid side‑effects for other tests.
            if (previous != null) {
                permanentMap.put(targetClass, previous);
            } else {
                permanentMap.remove(targetClass);
            }
        }
    }
}
