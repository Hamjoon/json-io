package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_STest {

    @Test
    public void testShowTypeInfoNever() {
        // Build WriteOptions with the showTypeInfoNever() configuration
        WriteOptions options = WriteOptionsBuilder.builder()
                .showTypeInfoNever()
                .build();

        // Verify that the options object is created
        assertNotNull("WriteOptions should not be null", options);

        // Verify that the type‑info setting is the expected NEVER value
        assertEquals("TypeInfo should be set to NEVER",
                WriteOptions.TypeInfo.NEVER,
                options.getTypeInfo());
    }
}
