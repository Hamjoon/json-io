package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SBDTest {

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
        // Arrange – a simple object to serialize
        Person p = new Person("Bob", 30);

        // Act – serialize with pretty‑print enabled
        WriteOptions prettyOpts = WriteOptions.builder()
                                              .prettyPrint(true)
                                              .build();
        String prettyJson = JsonIo.toJson(p, prettyOpts);

        // Assert – pretty output contains line‑breaks and the expected fields
        assertThat(prettyJson, Matchers.allOf(
                Matchers.containsString("\"@type\":\"com.cedarsoftware.io.JsonIo_toJson_1_SBDTest$Person\""),
                Matchers.containsString("\"name\":\"Bob\""),
                Matchers.containsString("\"age\":30"),
                Matchers.containsString("\n") // at least one newline indicates pretty printing
        ));

        // Act – serialize with default options (null)
        String compactJson = JsonIo.toJson(p, null);

        // Assert – compact output does NOT contain line‑breaks but still contains the same data
        assertThat(compactJson, Matchers.allOf(
                Matchers.containsString("\"@type\":\"com.cedarsoftware.io.JsonIo_toJson_1_SBDTest$Person\""),
                Matchers.containsString("\"name\":\"Bob\""),
                Matchers.containsString("\"age\":30"),
                Matchers.not(Matchers.containsString("\n"))
        ));
    }
}
