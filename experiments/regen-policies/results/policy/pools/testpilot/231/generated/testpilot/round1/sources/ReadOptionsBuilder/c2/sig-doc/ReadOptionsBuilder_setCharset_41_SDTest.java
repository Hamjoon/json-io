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
        // Arrange: create a builder and a known charset
        Charset expected = StandardCharsets.UTF_8;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the charset on the builder and build the options
        builder.setCharset(expected);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must expose the same charset
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Charset set on builder should be reflected in ReadOptions",
                     expected, options.getCharset());
    }
}
