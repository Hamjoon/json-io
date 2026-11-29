package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SBTest {

    @Test
    public void testAddNotCustomWrittenClass() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add classes that should be recorded as "not custom written"
        builder.addNotCustomWrittenClass(String.class);
        builder.addNotCustomWrittenClass(Integer.class);

        // Build the options object that holds the internal state
        WriteOptions options = builder.build();

        // Assert: the options report the classes we added
        assertTrue("String.class should be registered as not custom written",
                options.isNotCustomWrittenClass(String.class));
        assertTrue("Integer.class should be registered as not custom written",
                options.isNotCustomWrittenClass(Integer.class));

        // And a class we never added should not be reported
        assertFalse("Long.class should NOT be registered as not custom written",
                options.isNotCustomWrittenClass(Long.class));
    }
}
