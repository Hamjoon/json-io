package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_STest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Build a WriteOptions instance with type‑info explicitly disabled
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder
                .showTypeInfoNever()
                .build();

        // Verify (via reflection) that the internal typeInfo field is set to NEVER
        Field typeInfoField = options.getClass().getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object typeInfoValue = typeInfoField.get(options);

        assertNotNull("typeInfo field should not be null", typeInfoValue);
        assertEquals("TypeInfo should be set to NEVER when showTypeInfoNever() is used",
                "NEVER", typeInfoValue.toString());
    }
}
