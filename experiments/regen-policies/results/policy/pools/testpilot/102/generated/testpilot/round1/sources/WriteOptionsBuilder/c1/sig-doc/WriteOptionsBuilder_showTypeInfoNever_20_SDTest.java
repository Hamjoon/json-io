package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_SDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: create a fresh builder (default type‑info is IF_NEEDED)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type information
        builder.showTypeInfoNever();

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must have its TypeInfo set to NEVER
        assertEquals("TypeInfo should be set to NEVER after calling showTypeInfoNever()",
                     WriteOptions.TypeInfo.NEVER,
                     options.getTypeInfo());
    }
}
