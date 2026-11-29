package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoMinimal()}.
 */
public class WriteOptionsBuilder_showTypeInfoMinimal_23_STest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info handling
        WriteOptions options = builder.showTypeInfoMinimal().build();

        // Assert: the resulting WriteOptions must have the MINIMAL TypeInfo setting
        assertEquals("showTypeInfoMinimal() should configure the builder to use MINIMAL type info",
                WriteOptions.TypeInfo.MINIMAL,
                options.getTypeInfo());
    }
}
