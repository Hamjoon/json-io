package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_40_SBDTest {

    @Test
    public void testSetCharset() {
        // Arrange – create a builder and a test charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset testCharset = StandardCharsets.UTF_16LE;

        // Act – set the charset and capture the returned builder for chaining verification
        ReadOptionsBuilder returnedBuilder = builder.setCharset(testCharset);

        // Assert – the method must return the same builder instance (fluent API)
        assertSame("setCharset should return the same builder for chaining", builder, returnedBuilder);

        // Build the ReadOptions instance that holds the internal state
        Object readOptions = builder.build();

        try {
            // Access the private 'converterOptions' field inside ReadOptions
            Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
            converterOptionsField.setAccessible(true);
            Object converterOptions = converterOptionsField.get(readOptions);

            // Access the private 'charset' field inside the converter options
            Field charsetField = converterOptions.getClass().getDeclaredField("charset");
            charsetField.setAccessible(true);
            Charset actualCharset = (Charset) charsetField.get(converterOptions);

            // Verify that the charset stored in the options matches the one we set
            assertEquals("The charset stored in ReadOptions must match the one supplied to setCharset",
                    testCharset, actualCharset);
        } catch (Exception e) {
            fail("Reflection failed while inspecting ReadOptions: " + e);
        }
    }
}
