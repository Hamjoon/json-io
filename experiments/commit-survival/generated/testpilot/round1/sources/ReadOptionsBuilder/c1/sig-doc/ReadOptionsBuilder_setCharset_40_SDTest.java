package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_40_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create a builder and a non‑default charset
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Charset expected = StandardCharsets.UTF_16;

        // Act: set the charset and capture the returned builder for chaining verification
        ReadOptionsBuilder returnedBuilder = builder.setCharset(expected);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for fluent API
        assertSame("setCharset should return the same builder instance for chaining", builder, returnedBuilder);
        // Assert: the built ReadOptions contains the charset we set
        assertNotNull("ReadOptions should not be null after build()", options);
        assertSame("Charset set on the builder should be present in the built ReadOptions",
                expected, options.getCharset());
    }
}
