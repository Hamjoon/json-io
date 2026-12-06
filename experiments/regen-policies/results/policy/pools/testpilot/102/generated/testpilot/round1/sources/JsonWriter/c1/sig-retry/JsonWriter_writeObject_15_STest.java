package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.hamcrest.Matchers;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_STest {

    /** Simple POJO used for testing type metadata output. */
    public static class Simple {
        public int x = 5;
        public String y = "test";
    }

    @Test
    public void testWriteObject() throws IOException {
        // Arrange – create a Simple instance and a JsonWriter that writes to a ByteArrayOutputStream
        Simple simple = new Simple();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Act – write the object with type information and without body‑only mode
        writer.writeObject(simple, true, false);
        writer.flush();   // ensure all data is pushed to the ByteArrayOutputStream
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Assert – the output must be a JSON object that includes the @type field
        // and the fields of Simple. The order of fields is not guaranteed, so we check
        // for the presence of the expected fragments.
        assertTrue("Result should start with an opening brace", json.startsWith("{"));
        assertTrue("Result should end with a closing brace", json.endsWith("}"));
        assertThat("JSON should contain the type metadata", json,
                Matchers.containsString("\"@type\":\"" + Simple.class.getName() + "\""));
        assertThat("JSON should contain field x with value 5", json,
                Matchers.containsString("\"x\":5"));
        assertThat("JSON should contain field y with value \"test\"", json,
                Matchers.containsString("\"y\":\"test\""));
    }
}
