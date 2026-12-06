package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJson_1_SBTest {

    // Simple POJO used for serialization testing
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
        // Arrange – create a test object
        Person p = new Person("Alice", 30);

        // Act – serialize with default (non‑pretty) options
        WriteOptions defaultOptions = WriteOptions.defaultOptions();          // <-- use the factory method provided by the current API
        String json = JsonIo.toJson(p, defaultOptions);

        // Assert – basic JSON structure is present
        assertTrue("JSON should contain the name field", json.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain the age field", json.contains("\"age\":30"));
        // No line‑breaks should be present in the compact form
        assertFalse("Compact JSON should not contain line breaks", json.contains("\n"));

        // Act – serialize with pretty‑print enabled
        WriteOptions prettyOptions = WriteOptions.defaultOptions().prettyPrint(true); // <-- enable pretty‑print via the fluent API
        String prettyJson = JsonIo.toJson(p, prettyOptions);

        // Assert – pretty output contains line breaks and spaced separators
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        assertTrue("Pretty JSON should contain spaced name field", prettyJson.contains("\"name\" : \"Alice\""));
        assertTrue("Pretty JSON should contain spaced age field", prettyJson.contains("\"age\" : 30"));
    }
}
