package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SBDTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange – create a builder and a distinct charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.ISO_8859_1;

        // Act – set the charset and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.setCharset(expected);

        // Assert – the builder should be returned (fluent API)
        assertSame("setCharset should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions instance that holds the configuration
        Object readOptions = builder.build();   // the concrete type is ReadOptions (package‑private)

        // Use reflection to reach the internal ConverterOptions and its charset field
        Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(readOptions);

        Field charsetField = converterOptions.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(converterOptions);

        // Verify that the charset stored inside the built options matches the one we set
        assertEquals("The charset stored in the built ReadOptions must match the one supplied",
                     expected, actual);
    }
}
