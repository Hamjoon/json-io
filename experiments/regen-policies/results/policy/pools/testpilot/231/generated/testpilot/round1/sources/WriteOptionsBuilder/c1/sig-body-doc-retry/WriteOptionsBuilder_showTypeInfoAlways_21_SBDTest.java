package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_21_SBDTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Obtain the built WriteOptions instance (the builder creates a fresh instance on each call to build())
        WriteOptions options = builder.build();

        // Assert: the value should be WriteOptions.ShowType.ALWAYS
        assertEquals(WriteOptions.ShowType.ALWAYS, options.getShowTypeInfo());
    }
}
