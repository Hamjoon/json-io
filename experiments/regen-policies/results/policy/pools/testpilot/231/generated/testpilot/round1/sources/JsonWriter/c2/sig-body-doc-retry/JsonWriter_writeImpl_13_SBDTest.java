package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl() throws Exception {
        // 1. null should be written as the literal "null"
        ByteArrayOutputStream baosNull = new ByteArrayOutputStream();
        JsonWriter writerNull = new JsonWriter(baosNull);
        writerNull.writeImpl(null, false);
        assertEquals("null", baosNull.toString(StandardCharsets.UTF_8.name()));

        // 2. Instances of prohibited types (ProcessBuilder) should also be written as "null"
        ByteArrayOutputStream baosPb = new ByteArrayOutputStream();
        JsonWriter writerPb = new JsonWriter(baosPb);
        ProcessBuilder pb = new ProcessBuilder(); // safe, no command executed
        writerPb.writeImpl(pb, false);
        assertEquals("null", baosPb.toString(StandardCharsets.UTF_8.name()));

        // 3. A regular, supported object (Integer) should be written as its JSON representation
        ByteArrayOutputStream baosInt = new ByteArrayOutputStream();
        JsonWriter writerInt = new JsonWriter(baosInt);
        writerInt.writeImpl(42, false);
        // JsonWriter writes numbers without quotes
        assertEquals("42", baosInt.toString(StandardCharsets.UTF_8.name()));

        // 4. A simple POJO should be written as a JSON object (type information omitted when showType=false)
        ByteArrayOutputStream baosPojo = new ByteArrayOutputStream();
        JsonWriter writerPojo = new JsonWriter(baosPojo);
        SimpleBean bean = new SimpleBean("test", 7);
        writerPojo.writeImpl(bean, false);
        // Expected JSON: {"name":"test","value":7}
        // Order of fields is not guaranteed, so we check both possible orders
        String json = baosPojo.toString(StandardCharsets.UTF_8.name()).replaceAll("\\s+", "");
        boolean matches = json.equals("{\"name\":\"test\",\"value\":7}") ||
                          json.equals("{\"value\":7,\"name\":\"test\"}");
        assertTrue("Unexpected JSON for SimpleBean: " + json, matches);
    }

    // Minimal POJO used for the test
    public static class SimpleBean {
        private String name;
        private int value;

        public SimpleBean() { }

        public SimpleBean(String name, int value) {
            this.name = name;
            this.value = value;
        }

        // getters/setters required for reflection‑based serialization
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }
}
