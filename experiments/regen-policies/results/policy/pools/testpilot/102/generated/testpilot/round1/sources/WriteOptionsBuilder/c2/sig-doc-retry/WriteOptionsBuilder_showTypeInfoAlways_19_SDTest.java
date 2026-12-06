package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link WriteOptionsBuilder#showTypeInfoAlways()}.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_19_SDTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable always‑show type information
        builder.showTypeInfoAlways();

        // Build the WriteOptions instance
        WriteOptions writeOptions = builder.build();   // returns com.cedarsoftware.io.WriteOptions

        // Assert: the enum value should be ALWAYS
        assertNotNull("typeInfo should not be null", writeOptions.getTypeInfo());
        assertEquals("typeInfo should be ALWAYS",
                WriteOptions.TypeInfo.ALWAYS,
                writeOptions.getTypeInfo());
    }
}
