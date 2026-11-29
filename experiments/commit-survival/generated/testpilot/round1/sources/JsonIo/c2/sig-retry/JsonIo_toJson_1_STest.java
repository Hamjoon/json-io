package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_STest {

    // Simple POJO used for serialization testing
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
        // Arrange – create a test object and configure pretty‑print WriteOptions
        Person person = new Person("Bob", 30);
        WriteOptions options = WriteOptionsBuilder.builder()
                                                  .prettyPrint(true)   // request pretty printing
                                                  .build();

        // Act – serialize the object
        String json = JsonIo.toJson(person, options);

        // Assert – basic structural checks
        assertNotNull("Resulting JSON should not be null", json);
        assertThat("JSON should contain the name field", json, Matchers.containsString("\"name\":\"Bob\""));
        assertThat("JSON should contain the age field", json, Matchers.containsString("\"age\":30"));
        // json‑io adds type metadata by default; verify that it is present
        assertThat("JSON should contain type metadata", json, Matchers.containsString("@type"));
        // Pretty‑print should introduce line breaks
        assertThat("Pretty‑printed JSON should contain a newline", json, Matchers.containsString("\n"));
        // The JSON should start with a left brace and end with a right brace (ignoring whitespace)
        String trimmed = json.trim();
        assertTrue("JSON should start with '{' and end with '}'", trimmed.startsWith("{") && trimmed.endsWith("}"));
    }
}
