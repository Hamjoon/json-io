package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SBTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange: create a builder and a distinct charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.ISO_8859_1;

        // Act: set the charset on the builder
        builder.setCharset(expected);

        // Use reflection to reach the internal charset field:
        // 1. ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. The options object has a private field named "converterOptions"
        Field converterField = options.getClass().getDeclaredField("converterOptions");
        converterField.setAccessible(true);
        Object converter = converterField.get(options);

        // 3. The converterOptions object has a private field named "charset"
        Field charsetField = converter.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Object actual = charsetField.get(converter);

        // Assert: the charset stored inside the builder matches the one we set
        assertSame("Charset should be stored unchanged in the builder", expected, actual);
    }
}
