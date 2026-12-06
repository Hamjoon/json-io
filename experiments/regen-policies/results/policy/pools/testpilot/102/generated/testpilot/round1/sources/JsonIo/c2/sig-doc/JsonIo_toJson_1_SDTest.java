package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJson_1_SDTest {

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
    public void testToJson() {
        // Arrange – create a test object
        Person p = new Person("John", 30);

        // Act – serialize with pretty‑print and minimal type info
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .showTypeInfoMinimal()
                .build();
        String prettyJson = JsonIo.toJson(p, opts);

        // Assert – pretty‑print produced newlines
        assertTrue("JSON should contain newline characters when prettyPrint is enabled",
                prettyJson.contains("\n"));

        // Assert – minimal type information is present (Json‑io uses the @type key)
        assertTrue("JSON should contain a @type entry for minimal type info",
                prettyJson.contains("@type"));

        // Assert – object fields are correctly rendered
        assertTrue("JSON should contain the name field",
                prettyJson.contains("\"name\":\"John\""));
        assertTrue("JSON should contain the age field",
                prettyJson.contains("\"age\":30"));

        // Act – serialize with default (null) options, which should be compact
        String compactJson = JsonIo.toJson(p, null);

        // Assert – compact JSON should not contain newline characters
        assertFalse("Compact JSON should not contain newline characters",
                compactJson.contains("\n"));

        // Assert – compact JSON still contains the same data (ignoring whitespace)
        assertTrue("Compact JSON should contain the name field",
                compactJson.contains("\"name\":\"John\""));
        assertTrue("Compact JSON should contain the age field",
                compactJson.contains("\"age\":30"));
    }
}
