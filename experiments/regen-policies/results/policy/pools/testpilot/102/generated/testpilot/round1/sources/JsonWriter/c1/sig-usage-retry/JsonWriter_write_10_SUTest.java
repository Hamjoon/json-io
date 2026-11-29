package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_write_10_SUTest {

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
        // Arrange – create an instance to be serialized
        Person p = new Person("Alice", 30);

        // Act – serialize the object using an instance of JsonWriter
        JsonWriter writer = new JsonWriter();
        writer.write(p);                     // writes JSON into the writer's internal buffer
        String json = writer.toString();     // retrieve the generated JSON string

        // Assert – the JSON string is not null and contains the expected fields and type metadata
        assertNotNull("JsonWriter.write returned null", json);
        assertThat("JSON should contain the name field",
                json, containsString("\"name\":\"Alice\""));
        assertThat("JSON should contain the age field",
                json, containsString("\"age\":30"));
        // json‑io includes type information for non‑primitive objects by default
        assertThat("JSON should contain type metadata",
                json, containsString("@type"));
    }
}
