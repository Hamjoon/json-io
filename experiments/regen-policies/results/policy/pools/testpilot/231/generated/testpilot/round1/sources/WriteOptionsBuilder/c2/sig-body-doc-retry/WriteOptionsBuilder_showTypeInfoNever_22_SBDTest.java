package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_SBDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type information and build the options
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert: the resulting WriteOptions must have showTypeInfo set to NEVER
        // Use reflection to obtain the (possibly private) field value
        Field f = WriteOptions.class.getDeclaredField("showTypeInfo");
        f.setAccessible(true);
        WriteOptions.ShowType actual = (WriteOptions.ShowType) f.get(options);

        assertEquals(WriteOptions.ShowType.NEVER, actual);
    }
}
