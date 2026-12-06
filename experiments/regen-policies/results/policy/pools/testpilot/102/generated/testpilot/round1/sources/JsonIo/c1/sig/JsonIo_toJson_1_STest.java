package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJson_1_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object and configure WriteOptions
        Person p = new Person("Alice", 30);
        WriteOptions options = new WriteOptions();
        // Enable pretty‑print to exercise an option; the method exists in JsonIo's WriteOptions
        options.setPrettyPrint(true);

        // Act – serialize the object
        String json = JsonIo.toJson(p, options);

        // Assert – basic sanity checks on the produced JSON
        assertNotNull("Resulting JSON string should not be null", json);
        // The JSON should start with '{' and end with '}' (ignoring surrounding whitespace)
        String trimmed = json.trim();
        assertTrue("JSON should start with '{'", trimmed.startsWith("{"));
        assertTrue("JSON should end with '}'", trimmed.endsWith("}"));

        // Verify that the fields are present and correctly rendered
        assertTrue("JSON should contain the name field",
                json.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain the age field",
                json.contains("\"age\":30"));

        // Because we turned on pretty‑print, the output should contain line‑breaks
        assertTrue("Pretty‑print should introduce line breaks",
                json.contains("\n"));
    }
}
