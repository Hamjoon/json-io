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

    // Simple POJO used for serialization tests
    public static class Person {
        public String name;
        public int age;

        public Person() { }               // no‑arg constructor required by JsonIo
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object
        Person person = new Person("John", 30);

        // Act – serialize with default options (compact JSON)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String compactJson = JsonIo.toJson(person, defaultOptions);

        // Assert – compact JSON should not contain line‑breaks or indentation
        assertFalse("Compact JSON should not contain line breaks", compactJson.contains("\n"));
        assertTrue("Compact JSON should contain the name field", compactJson.contains("\"name\":\"John\""));
        assertTrue("Compact JSON should contain the age field", compactJson.contains("\"age\":30"));

        // Act – serialize with pretty‑print enabled
        WriteOptionsBuilder prettyBuilder = new WriteOptionsBuilder();
        prettyBuilder.prettyPrint(true);
        WriteOptions prettyOptions = prettyBuilder.build();
        String prettyJson = JsonIo.toJson(person, prettyOptions);

        // Assert – pretty JSON should contain line‑breaks and indentation
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        // The JsonPrettyPrinter indents with two spaces by default
        assertThat("Pretty JSON should contain indented name field",
                   prettyJson, Matchers.containsString("  \"name\""));
        assertThat("Pretty JSON should contain indented age field",
                   prettyJson, Matchers.containsString("  \"age\""));
    }
}
