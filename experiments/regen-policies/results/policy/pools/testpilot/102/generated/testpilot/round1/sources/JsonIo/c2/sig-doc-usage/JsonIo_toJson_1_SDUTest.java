package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SDUTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;
        public Long id;

        public Person(String name, int age, Long id) {
            this.name = name;
            this.age = age;
            this.id = id;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object
        Person alice = new Person("Alice", 30, 1234567890123456789L);

        // Act – serialize with custom WriteOptions (pretty‑print + longs as strings)
        WriteOptions prettyLongsAsString = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();

        String prettyJson = JsonIo.toJson(alice, prettyLongsAsString);

        // Assert – pretty printing introduces line‑breaks/indentation
        assertThat("JSON should contain line breaks when prettyPrint is enabled",
                prettyJson, containsString("\n"));

        // Assert – the long value must be quoted as a JSON string
        assertThat("Long values should be written as quoted strings",
                prettyJson, containsString("\"1234567890123456789\""));

        // Assert – other fields are present and correctly rendered
        assertThat(prettyJson, both(containsString("\"name\"")).and(containsString("\"Alice\"")));
        assertThat(prettyJson, both(containsString("\"age\"")).and(containsString("30")));

        // Act – serialize with default options (null WriteOptions)
        String defaultJson = JsonIo.toJson(alice, null);

        // Assert – default output should be compact (no line breaks)
        assertThat("Default JSON should be compact (no line breaks)",
                defaultJson, not(containsString("\n")));

        // Assert – the long value should appear as a number, not a quoted string
        assertThat("Long values should be written as numbers when writeLongsAsStrings is false",
                defaultJson, not(containsString("\"1234567890123456789\"")));
        assertThat(defaultJson, containsString("1234567890123456789"));

        // Assert – other fields are still correctly rendered in the compact form
        assertThat(defaultJson, both(containsString("\"name\"")).and(containsString("\"Alice\"")));
        assertThat(defaultJson, both(containsString("\"age\"")).and(containsString("30")));
    }
}
