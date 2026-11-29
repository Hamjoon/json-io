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

        // No‑arg constructor required for deserialization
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

        // Act – serialize with pretty‑print enabled
        WriteOptions prettyOpts = new WriteOptions();
        // The WriteOptions class in the version used does not have a builder().
        // Instead we set the prettyPrint flag directly (field is public) or via setter if available.
        prettyOpts.prettyPrint = true;               // direct field access
        // If a setter exists, the following would also work:
        // prettyOpts.setPrettyPrint(true);

        String prettyJson = JsonIo.toJson(p, prettyOpts);

        // Assert – pretty JSON should contain line‑breaks and indentation
        assertThat(prettyJson, containsString("\n"));
        assertThat(prettyJson, containsString("  \"name\""));
        assertThat(prettyJson, containsString("  \"age\""));
        assertThat(prettyJson, containsString("\"Alice\""));
        assertThat(prettyJson, containsString("30"));

        // Act – serialize with default (compact) options
        String compactJson = JsonIo.toJson(p, null);

        // Assert – compact JSON should be a single line without whitespace between fields
        assertThat(compactJson, not(containsString("\n")));
        assertThat(compactJson, not(containsString("  ")));
        assertThat(compactJson, both(containsString("\"name\":\"Alice\""))
                                 .and(containsString("\"age\":30")));
    }
}
