package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SBDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person() { } // default ctor for json-io

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange – create a simple object to serialize
        Person p = new Person("Alice", 30);

        // Act – write the object using JsonWriter into a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(p);
        writer.flush();                     // ensure all data is pushed to the stream
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Assert – the JSON should contain the type information and the field values
        // json‑io includes the fully‑qualified class name under the key "@type"
        assertThat("JSON output should contain the @type property with the class name",
                json, Matchers.containsString("@type"));
        assertThat("JSON output should contain the fully‑qualified class name",
                json, Matchers.containsString(Person.class.getName()));
        assertThat("JSON output should contain the name field",
                json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat("JSON output should contain the age field",
                json, Matchers.containsString("\"age\":30"));
    }
}
