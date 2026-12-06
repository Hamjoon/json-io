package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBTest {

    /** Simple POJO used for serialization tests. */
    public static class TestBean {
        public int x;
        public String y;

        public TestBean(int x, String y) {
            this.x = x;
            this.y = y;
        }
    }

    @Test
    public void testWriteObject() throws Exception {
        // -------------------------------------------------
        // 1. Test with showType = true and bodyOnly = false
        // -------------------------------------------------
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(sw1, new JsonWriterOptions());

        TestBean bean = new TestBean(5, "hello");
        writer1.writeObject(bean, true, false);
        String json1 = sw1.toString();

        // The output must start with '{' and contain the type marker and the fields.
        assertThat(json1, Matchers.startsWith("{"));
        assertThat(json1, Matchers.containsString("@type"));
        assertThat(json1, Matchers.containsString("\"x\":5"));
        assertThat(json1, Matchers.containsString("\"y\":\"hello\""));
        assertThat(json1, Matchers.endsWith("}"));

        // -------------------------------------------------
        // 2. Test with showType = false and bodyOnly = true
        // -------------------------------------------------
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2, new JsonWriterOptions());

        writer2.writeObject(bean, false, true);
        String json2 = sw2.toString();

        // No surrounding braces and no type information.
        assertThat(json2, Matchers.not(Matchers.containsString("{")));
        assertThat(json2, Matchers.not(Matchers.containsString("}")));
        assertThat(json2, Matchers.not(Matchers.containsString("@type")));
        // Fields must still be present.
        assertThat(json2, Matchers.containsString("\"x\":5"));
        assertThat(json2, Matchers.containsString("\"y\":\"hello\""));
    }
}
