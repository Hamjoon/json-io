package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)}.
 */
public class JsonWriter_writeUsingCustomWriter_7_STest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange – a JsonWriter instance and a StringWriter to capture output
        JsonWriter jsonWriter = new JsonWriter();
        StringWriter outputForCustom = new StringWriter();

        // Create a mock that implements JsonValue
        JsonValue customObject = Mockito.mock(JsonValue.class);
        // When writeJson is called, write a simple token to the supplied Writer
        Mockito.doAnswer(invocation -> {
            Writer w = (Writer) invocation.getArgument(0); // first argument is the JsonWriter (not used here)
            // The JsonWriter itself will be used to write; we just write a marker directly
            w.write("{\"custom\":true}");
            return null;
        }).when(customObject).writeJson(Mockito.any(JsonWriter.class), Mockito.eq(true));

        // Act – invoke the method under test with the custom object
        boolean customResult = jsonWriter.writeUsingCustomWriter(customObject, true, outputForCustom);

        // Assert – the method should report that it handled the object
        assertTrue("Expected writeUsingCustomWriter to return true for JsonValue objects", customResult);
        // Verify that the custom object's writeJson method was called with the correct parameters
        Mockito.verify(customObject).writeJson(jsonWriter, true);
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
