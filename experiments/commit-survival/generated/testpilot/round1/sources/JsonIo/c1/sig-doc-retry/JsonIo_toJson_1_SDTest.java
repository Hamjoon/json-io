package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SDTest {

    /** Simple POJO used for serialization tests */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo for deserialization (not used here but good practice)
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object
        Person alice = new Person("Alice", 30);

        // Act – serialize with default options (null) and with pretty‑print enabled
        String defaultJson = JsonIo.toJson(alice, null);

        // Build WriteOptions without using the unavailable builder() method
        WriteOptions prettyOptions = new WriteOptions().setPrettyPrint(true);
        String prettyJson = JsonIo.toJson(alice, prettyOptions);

        // Assert – default JSON contains the expected fields without pretty formatting
        assertNotNull(defaultJson);
        assertThat(defaultJson, allOf(
                containsString("\"name\":\"Alice\""),
                containsString("\"age\":30")
        ));
        // No line‑breaks should be present in the default (compact) output
        assertFalse("Compact JSON should not contain line breaks", defaultJson.contains("\n"));

        // Assert – pretty JSON contains line breaks and indentation
        assertNotNull(prettyJson);
        assertThat(prettyJson, allOf(
                containsString("\"name\" : \"Alice\""),
                containsString("\"age\" : 30")
        ));
        // At least one newline indicates pretty‑print was applied
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        // Verify that the pretty JSON starts with a brace on its own line (common pretty format)
        assertTrue(prettyJson.trim().startsWith("{"));
    }
}
