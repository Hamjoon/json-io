package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoNever()}.
 */
public class WriteOptionsBuilder_showTypeInfoNever_20_SBDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoNever();

        // Build the WriteOptions instance from the builder
        WriteOptions options = builder.build();

        // Assert: the value should be WriteOptions.ShowType.NEVER
        assertEquals(
                "showTypeInfo should be set to NEVER after calling showTypeInfoNever()",
                WriteOptions.ShowType.NEVER,
                options.getShowTypeInfo()
        );
    }
}
