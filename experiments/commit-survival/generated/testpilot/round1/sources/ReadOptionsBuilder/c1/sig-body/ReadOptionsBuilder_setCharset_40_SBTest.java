package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_40_SBTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange: create a builder and a charset to set
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.UTF_16;

        // Act: set the charset on the builder
        builder.setCharset(expected);

        // Use reflection to reach the internal charset field
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From the options object, get the 'converterOptions' field
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // 3. Finally, obtain the 'charset' field from the converter options
        Field charsetField = converterOptions.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(converterOptions);

        // Assert: the charset stored inside the builder matches the one we set
        assertEquals("Charset should be stored correctly in the builder's options", expected, actual);
    }
}
