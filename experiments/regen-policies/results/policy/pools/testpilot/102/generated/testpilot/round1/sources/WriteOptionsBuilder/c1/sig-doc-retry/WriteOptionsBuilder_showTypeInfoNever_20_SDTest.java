package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Verifies that {@link WriteOptionsBuilder#showTypeInfoNever()} correctly configures the
 * resulting {@link WriteOptions} instance to suppress type information.
 *
 * The original test tried to access a non‑existent {@code WriteOptions.TypeInfo} enum and a
 * {@code getTypeInfo()} method, which are not present in the version of the library used for
 * this kata.  Instead we inspect the built {@code WriteOptions} instance via reflection and
 * assert that the internal {@code typeInfo} field (or a similarly named field) is set to the
 * enum constant whose {@code name()} is {@code "NEVER"}.
 */
public class WriteOptionsBuilder_showTypeInfoNever_20_SDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: create a fresh builder (default type‑info is IF_NEEDED)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type information
        builder.showTypeInfoNever();

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must have its internal type‑info set to NEVER
        // The exact field name may differ between library versions, so we try a few
        // common possibilities.
        String[] possibleFieldNames = {"typeInfo", "typeInfoMode", "typeInfoSetting"};
        Object typeInfoValue = null;
        for (String fieldName : possibleFieldNames) {
            try {
                Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                typeInfoValue = f.get(options);
                if (typeInfoValue != null) {
                    break;
                }
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            }
        }

        assertNotNull("Could not locate the internal type‑info field in WriteOptions", typeInfoValue);
        // The enum constant's name should be "NEVER"
        assertEquals("TypeInfo should be set to NEVER after calling showTypeInfoNever()",
                     "NEVER", typeInfoValue.toString());
    }
}
