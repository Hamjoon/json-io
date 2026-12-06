package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class TestBean {
        public int value;

        public TestBean(int value) {
            this.value = value;
        }
    }

    @Test
    public void testWriteImpl() throws IOException {
        // Arrange: a bean instance to serialize
        TestBean bean = new TestBean(42);
        StringWriter outWithType = new StringWriter();
        StringWriter outWithoutType = new StringWriter();

        // Act: write with type information
        JsonWriter writerWithType = new JsonWriter(outWithType);
        writerWithType.writeImpl(bean, true);
        writerWithType.flush();

        // Act: write without type information
        JsonWriter writerWithoutType = new JsonWriter(outWithoutType);
        writerWithoutType.writeImpl(bean, false);
        writerWithoutType.flush();

        // Assert: output with type contains the @type field and the bean property
        String jsonWithType = outWithType.toString();
        assertTrue("JSON should contain @type when showType is true",
                jsonWithType.contains("\"@type\":\"" + TestBean.class.getName() + "\""));
        assertTrue("JSON should contain the bean property value",
                jsonWithType.contains("\"value\":42"));

        // Assert: output without type does NOT contain the @type field but still contains the property
        String jsonWithoutType = outWithoutType.toString();
        assertFalse("JSON should NOT contain @type when showType is false",
                jsonWithoutType.contains("\"@type\""));
        assertTrue("JSON should still contain the bean property value",
                jsonWithoutType.contains("\"value\":42"));
    }
}
