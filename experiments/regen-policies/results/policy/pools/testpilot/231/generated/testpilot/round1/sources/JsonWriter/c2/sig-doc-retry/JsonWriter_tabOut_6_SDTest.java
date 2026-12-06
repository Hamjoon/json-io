package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Force pretty‑print mode and a known depth using reflection
        // (the Accessor class in this project does not expose a generic set method,
        //  so we fall back to standard Java reflection)
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.set(writer, true);

        Field depthField = JsonWriter.class.getDeclaredField("depth");
        depthField.setAccessible(true);
        depthField.setInt(writer, 3);   // we expect three tabs

        // Act: invoke the method under test
        writer.tabOut();

        // Assert: the output should be a newline followed by three tab characters
        String actual = out.toString(StandardCharsets.UTF_8.name());
        String expected = "\n\t\t\t";
        assertEquals("tabOut should emit a newline and the correct number of tabs",
                     expected, actual);
    }
}
