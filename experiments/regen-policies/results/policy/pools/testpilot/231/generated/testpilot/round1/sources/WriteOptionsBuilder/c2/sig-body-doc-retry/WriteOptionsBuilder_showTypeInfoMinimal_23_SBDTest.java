package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SBDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info handling
        builder.showTypeInfoMinimal();

        // Build the WriteOptions instance that the builder holds internally
        WriteOptions options = builder.build();

        // Assert: the options object is not null and its show‑type‑info setting is MINIMAL
        assertNotNull("The WriteOptions instance should not be null", options);
        assertEquals("showTypeInfo should be set to MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL, options.getShowTypeInfo());
    }
}
