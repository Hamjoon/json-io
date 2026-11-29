package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create a builder and a known charset
        Charset expected = StandardCharsets.UTF_8;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the charset on the builder and build the options
        builder.setCharset(expected);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must expose the same charset
        assertNotNull("ReadOptions should not be null", options);
        Charset actual = extractCharset(options);
        assertEquals("Charset set on builder should be reflected in ReadOptions",
                     expected, actual);
    }

    /**
     * Uses reflection to obtain the charset stored inside a ReadOptions instance.
     * This avoids a direct dependency on a getter method that may not exist
     * in the current version of the library.
     */
    private static Charset extractCharset(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("charset");
            field.setAccessible(true);
            return (Charset) field.get(options);
        } catch (NoSuchFieldException e) {
            // If the field name changes in a future version, fail the test with a clear message.
            throw new AssertionError("ReadOptions does not contain a 'charset' field", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access the 'charset' field of ReadOptions", e);
        }
    }
}
