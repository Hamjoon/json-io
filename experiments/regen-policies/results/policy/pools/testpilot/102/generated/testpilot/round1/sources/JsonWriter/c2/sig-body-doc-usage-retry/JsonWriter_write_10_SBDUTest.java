package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBDUTest {

    @Test
    public void testWrite() {
        // Simple POJO to be serialized
        class Person {
            public String name;
            public int age;

            public Person(String name, int age) {
                this.name = name;
                this.age = age;
            }
        }

        Person p = new Person("Alice", 25);

        // JsonWriter writes to an OutputStream; use ByteArrayOutputStream to capture the output
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Invoke the method under test
        writer.write(p);

        // Retrieve the generated JSON
        String json = out.toString(StandardCharsets.UTF_8);

        // Basic sanity checks
        assertNotNull("JSON output should not be null", json);
        assertThat("JSON should contain the name field", json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat("JSON should contain the age field", json, Matchers.containsString("\"age\":25"));
        // json-io includes type information by default; verify its presence
        assertThat("JSON should contain type metadata", json, Matchers.containsString("@type"));
    }
}
