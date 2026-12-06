package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_SDTest {

    @Test
    public void testIsoDateTimeFormat() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.isoDateTimeFormat();

        // Assert – the built WriteOptions must contain the ISO pattern
        WriteOptions options = builder.build();

        assertEquals("yyyy-MM-dd'T'HH:mm:ss", options.getDateTimeFormat());
    }
}
