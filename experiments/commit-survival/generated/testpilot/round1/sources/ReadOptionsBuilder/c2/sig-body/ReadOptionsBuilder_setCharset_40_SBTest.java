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
        Charset expected = StandardCharsets.UTF_8;

        // Act: invoke the method under test
        builder.setCharset(expected);

        // Assert: use reflection to verify the internal state was updated
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("options field should not be null after builder creation", options);

        // 2. Get the 'converterOptions' field from the options object
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);
        assertNotNull("converterOptions field should not be null after charset set", converterOptions);

        // 3. Get the 'charset' field from the converterOptions object
        Field charsetField = converterOptions.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Object actual = charsetField.get(converterOptions);

        // Verify that the charset stored matches the one we set
        assertTrue("Stored charset should be a java.nio.charset.Charset", actual instanceof Charset);
        assertEquals("Charset set via builder should be stored correctly", expected, actual);
    }
}
