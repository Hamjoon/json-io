package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_STest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: obtain a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type information and build the options
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert: the resulting WriteOptions must have its internal typeInfo set to NEVER
        java.lang.reflect.Field field = options.getClass().getDeclaredField("typeInfo");
        field.setAccessible(true);
        Object typeInfo = field.get(options);
        assertNotNull("typeInfo field should not be null", typeInfo);
        assertEquals("NEVER", typeInfo.toString());
    }
}
