package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_write_10_SBDTest {

    /** Simple POJO used for serialization testing. */
    static class Person {
        public String name;
        public int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() {
        // Serialize a regular object and verify its JSON representation.
        JsonWriter writer = new JsonWriter();
        Person p = new Person("Alice", 30);
        writer.write(p);
        String json = writer.toString();

        assertNotNull("JSON output should not be null", json);
        assertThat("JSON should contain the name field",
                json, containsString("\"name\":\"Alice\""));
        assertThat("JSON should contain the age field",
                json, containsString("\"age\":30"));

        // Serialize a null reference and verify that the literal "null" is emitted.
        JsonWriter nullWriter = new JsonWriter();
        nullWriter.write(null);
        String nullJson = nullWriter.toString().trim();
        assertEquals("null", nullJson);
    }
}
