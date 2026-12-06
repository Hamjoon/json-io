package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_STest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: obtain a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: configure the builder to never show type information and build the options
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert: the resulting WriteOptions must have its typeInfo set to NEVER
        assertEquals("TypeInfo should be set to NEVER when showTypeInfoNever() is used",
                WriteOptions.TypeInfo.NEVER, options.getTypeInfo());
    }
}
