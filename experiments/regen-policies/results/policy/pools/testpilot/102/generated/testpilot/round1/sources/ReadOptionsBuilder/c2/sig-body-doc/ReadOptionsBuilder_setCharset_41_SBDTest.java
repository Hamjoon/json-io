package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SBDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create a builder and a distinct charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.ISO_8859_1;

        // Act: set the charset and build the options object
        ReadOptions options = builder.setCharset(expected).build();

        // Assert: the charset stored in the resulting ReadOptions matches the one we set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Charset should be the one supplied to the builder",
                     expected, options.getCharset());
    }
}
