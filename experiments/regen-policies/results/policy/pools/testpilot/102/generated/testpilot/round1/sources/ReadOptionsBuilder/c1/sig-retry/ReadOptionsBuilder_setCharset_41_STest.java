package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_STest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange: choose a non‑default charset
        Charset expected = StandardCharsets.UTF_16;

        // Act: configure the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setCharset(expected);
        ReadOptions options = builder.build();

        // Assert: the charset stored inside the resulting ReadOptions matches what we set.
        // ReadOptions does not expose a public getter for the charset, so we obtain it via reflection.
        Field charsetField = ReadOptions.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(options);

        assertEquals("Charset should be the one supplied to the builder", expected, actual);
    }
}
