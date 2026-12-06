package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJson_1_SBDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by Json-io
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // ------------------------------------------------------------
        // 1. Serialize with default (null) WriteOptions – compact JSON
        // ------------------------------------------------------------
        Person p = new Person("Alice", 30);
        String compactJson = JsonIo.toJson(p, null);

        // Json‑io always adds an @type entry with the fully‑qualified class name.
        String expectedCompact = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toJson_1_SBDTest$Person\",\"name\":\"Alice\",\"age\":30}";
        assertEquals("Compact JSON does not match expected output", expectedCompact, compactJson);

        // ------------------------------------------------------------
        // 2. Serialize with pretty‑print option – multiline, indented JSON
        // ------------------------------------------------------------
        WriteOptions prettyOpts = new WriteOptionsBuilder()
                                      .prettyPrint(true)
                                      .build();

        String prettyJson = JsonIo.toJson(p, prettyOpts);

        // Verify that pretty printing introduced line‑breaks and indentation.
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        assertTrue("Pretty JSON should contain indentation before \"name\" field", prettyJson.contains("  \"name\""));

        // Remove all whitespace from the pretty JSON and compare with the compact version.
        String normalizedPretty = prettyJson.replaceAll("\\s+", "");
        assertEquals("JSON content differs between compact and pretty versions",
                     compactJson, normalizedPretty);
    }
}
