package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabOut()} method of {@link JsonWriter}.
 * The method should write a line separator followed by the
 * current indentation after decreasing the internal depth by one.
 */
public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws IOException {
        // Arrange – create a writer that writes into a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Force pretty‑print mode and a two‑space indent string
        Accessor.set(jsonWriter, "prettyPrint", true);
        Accessor.set(jsonWriter, "indent", "  ");

        // Simulate that we are currently at depth 2
        Accessor.set(jsonWriter, "depth", 2);

        // Act – call the method under test
        jsonWriter.tabOut();

        // Assert – after tabOut the depth is reduced to 1, so we expect
        // a line separator followed by a single indent unit (two spaces)
        String expected = System.lineSeparator() + "  ";
        assertEquals(expected, stringWriter.toString());
    }
}
