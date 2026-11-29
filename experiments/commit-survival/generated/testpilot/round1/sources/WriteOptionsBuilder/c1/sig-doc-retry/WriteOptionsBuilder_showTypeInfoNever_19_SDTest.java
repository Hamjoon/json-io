package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: create a fresh builder with default settings
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.showTypeInfoNever();

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("showTypeInfoNever should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify that the type‑info flag is set to NEVER
        WriteOptions options = builder.build();
        assertNotNull("WriteOptions should not be null", options);
        // The enum constant name for the NEVER setting is "NEVER"
        assertEquals("TypeInfo should be set to NEVER after calling showTypeInfoNever()",
                "NEVER", options.getTypeInfo().name());
    }
}
