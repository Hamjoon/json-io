package com.cedarsoftware.io;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SBTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange – create a builder and a charset to set
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.UTF_16;

        // Act – set the charset
        builder.setCharset(expected);

        // Assert – use reflection to verify the internal state was updated
        // 1. Get the private 'options' field from the builder
        java.lang.reflect.Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From the options object, get the private 'converterOptions' field
        java.lang.reflect.Field converterField = options.getClass().getDeclaredField("converterOptions");
        converterField.setAccessible(true);
        Object converterOptions = converterField.get(options);

        // 3. From the converterOptions object, get the private 'charset' field
        java.lang.reflect.Field charsetField = converterOptions.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(converterOptions);

        // Verify that the charset stored inside the builder matches the one we set
        assertEquals("ReadOptionsBuilder#setCharset should store the supplied charset", expected, actual);
    }
}
