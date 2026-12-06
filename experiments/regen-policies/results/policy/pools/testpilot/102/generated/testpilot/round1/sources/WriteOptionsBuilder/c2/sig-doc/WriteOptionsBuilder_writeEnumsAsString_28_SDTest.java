package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertTrue;

/**
 * Tests that {@link WriteOptionsBuilder#writeEnumsAsString()} correctly configures the
 * resulting {@link WriteOptions} to write enums as their {@code name()} string.
 */
public class WriteOptionsBuilder_writeEnumsAsString_28_SDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – enable the option to write enums as strings and build the options object
        builder.writeEnumsAsString();
        Object writeOptions = builder.build();   // the concrete type is WriteOptions

        // Assert – the internal flag `writeEnumsAsString` must be true
        Field flag = writeOptions.getClass().getDeclaredField("writeEnumsAsString");
        flag.setAccessible(true);
        boolean flagValue = (boolean) flag.get(writeOptions);
        assertTrue("writeEnumsAsString flag should be true after invoking writeEnumsAsString()", flagValue);
    }
}
