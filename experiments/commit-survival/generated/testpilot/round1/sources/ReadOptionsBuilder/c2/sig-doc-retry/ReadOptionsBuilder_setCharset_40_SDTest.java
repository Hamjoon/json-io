package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_40_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create a builder and a charset to set
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.ISO_8859_1;

        // Act: set the charset and obtain the built options
        ReadOptionsBuilder returnedBuilder = builder.setCharset(expected);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for chaining
        assertSame("setCharset should return the same builder instance for chaining", builder, returnedBuilder);

        // Assert: the charset stored in the builder matches the one we set
        // (ReadOptions does not expose a getCharset() method, but the builder does)
        assertEquals("The charset in the builder should be the one supplied to setCharset",
                     expected, builder.getCharset());

        // Additional sanity check with a different charset
        Charset utf8 = StandardCharsets.UTF_8;
        builder.setCharset(utf8);
        ReadOptions optionsUtf8 = builder.build();

        // Verify the builder now holds the new charset
        assertEquals("Changing charset should update the stored value in the builder",
                     utf8, builder.getCharset());

        // The built ReadOptions instance should reflect the latest charset as well
        // (ReadOptions exposes the charset via the charset() method)
        assertEquals("The charset in the built ReadOptions should match the latest builder setting",
                     utf8, optionsUtf8.charset());
    }
}
