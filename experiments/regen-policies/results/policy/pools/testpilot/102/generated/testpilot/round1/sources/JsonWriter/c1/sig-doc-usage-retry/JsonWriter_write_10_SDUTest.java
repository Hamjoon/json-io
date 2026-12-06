package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SDUTest {

    /** Simple POJO used for serialization testing. */
    public static class Person {
        private String name;
        private int age;

        public Person() { }               // needed for json-io reflection
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a test object
        Person p = new Person("John Doe", 30);

        // Act: serialize the object to JSON using an instance of JsonWriter
        JsonWriter writer = new JsonWriter();
        StringWriter out = new StringWriter();
        writer.write(p, out);
        String json = out.toString();

        // Assert: the JSON string must contain the expected fields and values.
        // json-io includes type information by default, so we check for both the
        // type marker and the actual field data.
        assertNotNull("JsonWriter.write returned null", json);
        // The output should be a JSON object (starts with '{' and ends with '}')
        assertTrue("Result should start with '{' and end with '}'",
                json.trim().startsWith("{") && json.trim().endsWith("}"));
        // Verify that the type information for Person is present
        assertThat(json,
                Matchers.containsString("\"@type\":\"com.cedarsoftware.io.JsonWriter_write_10_SDUTest$Person\""));
        // Verify that the fields are correctly serialized
        assertThat(json, Matchers.containsString("\"name\":\"John Doe\""));
        assertThat(json, Matchers.containsString("\"age\":30"));
    }
}
