package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoNever()}.
 */
public class WriteOptionsBuilder_showTypeInfoNever_20_SBDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test and build the options instance
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert: the internal showTypeInfo field must be set to NEVER
        // Use reflection to access the possibly package‑private field
        Field field = WriteOptions.class.getDeclaredField("showTypeInfo");
        field.setAccessible(true);
        Object value = field.get(options);

        // The enum constant is WriteOptions.ShowType.NEVER
        assertEquals("showTypeInfo should be set to NEVER",
                WriteOptions.ShowType.NEVER, value);
    }
}
