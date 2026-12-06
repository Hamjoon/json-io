package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_STest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify the default state (the flag should be false before the call)
        Field flagField = WriteOptionsBuilder.class.getDeclaredField("writeEnumsAsString");
        flagField.setAccessible(true);
        assertFalse("writeEnumsAsString flag should be false by default", (boolean) flagField.get(builder));

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.writeEnumsAsString();

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("writeEnumsAsString should return the same builder instance", builder, returned);

        // Assert: the internal flag is now true
        assertTrue("writeEnumsAsString flag should be true after invocation", (boolean) flagField.get(builder));
    }
}
