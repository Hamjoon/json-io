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
public class JsonWriter_writeObject_15_STest {

    /** Simple POJO used for serialization tests. */
    public static class TestBean {
        public String name;
        public int value;

        public TestBean(String name, int value) {
            this.name = name;
            this.value = value;
        }
    }

    /** Utility to convert a {@link ByteArrayOutputStream} to a UTF‑8 {@link String}. */
    private static String toString(ByteArrayOutputStream baos) {
        return baos.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void testWriteObject() throws IOException {
        // ------------------------------------------------------------
        // 1) showType = true, bodyOnly = false  -> full object with @type
        // ------------------------------------------------------------
        TestBean bean = new TestBean("abc", 123);
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        writer1.writeObject(bean, true, false);
        writer1.flush();
        String jsonWithType = toString(baos1);

        // The output must be a JSON object that contains the type marker
        assertTrue("JSON should start with '{'", jsonWithType.trim().startsWith("{"));
        assertTrue("JSON should contain @type when showType=true", jsonWithType.contains("@type"));
        assertTrue("JSON should contain the bean's fields", jsonWithType.contains("\"name\":\"abc\""));
        assertTrue("JSON should contain the bean's fields", jsonWithType.contains("\"value\":123"));

        // ------------------------------------------------------------
        // 2) showType = false, bodyOnly = false -> full object without @type
        // ------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeObject(bean, false, false);
        writer2.flush();
        String jsonWithoutType = toString(baos2);

        assertTrue("JSON should start with '{'", jsonWithoutType.trim().startsWith("{"));
        assertFalse("JSON should NOT contain @type when showType=false", jsonWithoutType.contains("@type"));
        assertTrue("JSON should still contain the bean's fields", jsonWithoutType.contains("\"name\":\"abc\""));
        assertTrue("JSON should still contain the bean's fields", jsonWithoutType.contains("\"value\":123"));

        // ------------------------------------------------------------
        // 3) showType = false, bodyOnly = true -> only the body (no surrounding braces)
        // ------------------------------------------------------------
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        writer3.writeObject(bean, false, true);
        writer3.flush();
        String jsonBodyOnly = toString(baos3);

        // Body‑only output must NOT start with '{' and must NOT end with '}'
        assertFalse("Body‑only JSON should NOT start with '{'", jsonBodyOnly.trim().startsWith("{"));
        assertFalse("Body‑only JSON should NOT end with '}'", jsonBodyOnly.trim().endsWith("}"));
        // It should still contain the fields in a name/value pair format
        assertTrue("Body‑only JSON should contain the bean's fields", jsonBodyOnly.contains("\"name\":\"abc\""));
        assertTrue("Body‑only JSON should contain the bean's fields", jsonBodyOnly.contains("\"value\":123"));
        // No type information should be present
        assertFalse("Body‑only JSON should NOT contain @type", jsonBodyOnly.contains("@type"));
    }
}
