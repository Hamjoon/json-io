package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: choose a non‑default charset
        Charset expected = Charset.forName("UTF-16");

        // Act: set the charset on a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.setCharset(expected);

        // Assert: the builder returns itself for fluent chaining
        assertSame("setCharset should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the charset was stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        // The accessor for the charset in ReadOptions is `charset()`
        assertEquals("Charset should be the one that was set via the builder",
                     expected, options.charset());
    }
}
