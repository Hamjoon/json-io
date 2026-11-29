package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange – create a JsonWriter and register a custom writer for a test class
        JsonWriter jsonWriter = new JsonWriter();

        class TestObj { /* no fields needed */ }

        JsonWriter.CustomWriter customWriter = (obj, jw, out) -> out.write("\"custom\"");
        jsonWriter.addCustomWriter(TestObj.class, customWriter);

        // Act – invoke writeUsingCustomWriter for an instance that has a custom writer
        StringWriter outWithCustom = new StringWriter();
        TestObj withCustom = new TestObj();
        boolean writtenWithCustom = jsonWriter.writeUsingCustomWriter(withCustom, false, outWithCustom);

        // Assert – the method should return true and the output should contain the custom JSON
        assertTrue("Expected custom writer to be used and return true", writtenWithCustom);
        assertEquals("Custom writer should write the expected JSON", "\"custom\"", outWithCustom.toString());

        // Act – invoke writeUsingCustomWriter for an object without a custom writer
        StringWriter outWithoutCustom = new StringWriter();
        Object withoutCustom = new Object();
        boolean writtenWithoutCustom = jsonWriter.writeUsingCustomWriter(withoutCustom, false, outWithoutCustom);

        // Assert – the method should return false and nothing should be written
        assertFalse("Expected no custom writer to be found and return false", writtenWithoutCustom);
        assertEquals("No output should be written when no custom writer exists", "", outWithoutCustom.toString());
    }
}
