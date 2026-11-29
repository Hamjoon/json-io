package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: choose a non‑default charset
        Charset charset = StandardCharsets.ISO_8859_1;

        // Act: create a builder and set the charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.setCharset(charset);

        // Assert: the builder returns itself for chaining
        assertSame("setCharset should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the charset was stored
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("Charset should be set correctly in ReadOptions", charset, options.getCharset());
    }
}
