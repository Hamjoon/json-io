package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SDTest {

    /** Simple bean used for serialization tests. */
    public static class MyBean {
        public int x = 5;
        // default constructor required by JsonWriter
        public MyBean() {}
    }

    @Test
    public void testWriteObject() throws Exception {
        MyBean bean = new MyBean();

        // 1. showType = true, bodyOnly = false  → full JSON with @type
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        writer1.writeObject(bean, true, false);
        String jsonWithType = baos1.toString(StandardCharsets.UTF_8.name());

        assertThat("JSON should contain the @type field when showType is true",
                jsonWithType, Matchers.containsString("@type"));
        assertThat("JSON should contain the bean field",
                jsonWithType, Matchers.containsString("\"x\":5"));
        assertThat("JSON should start with an object brace", jsonWithType, Matchers.startsWith("{"));
        assertThat("JSON should end with an object brace", jsonWithType, Matchers.endsWith("}"));

        // 2. showType = false, bodyOnly = false → full JSON without @type
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeObject(bean, false, false);
        String jsonWithoutType = baos2.toString(StandardCharsets.UTF_8.name());

        assertThat("JSON must not contain the @type field when showType is false",
                jsonWithoutType, Matchers.not(Matchers.containsString("@type")));
        assertThat("JSON should still contain the bean field",
                jsonWithoutType, Matchers.containsString("\"x\":5"));
        assertThat("JSON should still be a complete object", jsonWithoutType, Matchers.startsWith("{"));
        assertThat("JSON should still be a complete object", jsonWithoutType, Matchers.endsWith("}"));

        // 3. showType = true, bodyOnly = true → only the body (no surrounding braces)
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        writer3.writeObject(bean, true, true);
        String jsonBodyOnly = baos3.toString(StandardCharsets.UTF_8.name());

        assertThat("Body‑only output must still contain the @type field",
                jsonBodyOnly, Matchers.containsString("@type"));
        assertThat("Body‑only output must contain the bean field",
                jsonBodyOnly, Matchers.containsString("\"x\":5"));
        assertThat("Body‑only output must not start with an opening brace",
                jsonBodyOnly, Matchers.not(Matchers.startsWith("{")));
        assertThat("Body‑only output must not end with a closing brace",
                jsonBodyOnly, Matchers.not(Matchers.endsWith("}")));
    }
}
