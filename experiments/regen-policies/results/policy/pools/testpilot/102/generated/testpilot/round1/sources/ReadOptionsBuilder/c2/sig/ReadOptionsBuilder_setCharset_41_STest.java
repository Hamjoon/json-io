package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_STest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.ISO_8859_1;

        // Act
        ReadOptionsBuilder returned = builder.setCharset(expected);

        // Assert that the fluent API returns the same builder instance
        assertSame("setCharset should return the same builder instance", builder, returned);

        // Use reflection to verify the private charset field was set correctly
        Field charsetField = ReadOptionsBuilder.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Object actual = charsetField.get(builder);

        assertEquals("The charset field should be set to the value supplied", expected, actual);
    }
}
