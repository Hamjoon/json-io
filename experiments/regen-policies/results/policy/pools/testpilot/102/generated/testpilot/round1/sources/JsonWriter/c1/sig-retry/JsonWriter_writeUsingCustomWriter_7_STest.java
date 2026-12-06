package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_STest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // ---------- scenario 1: object implements JsonValue (custom writer) ----------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter jsonWriter1 = new JsonWriter(baos1);
        Writer out1 = new OutputStreamWriter(baos1, StandardCharsets.UTF_8);

        // create a mock JsonValue that will be passed to the method
        JsonValue mockJsonValue = Mockito.mock(JsonValue.class);

        // invoke the method under test
        boolean resultCustom = jsonWriter1.writeUsingCustomWriter(mockJsonValue, false, out1);

        // the method should report that it handled the object
        assertTrue("writeUsingCustomWriter should return true for JsonValue objects", resultCustom);
        // and it must have called writeJson on the mock with the same JsonWriter instance
        Mockito.verify(mockJsonValue, Mockito.times(1))
               .writeJson(Mockito.eq(jsonWriter1));

        // ---------- scenario 2: object does NOT implement JsonValue ----------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter jsonWriter2 = new JsonWriter(baos2);
        Writer out2 = new OutputStreamWriter(baos2, StandardCharsets.UTF_8);
        Object plainObject = new Object();

        boolean resultPlain = jsonWriter2.writeUsingCustomWriter(plainObject, false, out2);

        // the method should report that it did NOT handle the object
        assertFalse("writeUsingCustomWriter should return false for non‑JsonValue objects", resultPlain);
        // and nothing should have been written to the supplied Writer
        out2.flush(); // ensure any buffered data is written
        assertEquals("Writer should remain empty when object is not a JsonValue", "", baos2.toString(StandardCharsets.UTF_8.name()));
    }
}
