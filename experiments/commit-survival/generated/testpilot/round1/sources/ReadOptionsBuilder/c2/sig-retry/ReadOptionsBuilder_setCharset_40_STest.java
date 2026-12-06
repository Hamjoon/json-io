package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_40_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create a builder and a specific charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = Charset.forName("ISO-8859-1");

        // Act: set the charset and build the options
        ReadOptionsBuilder returned = builder.setCharset(expected);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for fluent chaining
        assertSame("setCharset should return the same builder instance", builder, returned);

        // Assert: the charset stored inside the built ReadOptions matches the one we set
        // ReadOptions exposes the charset via a public getter, so we use it instead of reflection.
        assertEquals("ReadOptions should contain the charset supplied to the builder",
                     expected, options.getCharset());
    }
}
