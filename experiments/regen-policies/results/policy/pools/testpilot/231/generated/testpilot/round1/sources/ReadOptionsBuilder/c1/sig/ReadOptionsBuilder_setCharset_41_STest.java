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
        // Arrange: create a charset to use
        Charset expectedCharset = StandardCharsets.UTF_16;

        // Act: set the charset on the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setCharset(expectedCharset);
        ReadOptions options = builder.build();

        // Assert: the built options contain the charset we set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Charset should be the one set on the builder",
                     expectedCharset, options.getCharset());
    }
}
