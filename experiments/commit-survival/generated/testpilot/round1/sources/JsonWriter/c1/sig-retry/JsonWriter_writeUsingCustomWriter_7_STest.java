package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)}.
 */
public class JsonWriter_writeUsingCustomWriter_7_STest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange – a JsonWriter instance (required constructor) and a StringWriter to capture output
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        StringWriter outputForCustom = new StringWriter();

        // Create a mock that implements JsonValue
        JsonValue customObject = Mockito.mock(JsonValue.class);
        // When writeJson is called, write a simple token to the supplied StringWriter
        Mockito.doAnswer(invocation -> {
            // The JsonWriter instance and WriteOptions are passed, but we ignore them.
            outputForCustom.write("{\"custom\":true}");
            return null;
        }).when(customObject).writeJson(Mockito.any(JsonWriter.class), Mockito.any(WriteOptions.class));

        // Act – invoke the method under test with the custom object
        boolean customResult = jsonWriter.writeUsingCustomWriter(customObject, true, outputForCustom);

        // Assert – the method should report that it handled the object
        assertTrue("Expected writeUsingCustomWriter to return true for JsonValue objects", customResult);
        // Verify that the custom object's writeJson method was called with the correct parameters
        Mockito.verify(customObject).writeJson(Mockito.eq(jsonWriter), Mockito.any(WriteOptions.class));
        // The output should contain whatever the mock wrote
        assertEquals("{\"custom\":true}", outputForCustom.toString());

        // -----------------------------------------------------------------
        // Now test the negative path – an object that does NOT implement JsonValue
        StringWriter outputForPlain = new StringWriter();
        Object plainObject = new Object();

        boolean plainResult = jsonWriter.writeUsingCustomWriter(plainObject, false, outputForPlain);

        // The method should return false and leave the writer untouched
        assertFalse("Expected writeUsingCustomWriter to return false for non‑JsonValue objects", plainResult);
        assertEquals("Writer should remain empty when object is not a JsonValue", "", outputForPlain.toString());
    }
}
