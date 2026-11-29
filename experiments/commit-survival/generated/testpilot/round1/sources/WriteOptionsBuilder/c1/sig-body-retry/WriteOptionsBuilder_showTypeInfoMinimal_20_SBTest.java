package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

// The test verifies that WriteOptionsBuilder.showTypeInfoMinimal() correctly
// configures the underlying WriteOptions instance to use the MINIMAL
// type‑information setting.
public class WriteOptionsBuilder_showTypeInfoMinimal_20_SBTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info
        builder.showTypeInfoMinimal();

        // Build the options object to inspect its state
        WriteOptions options = builder.build();

        // Assert: the showTypeInfo field must be set to MINIMAL
        assertEquals(
                "showTypeInfo should be MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL,
                options.getShowTypeInfo()
        );
    }
}
