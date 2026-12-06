package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange – create a JsonWriter (the current API requires an OutputStream) and register a custom writer
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // Simple test class – no fields are required
        class TestObj { }

        // Register a custom writer that simply writes the literal JSON string "\"custom\""
        jsonWriter.addCustomWriter(TestObj.class,
                (obj, jw, out) -> out.write("\"custom\""));

        // Act – write an instance that has a custom writer attached
        StringWriter outWithCustom = new StringWriter();
        TestObj withCustom = new TestObj();
        boolean writtenWithCustom = jsonWriter.writeUsingCustomWriter(withCustom, false, outWithCustom);

        // Assert – the custom writer should have been used
        assertTrue("Expected custom writer to be used and return true", writtenWithCustom);
        assertEquals("Custom writer should write the expected JSON", "\"custom\"", outWithCustom.toString());

        // Act – write an object for which no custom writer exists
        StringWriter outWithoutCustom = new StringWriter();
        Object withoutCustom = new Object();
        boolean writtenWithoutCustom = jsonWriter.writeUsingCustomWriter(withoutCustom, false, outWithoutCustom);

        // Assert – no custom writer should be found and nothing should be written
        assertFalse("Expected no custom writer to be found and return false", writtenWithoutCustom);
        assertEquals("No output should be written when no custom writer exists", "", outWithoutCustom.toString());
    }
}
