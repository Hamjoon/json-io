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
public class JsonIo_toJson_1_STest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person() { }               // needed for deserialization (not used here)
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
        WriteOptions prettyOpts = WriteOptions.builder()
                                              .prettyPrint(true)
                                              .build();
        String prettyJson = JsonIo.toJson(p, prettyOpts);

        // Assert – pretty JSON contains line breaks and indentation
        assertThat(prettyJson, Matchers.containsString("\n"));
        assertThat(prettyJson, Matchers.containsString("  \"name\""));
        assertThat(prettyJson, Matchers.containsString("\"Alice\""));
        assertThat(prettyJson, Matchers.containsString("\"age\""));
        assertThat(prettyJson, Matchers.containsString("30"));

        // Act – serialize with pretty‑print disabled (compact form)
        WriteOptions compactOpts = WriteOptions.builder()
                                               .prettyPrint(false)
                                               .build();
        String compactJson = JsonIo.toJson(p, compactOpts);

        // Assert – compact JSON does NOT contain line breaks
        assertThat(compactJson, Matchers.not(Matchers.containsString("\n")));
        // Still contains the same data
        assertThat(compactJson, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(compactJson, Matchers.containsString("\"age\":30"));
    }
}
