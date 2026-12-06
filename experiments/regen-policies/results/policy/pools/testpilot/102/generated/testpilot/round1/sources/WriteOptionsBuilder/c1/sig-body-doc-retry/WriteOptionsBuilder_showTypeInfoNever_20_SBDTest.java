package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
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

        // Act: invoke the method under test and build the options instance
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert: the internal showTypeInfo field must be set to NEVER
        // Use the public accessor instead of reflection (the field is not directly visible)
        WriteOptions.ShowType actual = options.getShowTypeInfo();

        assertEquals("showTypeInfo should be set to NEVER",
                WriteOptions.ShowType.NEVER, actual);
    }
}
