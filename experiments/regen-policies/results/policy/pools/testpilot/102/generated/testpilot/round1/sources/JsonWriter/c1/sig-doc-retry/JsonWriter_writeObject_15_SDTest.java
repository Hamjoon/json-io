package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SDTest {

    /** Simple bean used for serialization tests. */
    public static class TestBean {
        public int x = 5;
        // default constructor required by JsonWriter
        public TestBean() {}
    }

    @Test
    public void testWriteObject() throws IOException {
        // ------------------------------------------------------------
        // 1. write with type information and full object (bodyOnly = false)
        // ------------------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        TestBean bean = new TestBean();

        writer1.writeObject(bean, true, false);
        writer1.flush(); // ensure all data is written

        String jsonWithType = baos1.toString(StandardCharsets.UTF_8.name()).trim();

        // The output must be a JSON object (starts with '{' and ends with '}')
        assertTrue("JSON should start with '{'", jsonWithType.startsWith("{"));
        assertTrue("JSON should end with '}'", jsonWithType.endsWith("}"));

        // It must contain the @type field with the fully‑qualified class name
        String expectedType = "\"@type\":\"" + TestBean.class.getName() + "\"";
        assertTrue("JSON should contain type information", jsonWithType.contains(expectedType));

        // It must contain the field x with value 5
        assertTrue("JSON should contain field x", jsonWithType.contains("\"x\":5"));

        // ------------------------------------------------------------
        // 2. write without type information (showType = false)
        // ------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeObject(bean, false, false);
        writer2.flush();

        String jsonWithoutType = baos2.toString(StandardCharsets.UTF_8.name()).trim();

        // No @type field should be present
        assertFalse("JSON should not contain @type when showType is false",
                jsonWithoutType.contains("@type"));

        // The rest of the JSON should still be correct
        assertTrue("JSON should still contain field x", jsonWithoutType.contains("\"x\":5"));
        assertTrue("JSON should still be an object", jsonWithoutType.startsWith("{") && jsonWithoutType.endsWith("}"));

        // ------------------------------------------------------------
        // 3. write body only (bodyOnly = true) – no surrounding braces
        // ------------------------------------------------------------
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        writer3.writeObject(bean, false, true);
        writer3.flush();

        String jsonBodyOnly = baos3.toString(StandardCharsets.UTF_8.name()).trim();

        // Body‑only output must NOT start with '{' nor end with '}'
        assertFalse("Body‑only JSON should not start with '{'", jsonBodyOnly.startsWith("{"));
        assertFalse("Body‑only JSON should not end with '}'", jsonBodyOnly.endsWith("}"));

        // It must still contain the field representation
        assertEquals("Body‑only JSON should be exactly the field representation",
                "\"x\":5", jsonBodyOnly);
    }
}
