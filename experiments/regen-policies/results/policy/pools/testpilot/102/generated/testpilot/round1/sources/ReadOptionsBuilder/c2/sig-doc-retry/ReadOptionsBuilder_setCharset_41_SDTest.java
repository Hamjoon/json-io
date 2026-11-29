package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SDTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange: create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific charset and capture the returned builder for fluent API verification
        Charset testCharset = StandardCharsets.ISO_8859_1;
        ReadOptionsBuilder returnedBuilder = builder.setCharset(testCharset);

        // Assert: the builder should return itself for chaining
        assertSame("setCharset should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Build the ReadOptions
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Verify that the charset was correctly stored inside ReadOptions.
        // The ReadOptions class does not expose a public getter for the charset,
        // so we obtain it via reflection.
        Charset actual = (Charset) getPrivateField(options, "charset");
        assertEquals("Charset set via builder should be reflected in ReadOptions",
                testCharset, actual);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the name of the private field
     * @return the value of the field
     * @throws Exception if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
