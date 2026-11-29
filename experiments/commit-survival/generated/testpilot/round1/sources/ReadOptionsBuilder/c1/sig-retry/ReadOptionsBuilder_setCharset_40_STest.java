package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_40_STest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange: create a builder and a non‑default charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.UTF_16;

        // Act: set the charset and build the options
        builder.setCharset(expected);
        ReadOptions options = builder.build();

        // Assert: the built options contain the charset we set
        assertNotNull("ReadOptions should not be null", options);

        // ReadOptions does not expose a public getCharset() method, so we obtain it via reflection.
        Field charsetField = options.getClass().getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(options);

        assertEquals("Charset should be the one that was set on the builder",
                     expected, actual);
    }
}
