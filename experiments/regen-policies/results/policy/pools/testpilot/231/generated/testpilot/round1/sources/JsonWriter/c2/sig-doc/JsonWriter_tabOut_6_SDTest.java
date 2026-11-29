package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: create a JsonWriter that writes to a StringWriter
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out);

        // Force pretty‑print mode and a known depth using reflection (Accessor)
        Accessor.set(writer, "prettyPrint", true);
        Accessor.set(writer, "depth", 3);   // we expect three tabs

        // Act: invoke the method under test
        writer.tabOut();

        // Assert: the output should be a newline followed by three tab characters
        String expected = "\n\t\t\t";
        assertEquals("tabOut should emit a newline and the correct number of tabs",
                     expected, out.toString());
    }
}
