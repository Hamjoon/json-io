package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for JsonWriter#writeObject(Object, boolean, boolean).
 */
public class JsonWriter_writeObject_15_SDTest {

    /** Simple bean used for serialization tests. */
    public static class TestBean {
        public int x = 5;
    }

    @Test
    public void testWriteObject() throws IOException {
        TestBean bean = new TestBean();

        // 1. showType = true, bodyOnly = false  -> full object with @type
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter jw1 = new JsonWriter(baos1);
        jw1.writeObject(bean, true, false);
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());

        String expectedType = bean.getClass().getName();
        assertThat("JSON should contain @type when showType is true",
                json1, Matchers.containsString("\"@type\":\"" + expectedType + "\""));
        assertThat("JSON should contain the field x",
                json1, Matchers.containsString("\"x\":5"));
        assertThat("JSON should start with '{' and end with '}'",
                json1, Matchers.allOf(Matchers.startsWith("{"), Matchers.endsWith("}")));

        // 2. showType = false, bodyOnly = false -> object without @type
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter jw2 = new JsonWriter(baos2);
        jw2.writeObject(bean, false, false);
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());

        assertThat("JSON should NOT contain @type when showType is false",
                json2, Matchers.not(Matchers.containsString("@type")));
        assertThat("JSON should still contain the field x",
                json2, Matchers.containsString("\"x\":5"));
        assertThat("JSON should be a normal object representation",
                json2, Matchers.allOf(Matchers.startsWith("{"), Matchers.endsWith("}")));

        // 3. bodyOnly = true -> only the body (no surrounding braces)
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter jw3 = new JsonWriter(baos3);
        jw3.writeObject(bean, true, true); // showType flag is ignored when bodyOnly is true
        String json3 = baos3.toString(StandardCharsets.UTF_8.name());

        assertThat("When bodyOnly is true the output should NOT start with '{'",
                json3, Matchers.not(Matchers.startsWith("{")));
        assertThat("When bodyOnly is true the output should contain the field without braces",
                json3, Matchers.containsString("\"x\":5"));
        // Ensure there is no trailing '}' either
        assertThat("When bodyOnly is true the output should NOT end with '}'",
                json3, Matchers.not(Matchers.endsWith("}")));
    }
}
