package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code writeEnumsAsString()} option on {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_writeEnumsAsString_30_SDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange – create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the option to write enums as their name (String)
        builder.writeEnumsAsString();

        // Assert – the internal flag that controls this behaviour must be true.
        // The flag name is inferred from the source comment; if the implementation
        // changes the field name, the test will fail, which is appropriate for
        // verifying the contract of the public API.
        Field flagField = WriteOptionsBuilder.class.getDeclaredField("writeEnumsAsString");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(builder);

        assertTrue("writeEnumsAsString flag should be true after invoking writeEnumsAsString()", flagValue);
    }
}
