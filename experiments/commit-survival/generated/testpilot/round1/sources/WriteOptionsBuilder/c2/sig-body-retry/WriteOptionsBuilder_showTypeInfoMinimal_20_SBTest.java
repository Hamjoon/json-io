package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoMinimal()} correctly configures the
 * {@link WriteOptions} instance to use {@link WriteOptions.ShowType#MINIMAL}.
 */
public class WriteOptionsBuilder_showTypeInfoMinimal_20_SBTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info and build the options object
        WriteOptions options = builder.showTypeInfoMinimal().build();

        // Assert: the ShowType should be MINIMAL
        assertNotNull("WriteOptions instance must not be null", options);
        assertEquals("showTypeInfo should be set to MINIMAL",
                WriteOptions.ShowType.MINIMAL,
                options.getShowTypeInfo());
    }
}
