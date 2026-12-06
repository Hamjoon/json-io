package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SUTest {

    /** Simple POJO used for serialization testing. */
    public static class Person {
        private String name;
        private int age;

        public Person() { } // default constructor for json-io

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters (json-io uses reflection, but they are nice to have)
        public String getName() { return name; }
        public int getAge() { return age; }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange
        Person p = new Person("Alice", 25);
        StringWriter sw = new StringWriter();

        // Act
        JsonWriter jsonWriter = new JsonWriter();
        jsonWriter.write(p, sw);               // write the object to the StringWriter
        String json = sw.toString();           // retrieve the generated JSON

        // Assert
        assertNotNull("JsonWriter.write returned null", json);
        // json-io includes type metadata using the key "@type"
        assertThat(json, Matchers.containsString("@type"));
        // Verify that the fields are present with correct values
        assertThat(json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json, Matchers.containsString("\"age\":25"));
    }
}
