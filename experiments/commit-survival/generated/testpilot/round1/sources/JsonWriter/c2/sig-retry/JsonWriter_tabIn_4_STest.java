package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_STest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – a ByteArrayOutputStream to capture output and a JsonWriter instance.
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(sink);

        // JsonWriter only emits indentation when pretty‑print mode is on.
        // The field is private, so we enable it via reflection.
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.setBoolean(writer, true);

        // Act – invoke the method under test.
        writer.tabIn();

        // Assert – tabIn should have written a line‑feed followed by a single tab character.
        String actual = sink.toString(StandardCharsets.UTF_8.name());
        String expected = "\n\t";
        assertEquals("tabIn should emit a newline and one tab when pretty‑print is enabled",
                     expected, actual);
    }
}
