package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Build the ReadOptions instance and verify that the charset was stored correctly
        ReadOptions options = builder.build();

        // Prefer a public getter if it exists; otherwise fall back to reflection
        Charset actual;
        try {
            actual = options.getCharset();               // public accessor (if present)
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No public getter – use reflection to read the private field
            java.lang.reflect.Field charsetField = ReadOptions.class.getDeclaredField("charset");
            charsetField.setAccessible(true);
            actual = (Charset) charsetField.get(options);
        }

        assertEquals("The charset field should be set to the value supplied", expected, actual);
    }
}
