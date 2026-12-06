package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_SBDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info output
        builder.showTypeInfoMinimal();

        // Build the options object to inspect the internal state
        WriteOptions options = builder.build();

        // Assert: the showTypeInfo flag must be set to MINIMAL
        assertNotNull("WriteOptions should not be null after build()", options);
        assertEquals(
                "showTypeInfo should be MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL,
                options.getShowTypeInfo()
        );
    }
}
