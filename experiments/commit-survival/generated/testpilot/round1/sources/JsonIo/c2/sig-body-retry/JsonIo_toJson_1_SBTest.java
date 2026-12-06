package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonIo_toJson_1_SBTest {

    /** Simple POJO used for serialization tests. */
    static class Person {
        public String name;
        public int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object and default write options
        Person p = new Person("Alice", 30);
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();

        // Act – serialize with default options
        String json = JsonIo.toJson(p, defaultOpts);

        // Assert – basic JSON structure is correct
        assertNotNull("Resulting JSON must not be null", json);
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"name\":\"Alice\""),
                Matchers.containsString("\"age\":30")
        ));

        // Act – serialize with pretty‑print enabled
        WriteOptions prettyOpts = new WriteOptionsBuilder()
                .setPrettyPrint(true)          // enable pretty printing
                .build();
        String prettyJson = JsonIo.toJson(p, prettyOpts);

        // Assert – pretty JSON contains line breaks and the same data
        assertNotNull("Pretty JSON must not be null", prettyJson);
        assertThat(prettyJson, Matchers.containsString("\n"));
        assertThat(prettyJson, Matchers.allOf(
                Matchers.containsString("\"name\":\"Alice\""),
                Matchers.containsString("\"age\":30")
        ));
    }
}
