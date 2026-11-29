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
        // Arrange: create a charset to use
        Charset expectedCharset = StandardCharsets.UTF_16;

        // Act: set the charset on the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setCharset(expectedCharset);
        ReadOptions options = builder.build();

        // Assert: the built options are not null
        assertNotNull("ReadOptions should not be null", options);

        // Assert: the charset stored inside ReadOptions matches the one we set.
        // ReadOptions does not expose a public getter for the charset, so we use reflection.
        Field charsetField = ReadOptions.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actualCharset = (Charset) charsetField.get(options);
        assertEquals("Charset should be the one set on the builder",
                     expectedCharset, actualCharset);
    }
}
