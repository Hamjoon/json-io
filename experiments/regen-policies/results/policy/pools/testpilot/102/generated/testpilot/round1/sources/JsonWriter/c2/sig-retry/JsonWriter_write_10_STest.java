package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_STest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() {
        // Test normal object serialization
        Person alice = new Person("Alice", 30);
        JsonWriter writer = new JsonWriter();
        writer.write(alice);
        String json = writer.toString();

        // json‑io includes type metadata by default; verify key parts are present
        assertThat(json, Matchers.containsString("\"@type\""));
        assertThat(json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json, Matchers.containsString("\"age\":30"));

        // Test null handling – should produce the literal "null"
        JsonWriter nullWriter = new JsonWriter();
        nullWriter.write(null);
        String nullJson = nullWriter.toString();
        assertEquals("null", nullJson);
    }
}
