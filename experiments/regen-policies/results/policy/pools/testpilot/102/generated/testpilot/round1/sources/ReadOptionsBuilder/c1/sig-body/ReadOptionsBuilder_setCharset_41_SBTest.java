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
        // Arrange: create a builder and a charset to set
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.ISO_8859_1;

        // Act: set the charset and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.setCharset(expected);

        // Assert: the builder returns itself (fluent)
        assertSame("setCharset should return the same builder instance", builder, returned);

        // Use reflection to reach the private fields that store the charset
        // ReadOptionsBuilder has a private field named 'options'
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object has a field named 'converterOptions'
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, the 'converterOptions' object has a field named 'charset'
        Field charsetField = converterOptions.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(converterOptions);

        // Verify that the charset was correctly stored
        assertEquals("Charset should be stored in the builder's options", expected, actual);
    }
}
