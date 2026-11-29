package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_STest {

    /** Simple POJO used for serialization tests. */
    public static class TestBean {
        public int x;

        public TestBean(int x) {
            this.x = x;
        }
    }

    @Test
    public void testWriteImpl() throws IOException {
        // ---- test with type information included (showType = true) ----
        StringWriter swWithType = new StringWriter();
        JsonWriter writerWithType = new JsonWriter(swWithType);
        TestBean beanWithType = new TestBean(5);
        writerWithType.writeImpl(beanWithType, true);
        String jsonWithType = swWithType.toString();

        // The output must contain the type marker and the field value.
        assertThat("JSON should contain the @type marker when showType is true",
                jsonWithType, Matchers.containsString("@type"));
        assertThat("JSON should contain the field value",
                jsonWithType, Matchers.containsString("\"x\":5"));

        // ---- test without type information (showType = false) ----
        StringWriter swWithoutType = new StringWriter();
        JsonWriter writerWithoutType = new JsonWriter(swWithoutType);
        TestBean beanWithoutType = new TestBean(7);
        writerWithoutType.writeImpl(beanWithoutType, false);
        String jsonWithoutType = swWithoutType.toString();

        // The output must NOT contain the type marker but must still contain the field.
        assertThat("JSON should NOT contain the @type marker when showType is false",
                jsonWithoutType, Matchers.not(Matchers.containsString("@type")));
        assertThat("JSON should contain the field value",
                jsonWithoutType, Matchers.containsString("\"x\":7"));
    }
}
