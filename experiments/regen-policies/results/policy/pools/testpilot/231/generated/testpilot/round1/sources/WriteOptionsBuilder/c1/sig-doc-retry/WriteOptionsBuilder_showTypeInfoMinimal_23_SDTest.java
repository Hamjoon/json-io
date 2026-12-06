package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the minimal type‑info setting
        builder.showTypeInfoMinimal();

        // Build the options object that the builder creates
        WriteOptions options = builder.build();

        // Assert – the options should report the MINIMAL type‑info setting.
        // WriteOptions exposes the setting via the getTypeInfo() method.
        WriteOptions.TypeInfo typeInfo = options.getTypeInfo();

        assertNotNull("typeInfo should not be null", typeInfo);
        assertEquals("The typeInfo should be MINIMAL", WriteOptions.TypeInfo.MINIMAL, typeInfo);
    }
}
