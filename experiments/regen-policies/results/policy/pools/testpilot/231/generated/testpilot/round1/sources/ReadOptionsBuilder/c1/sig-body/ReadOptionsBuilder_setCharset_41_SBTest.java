package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SBTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.UTF_16;

        // Act
        ReadOptionsBuilder returned = builder.setCharset(expected);

        // Assert that the fluent API returns the same builder instance
        assertSame("setCharset should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside options there is a 'converterOptions' field
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, the charset is stored in the 'charset' field of converterOptions
        Field charsetField = converterOptions.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(converterOptions);

        assertEquals("Charset should be stored correctly in the builder's options", expected, actual);
    }
}
