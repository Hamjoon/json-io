package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SBUTest {

    // Simple POJO used for serialization tests
    public static class Person {
        public String name;
        public int age;
        public long id;

        public Person(String name, int age, long id) {
            this.name = name;
            this.age = age;
            this.id = id;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a Person instance
        Person p = new Person("Alice", 30, 12345L);

        // Build WriteOptions:
        //  • prettyPrint = false (compact output)
        //  • writeLongsAsStrings = true (long values become JSON strings)
        //  • include only the fields "name" and "id"
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(false)
                .writeLongsAsStrings(true)
                .include(Person.class, "name", "id")   // corrected method name
                .build();

        // Act – serialize the object
        String json = JsonIo.toJson(p, options);

        // Assert – verify the JSON string
        // 1. It must be a compact JSON object
        assertThat(json, startsWith("{"));
        assertThat(json, endsWith("}"));
        // 2. It must contain the "name" field with the correct value
        assertThat(json, containsString("\"name\":\"Alice\""));
        // 3. The "id" field must be present and rendered as a JSON string (quoted)
        assertThat(json, containsString("\"id\":\"12345\""));
        // 4. The "age" field must NOT be present because we limited the fields
        assertThat(json, not(containsString("age")));
        // 5. No extra whitespace should be present (compact mode)
        assertFalse("JSON should not contain line breaks in compact mode", json.contains("\n"));
        assertFalse("JSON should not contain spaces after commas in compact mode", json.matches(".*\\{.*\\s+.*\\}.*"));
    }
}
