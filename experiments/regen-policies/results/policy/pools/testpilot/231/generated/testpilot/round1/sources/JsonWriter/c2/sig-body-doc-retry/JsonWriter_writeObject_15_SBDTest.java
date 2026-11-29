package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeObject_15_SBDTest {

    // Simple POJO used for serialization
    public static class TestBean {
        public int x = 42;
    }

    @Test
    public void testWriteObject() throws Exception {
        // --------------------------------------------------------------------
        // 1) Verify normal object writing (showType = true, bodyOnly = false)
        // --------------------------------------------------------------------
        TestBean bean = new TestBean();

        ByteArrayOutputStream baosFull = new ByteArrayOutputStream();
        JsonWriter writerFull = new JsonWriter(baosFull);
        writerFull.writeObject(bean, true, false);
        writerFull.flush();

        String jsonFull = baosFull.toString(StandardCharsets.UTF_8.name());

        // The output must be a JSON object surrounded by braces
        assertTrue("Output should start with '{'", jsonFull.startsWith("{"));
        assertTrue("Output should end with '}'", jsonFull.endsWith("}"));

        // The @type field must be present and contain the fully‑qualified class name
        String expectedType = "\"@type\":\"" + TestBean.class.getName() + "\"";
        assertTrue("Missing @type field: " + jsonFull, jsonFull.contains(expectedType));

        // The field 'x' must be present with the correct value
        assertTrue("Missing field x with value 42", jsonFull.contains("\"x\":42"));

        // --------------------------------------------------------------------
        // 2) Verify body‑only writing (showType = true, bodyOnly = true)
        // --------------------------------------------------------------------
        ByteArrayOutputStream baosBody = new ByteArrayOutputStream();
        JsonWriter writerBody = new JsonWriter(baosBody);
        writerBody.writeObject(bean, true, true);
        writerBody.flush();

        String jsonBody = baosBody.toString(StandardCharsets.UTF_8.name());

        // No surrounding braces when bodyOnly is true
        assertFalse("Body‑only output should not start with '{'", jsonBody.startsWith("{"));
        assertFalse("Body‑only output should not end with '}'", jsonBody.endsWith("}"));

        // The @type field and the field x must still be present
        assertTrue("Missing @type field in body‑only output", jsonBody.contains(expectedType));
        assertTrue("Missing field x in body‑only output", jsonBody.contains("\"x\":42"));
    }
}
