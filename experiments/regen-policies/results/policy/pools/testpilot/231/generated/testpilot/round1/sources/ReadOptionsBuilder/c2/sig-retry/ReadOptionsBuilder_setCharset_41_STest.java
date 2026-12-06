package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_STest {

    /**
     * Helper that extracts the (possibly private) {@code charset} field from a {@link ReadOptions}
     * instance via reflection. This is necessary because the current version of {@code ReadOptions}
     * does not expose a public accessor for the charset that was set through the builder.
     */
    private static Charset extractCharset(ReadOptions options) {
        try {
            Field f = ReadOptions.class.getDeclaredField("charset");
            f.setAccessible(true);
            return (Charset) f.get(options);
        } catch (NoSuchFieldException e) {
            // If the field does not exist, the test should fail clearly.
            fail("ReadOptions does not contain a 'charset' field: " + e.getMessage());
            return null; // unreachable
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'charset' field: " + e.getMessage());
            return null; // unreachable
        }
    }

    @Test
    public void testSetCharset() {
        // Arrange – create a builder and a non‑default charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset utf16 = StandardCharsets.UTF_16;

        // Act – set the charset and build the options
        builder.setCharset(utf16);
        ReadOptions options = builder.build();

        // Assert – the charset stored in the resulting ReadOptions matches what we set
        assertEquals("Charset should be UTF‑16 as set via the builder",
                     utf16, extractCharset(options));

        // Act – set a null charset and rebuild
        builder.setCharset(null);
        ReadOptions nullOptions = builder.build();

        // Assert – a null charset is reflected in the built options
        assertNull("Charset should be null after setting null via the builder",
                   extractCharset(nullOptions));
    }
}
