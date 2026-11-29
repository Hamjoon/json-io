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
        // Arrange: create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific charset and capture the returned builder for fluent API verification
        Charset testCharset = StandardCharsets.ISO_8859_1;
        ReadOptionsBuilder returnedBuilder = builder.setCharset(testCharset);

        // Assert: the builder should return itself for chaining
        assertSame("setCharset should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions and verify that the charset was correctly stored
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("Charset set via builder should be reflected in ReadOptions", testCharset, options.getCharset());
    }
}
