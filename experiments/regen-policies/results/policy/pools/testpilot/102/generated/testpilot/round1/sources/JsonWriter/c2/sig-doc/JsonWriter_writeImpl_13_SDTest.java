package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for JsonWriter#writeImpl(Object, boolean).
 */
public class JsonWriter_writeImpl_13_SDTest {

    // Simple POJO used for testing
    public static class SimpleBean {
        public String name;
        public int age;

        public SimpleBean(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWriteImpl() throws IOException {
        // Prepare a bean instance
        SimpleBean bean = new SimpleBean("Alice", 30);

        // 1. Test without type information (showType = false)
        StringWriter swNoType = new StringWriter();
        JsonWriter writerNoType = new JsonWriter(swNoType);
        writerNoType.writeImpl(bean, false);
        String jsonNoType = swNoType.toString();

        // Expect a JSON object without the "@type" field
        assertThat(jsonNoType, Matchers.not(Matchers.containsString("@type")));
        assertThat(jsonNoType, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(jsonNoType, Matchers.containsString("\"age\":30"));

        // 2. Test with type information (showType = true)
        StringWriter swWithType = new StringWriter();
        JsonWriter writerWithType = new JsonWriter(swWithType);
        writerWithType.writeImpl(bean, true);
        String jsonWithType = swWithType.toString();

        // Expect the "@type" field to be present and correctly reference the class name
        assertThat(jsonWithType, Matchers.containsString("@type"));
        // The type string is the fully‑qualified class name
        assertThat(jsonWithType, Matchers.containsString(SimpleBean.class.getName()));
        // The rest of the fields should still be present
        assertThat(jsonWithType, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(jsonWithType, Matchers.containsString("\"age\":30"));

        // 3. Test writing a null value (should output the literal "null")
        StringWriter swNull = new StringWriter();
        JsonWriter writerNull = new JsonWriter(swNull);
        writerNull.writeImpl(null, false);
        String jsonNull = swNull.toString();
        assertEquals("null", jsonNull.trim());
    }
}
