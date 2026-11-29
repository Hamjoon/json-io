package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_STest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info display
        builder.showTypeInfoMinimal();

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the minimal type‑info flag is set
        assertTrue("Minimal type‑info should be enabled", options.isShowTypeInfoMinimal());
    }
}
