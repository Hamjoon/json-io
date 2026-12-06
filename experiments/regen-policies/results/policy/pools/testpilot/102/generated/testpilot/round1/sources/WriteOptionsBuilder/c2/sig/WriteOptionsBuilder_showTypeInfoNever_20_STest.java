package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_STest {

    @Test
    public void testShowTypeInfoNever() {
        // Build a WriteOptions instance with showTypeInfoNever()
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                                                         .showTypeInfoNever();

        // The builder should return itself for fluent chaining
        assertNotNull("Builder should not be null", builder);

        // Build the final WriteOptions object
        WriteOptions options = builder.build();

        // Verify that the type‑info setting is the expected NEVER value
        // WriteOptions uses an enum TypeInfo with a value NEVER
        assertEquals("TypeInfo should be set to NEVER",
                     WriteOptions.TypeInfo.NEVER,
                     options.getTypeInfo());
    }
}
