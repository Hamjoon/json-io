package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_19_SDTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange – obtain a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – configure the builder to always show type information and build the options
        WriteOptions options = builder.showTypeInfoAlways().build();

        // Assert – the resulting WriteOptions must contain the ALWAYS enum value
        assertEquals(WriteOptionsBuilder.TypeInfo.ALWAYS, options.getTypeInfo());
    }
}
