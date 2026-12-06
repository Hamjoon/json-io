package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Test for {@link JsonWriter#newLine()}.
 */
public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture output
        StringWriter sw = new StringWriter();
        JsonWriter jw = new JsonWriter(sw);

        // Pre‑condition: writer is empty
        assertEquals("", sw.toString());

        // Act & Assert: first call adds a single newline
        jw.newLine();
        assertEquals("\n", sw.toString());

        // Act & Assert: second call adds another newline
        jw.newLine();
        assertEquals("\n\n", sw.toString());
    }
}
