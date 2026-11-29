package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeObject_15_SDTest {

    /** Simple POJO used for the test */
    public static class TestBean {
        public int x = 5;
    }

    @Test
    public void testWriteObject() throws IOException {
        // ------------------------------------------------------------
        // 1) showType = true, bodyOnly = false  → full JSON with @type
        // ------------------------------------------------------------
        TestBean bean = new TestBean();

        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        writer1.writeObject(bean, true, false);
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());

        // The output must be a JSON object (starts with '{' and ends with '}')
        assertThat(json1, both(startsWith("{")).and(endsWith("}")));

        // It must contain the @type field with the fully‑qualified class name
        String expectedType = TestBean.class.getName();
        assertThat(json1, containsString("\"@type\":\"" + expectedType + "\""));

        // It must contain the bean's field
        assertThat(json1, containsString("\"x\":5"));

        // ------------------------------------------------------------
        // 2) showType = false, bodyOnly = false → JSON without @type
        // ------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeObject(bean, false, false);
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());

        assertThat(json2, both(startsWith("{")).and(endsWith("}")));
        assertThat(json2, not(containsString("@type")));
        assertThat(json2, containsString("\"x\":5"));

        // ------------------------------------------------------------
        // 3) bodyOnly = true → only the body (no surrounding braces, no @type)
        // ------------------------------------------------------------
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        writer3.writeObject(bean, true, true);   // showType flag is ignored when bodyOnly is true
        String json3 = baos3.toString(StandardCharsets.UTF_8.name());

        // The result should be just the field representation, e.g. "\"x\":5"
        assertThat(json3, not(startsWith("{")));
        assertThat(json3, not(endsWith("}")));
        assertThat(json3, containsString("\"x\":5"));
        // No @type should appear in body‑only mode
        assertThat(json3, not(containsString("@type")));
    }
}
