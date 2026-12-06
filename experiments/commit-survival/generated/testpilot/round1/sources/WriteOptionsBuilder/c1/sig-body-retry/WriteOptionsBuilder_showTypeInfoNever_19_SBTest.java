package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SBTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type information
        builder.showTypeInfoNever();

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the showTypeInfo field must be set to NEVER
        assertEquals(
                "showTypeInfo should be set to NEVER after calling showTypeInfoNever()",
                WriteOptions.ShowType.NEVER,
                options.getShowTypeInfo()
        );
    }
}
