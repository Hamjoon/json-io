package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SBDTest {

    /** Simple POJO used for JSON serialization verification. */
    public static class Person {
        public String name;
        public int age;

        public Person() {} // default ctor for json-io

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // ---- Test writing a null value ----
        StringWriter nullSw = new StringWriter();
        JsonWriter nullWriter = new JsonWriter(nullSw);
        nullWriter.write(null);
        nullWriter.flush();
        assertEquals("null", nullSw.toString().trim());

        // ---- Test writing a regular POJO ----
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        Person p = new Person("Alice", 30);
        writer.write(p);
        writer.flush();
        String json = sw.toString();

        // json-io includes a @type field; we only assert the presence of the expected data.
        assertTrue("JSON should contain the name field", json.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain the age field", json.contains("\"age\":30"));
        // Ensure that the output is a JSON object (starts with '{' and ends with '}')
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));
    }
}
