package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder.TypeInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_SDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable minimal type‑info output
        builder.showTypeInfoMinimal();

        // Build the immutable options object
        WriteOptions options = builder.build();

        // Assert – the resulting options must contain the MINIMAL setting
        assertNotNull("WriteOptions should not be null", options);
        assertEquals("TypeInfo should be set to MINIMAL",
                TypeInfo.MINIMAL,
                options.typeInfo());
    }
}
