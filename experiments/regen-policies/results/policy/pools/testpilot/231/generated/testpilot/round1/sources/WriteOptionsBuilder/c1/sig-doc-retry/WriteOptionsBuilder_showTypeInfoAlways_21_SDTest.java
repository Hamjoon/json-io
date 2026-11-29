package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_21_SDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Build a WriteOptions instance with the "always show type info" flag enabled
        WriteOptionsBuilder builder = new WriteOptionsBuilder(); // <-- fixed instantiation
        builder.showTypeInfoAlways();
        WriteOptions options = builder.build();

        // Basic sanity checks
        assertNotNull("WriteOptions should not be null", options);

        // The WriteOptions class stores the type‑info setting in a private field named "typeInfo".
        // Use reflection to verify that the field is set to the enum constant that represents
        // the "always" behaviour (FULL in the current Json‑IO implementation).
        Object typeInfo = getPrivateField(options, "typeInfo");
        assertNotNull("typeInfo field should be set", typeInfo);
        assertEquals("typeInfo should be set to FULL (always show type info)",
                     "FULL", typeInfo.toString());
    }

    /**
     * Helper that extracts a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
