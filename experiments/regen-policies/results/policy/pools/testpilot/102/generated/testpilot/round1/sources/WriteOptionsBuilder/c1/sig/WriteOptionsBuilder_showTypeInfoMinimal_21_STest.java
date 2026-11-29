package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_STest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info and build the options instance
        WriteOptions options = builder.showTypeInfoMinimal()
                                      .build();

        // Assert: the resulting WriteOptions must have its typeInfo set to MINIMAL
        assertEquals("showTypeInfoMinimal() should configure typeInfo to MINIMAL",
                     WriteOptions.TypeInfo.MINIMAL,
                     options.getTypeInfo());
    }
}
