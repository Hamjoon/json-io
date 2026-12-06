package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoNever()}.
 */
public class WriteOptionsBuilder_showTypeInfoNever_22_SDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – configure the builder to never show type information
        builder.showTypeInfoNever();

        // Build the WriteOptions instance
        Object writeOptions = builder.build();

        // Assert – the internal type‑info flag must be set to NEVER.
        // The WriteOptions class stores this flag in a field of enum type TypeInfo,
        // but the exact field name is not part of the public API.  We locate the field
        // by its type (the enum) and then verify its value.
        try {
            Field typeInfoField = null;
            for (Field f : writeOptions.getClass().getDeclaredFields()) {
                if (f.getType().getSimpleName().equals("TypeInfo") && f.getType().isEnum()) {
                    typeInfoField = f;
                    break;
                }
            }

            if (typeInfoField == null) {
                fail("WriteOptions does not contain a field of enum type 'TypeInfo'");
                return; // unreachable, but keeps the compiler happy
            }

            typeInfoField.setAccessible(true);
            Object typeInfoValue = typeInfoField.get(writeOptions);
            assertNotNull("typeInfo field should not be null", typeInfoValue);
            // The enum constant's name should be "NEVER"
            assertEquals("NEVER", typeInfoValue.toString());
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'typeInfo' field: " + e);
        }
    }
}
