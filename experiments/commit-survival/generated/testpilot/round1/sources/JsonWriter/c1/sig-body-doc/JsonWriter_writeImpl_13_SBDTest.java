package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl_nullObjectWritesNullString() throws IOException {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out);

        // Act: invoke the method under test with a null object.
        // The showType flag is irrelevant for null handling, but we set it to true
        // to ensure the method does not attempt to write a type tag.
        writer.writeImpl(null, true);

        // Assert: the writer should have written the literal "null"
        assertEquals("null", out.toString());
    }
}
