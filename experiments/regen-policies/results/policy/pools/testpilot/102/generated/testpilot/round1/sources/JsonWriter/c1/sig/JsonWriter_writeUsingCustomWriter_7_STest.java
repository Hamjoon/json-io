package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_STest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // ---------- scenario 1: object implements JsonValue (custom writer) ----------
        StringWriter out1 = new StringWriter();
        JsonWriter jsonWriter1 = new JsonWriter(out1);

        // create a mock JsonValue that will be passed to the method
        JsonValue mockJsonValue = Mockito.mock(JsonValue.class);

        // invoke the method under test
        boolean resultCustom = jsonWriter1.writeUsingCustomWriter(mockJsonValue, false, out1);

        // the method should report that it handled the object
        assertTrue("writeUsingCustomWriter should return true for JsonValue objects", resultCustom);
        // and it must have called writeJson on the mock with the same JsonWriter instance
        Mockito.verify(mockJsonValue, Mockito.times(1)).writeJson(Mockito.eq(jsonWriter1));

        // ---------- scenario 2: object does NOT implement JsonValue ----------
        StringWriter out2 = new StringWriter();
        JsonWriter jsonWriter2 = new JsonWriter(out2);
        Object plainObject = new Object();

        boolean resultPlain = jsonWriter2.writeUsingCustomWriter(plainObject, false, out2);

        // the method should report that it did NOT handle the object
        assertFalse("writeUsingCustomWriter should return false for non‑JsonValue objects", resultPlain);
        // and nothing should have been written to the supplied Writer
        assertEquals("Writer should remain empty when object is not a JsonValue", "", out2.toString());
    }
}
