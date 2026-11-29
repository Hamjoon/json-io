package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 * The method is expected to write a single tab character to the underlying writer.
 */
public class JsonWriter_tabIn_4_SBTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: a StringWriter to capture the output
        StringWriter stringWriter = new StringWriter();

        // JsonWriter does not expose a public constructor that takes only a Writer,
        // so we obtain a suitable constructor via reflection.
        Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(Writer.class);
        ctor.setAccessible(true);
        JsonWriter jsonWriter = ctor.newInstance(stringWriter);

        // Act: invoke the method under test
        jsonWriter.tabIn();

        // Assert: exactly one tab character should have been written
        assertEquals("\t", stringWriter.toString());
    }
}
