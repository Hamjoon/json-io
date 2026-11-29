package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBDTest {

    // Simple POJO used for serialization
    public static class TestBean {
        public int id;
        public String name;

        public TestBean(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testWriteObject() throws IOException {
        // ------------------------------------------------------------
        // 1. Full object output (show type, not body‑only)
        // ------------------------------------------------------------
        TestBean bean = new TestBean(42, "Alice");
        StringWriter swFull = new StringWriter();
        JsonWriter writerFull = new JsonWriter(swFull);
        writerFull.writeObject(bean, true, false);
        String jsonFull = swFull.toString();

        // Verify that the JSON starts and ends with braces
        assertTrue("Full JSON should start with '{'", jsonFull.trim().startsWith("{"));
        assertTrue("Full JSON should end with '}'", jsonFull.trim().endsWith("}"));

        // Verify that the @type field is present and correct
        String expectedType = "\"@type\":\"" + TestBean.class.getName() + "\"";
        assertThat(jsonFull, Matchers.containsString(expectedType));

        // Verify that the bean fields are present
        assertThat(jsonFull, Matchers.containsString("\"id\":42"));
        assertThat(jsonFull, Matchers.containsString("\"name\":\"Alice\""));

        // ------------------------------------------------------------
        // 2. Body‑only output (no type, no surrounding braces)
        // ------------------------------------------------------------
        StringWriter swBody = new StringWriter();
        JsonWriter writerBody = new JsonWriter(swBody);
        writerBody.writeObject(bean, false, true);
        String jsonBody = swBody.toString();

        // Body‑only should not contain any braces
        assertFalse("Body‑only JSON should not contain '{'", jsonBody.contains("{"));
        assertFalse("Body‑only JSON should not contain '}'", jsonBody.contains("}"));

        // Body‑only should not contain the @type field
        assertFalse("Body‑only JSON should not contain @type", jsonBody.contains("@type"));

        // Fields must still be present
        assertThat(jsonBody, Matchers.containsString("\"id\":42"));
        assertThat(jsonBody, Matchers.containsString("\"name\":\"Alice\""));
    }
}
