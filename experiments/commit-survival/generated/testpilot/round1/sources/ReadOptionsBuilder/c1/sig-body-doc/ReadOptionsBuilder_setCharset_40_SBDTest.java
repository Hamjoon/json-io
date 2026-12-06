package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_40_SBDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create a builder and a distinct charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.UTF_16;

        // Act: set the charset on the builder
        builder.setCharset(expected);

        // Build the ReadOptions instance to inspect the internal state
        ReadOptions options = builder.build();

        // Assert: the charset stored in the converter options matches the one we set
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("ConverterOptions should not be null", options.getConverterOptions());
        assertEquals("Charset should be set correctly on the builder",
                     expected,
                     options.getConverterOptions().getCharset());
    }
}
