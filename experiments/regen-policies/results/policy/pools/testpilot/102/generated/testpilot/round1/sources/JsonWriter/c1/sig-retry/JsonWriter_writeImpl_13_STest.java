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
        ByteArrayOutputStream baosWithType = new ByteArrayOutputStream();
        JsonWriter writerWithType = new JsonWriter(baosWithType);
        TestBean beanWithType = new TestBean(5);
        writerWithType.writeImpl(beanWithType, true);
        String jsonWithType = baosWithType.toString(StandardCharsets.UTF_8.name());

        // The output must contain the type marker and the field value.
        assertThat("JSON should contain the @type marker when showType is true",
                jsonWithType, Matchers.containsString("@type"));
        assertThat("JSON should contain the field value",
                jsonWithType, Matchers.containsString("\"x\":5"));

        // ---- test without type information (showType = false) ----
        ByteArrayOutputStream baosWithoutType = new ByteArrayOutputStream();
        JsonWriter writerWithoutType = new JsonWriter(baosWithoutType);
        TestBean beanWithoutType = new TestBean(7);
        writerWithoutType.writeImpl(beanWithoutType, false);
        String jsonWithoutType = baosWithoutType.toString(StandardCharsets.UTF_8.name());

        // The output must NOT contain the type marker but must still contain the field.
        assertThat("JSON should NOT contain the @type marker when showType is false",
                jsonWithoutType, Matchers.not(Matchers.containsString("@type")));
        assertThat("JSON should contain the field value",
                jsonWithoutType, Matchers.containsString("\"x\":7"));
    }
}
