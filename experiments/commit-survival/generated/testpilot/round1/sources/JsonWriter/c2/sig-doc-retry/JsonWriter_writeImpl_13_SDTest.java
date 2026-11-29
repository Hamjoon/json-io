package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class TestBean {
        public String name;
        public int    age;

        public TestBean(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWriteImpl() throws IOException {
        // 1. Serialize a bean with type information
        TestBean bean = new TestBean("Alice", 30);
        ByteArrayOutputStream outWithType = new ByteArrayOutputStream();
        JsonWriter writerWithType = new JsonWriter(outWithType);
        writerWithType.writeImpl(bean, true);
        String jsonWithType = outWithType.toString(StandardCharsets.UTF_8.name());

        // The output must contain the @type property and the bean fields
        assertTrue("JSON should contain @type when showType=true", jsonWithType.contains("\"@type\""));
        assertTrue("JSON should contain the bean's name field", jsonWithType.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain the bean's age field", jsonWithType.contains("\"age\":30"));

        // 2. Serialize the same bean without type information
        ByteArrayOutputStream outWithoutType = new ByteArrayOutputStream();
        JsonWriter writerWithoutType = new JsonWriter(outWithoutType);
        writerWithoutType.writeImpl(bean, false);
        String jsonWithoutType = outWithoutType.toString(StandardCharsets.UTF_8.name());

        // The output must NOT contain the @type property but still contain the fields
        assertFalse("JSON should NOT contain @type when showType=false", jsonWithoutType.contains("\"@type\""));
        assertTrue("JSON should contain the bean's name field", jsonWithoutType.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain the bean's age field", jsonWithoutType.contains("\"age\":30"));

        // 3. Serialize a null value (type flag irrelevant)
        ByteArrayOutputStream outNull = new ByteArrayOutputStream();
        JsonWriter writerNull = new JsonWriter(outNull);
        writerNull.writeImpl(null, true);
        assertEquals("null", outNull.toString(StandardCharsets.UTF_8.name()).trim());
    }
}
