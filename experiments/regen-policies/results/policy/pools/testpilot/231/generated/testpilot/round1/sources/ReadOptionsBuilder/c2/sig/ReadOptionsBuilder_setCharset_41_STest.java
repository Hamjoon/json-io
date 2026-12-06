package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_STest {

    @Test
    public void testSetCharset() {
        // Arrange – create a builder and a non‑default charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset utf16 = StandardCharsets.UTF_16;

        // Act – set the charset and build the options
        builder.setCharset(utf16);
        ReadOptions options = builder.build();

        // Assert – the charset stored in the resulting ReadOptions matches what we set
        assertEquals("Charset should be UTF‑16 as set via the builder", utf16, options.getCharset());

        // Act – set a null charset and rebuild
        builder.setCharset(null);
        ReadOptions nullOptions = builder.build();

        // Assert – a null charset is reflected in the built options
        assertNull("Charset should be null after setting null via the builder", nullOptions.getCharset());
    }
}
