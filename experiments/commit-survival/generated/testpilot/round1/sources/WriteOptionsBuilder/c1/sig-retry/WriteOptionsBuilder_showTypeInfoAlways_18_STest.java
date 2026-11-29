package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_STest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test and build the options
        WriteOptionsBuilder returned = builder.showTypeInfoAlways();
        WriteOptions options = builder.build();

        // Assert – the builder should be returned (fluent API)
        assertSame("showTypeInfoAlways should return the same builder instance", builder, returned);

        // Assert – the internal typeInfo setting must be set to ALWAYS
        // WriteOptions exposes the setting via a public getter.
        assertEquals("typeInfo should be set to ALWAYS after calling showTypeInfoAlways()",
                WriteOptions.TypeInfo.ALWAYS,
                options.getTypeInfo());
    }
}
