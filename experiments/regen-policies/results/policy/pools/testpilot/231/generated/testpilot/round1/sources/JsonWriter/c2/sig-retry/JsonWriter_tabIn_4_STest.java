package com.cedarsoftware.io;

import com.cedarsoftware.util.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonWriter#tabIn()}.
 */
public class JsonWriter_tabIn_4_STest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output and a JsonWriter configured for pretty‑print.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out, true); // prettyPrint = true

        // Act: invoke the method under test.
        writer.tabIn();

        // Assert: the internal depth counter has been incremented.
        int depth = (int) Accessor.getFieldValue(writer, "depth");
        assertEquals("Depth should be incremented to 1 after tabIn()", 1, depth);

        // Assert: the writer has emitted a newline followed by a single tab character.
        String result = out.toString(StandardCharsets.UTF_8.name());
        assertThat("Output should contain a newline and a tab", result, is("\n\t"));
    }
}
