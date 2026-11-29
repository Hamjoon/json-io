package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SBDTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange: create a builder and a distinct charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.ISO_8859_1;

        // Act: set the charset and build the options object
        ReadOptions options = builder.setCharset(expected).build();

        // Assert: the charset stored in the resulting ReadOptions matches the one we set
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to obtain the private charset field (since no public getter exists)
        Field charsetField = options.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(options);

        assertEquals("Charset should be the one supplied to the builder",
                     expected, actual);
    }
}
