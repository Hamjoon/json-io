package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_SDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: obtain a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: configure the builder to never show type information
        builder.showTypeInfoNever();
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must have its TypeInfo set to NEVER
        assertEquals(WriteOptions.TypeInfo.NEVER, options.getTypeInfo());
    }
}
