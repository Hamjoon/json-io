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
public class JsonIo_toJson_1_SBDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by many serializers
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object
        Person p = new Person("John", 30);

        // Act – serialize with default (null) options
        String jsonDefault = JsonIo.toJson(p, null);

        // Assert – default JSON contains the expected fields in a compact form
        assertNotNull("Resulting JSON must not be null", jsonDefault);
        assertThat(jsonDefault, Matchers.containsString("\"name\":\"John\""));
        assertThat(jsonDefault, Matchers.containsString("\"age\":30"));
        // The default output should not contain line‑breaks
        assertFalse("Default JSON should be compact (no newlines)", jsonDefault.contains("\n"));

        // Act – serialize with pretty‑print enabled
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        String jsonPretty = JsonIo.toJson(p, prettyOptions);

        // Assert – pretty JSON contains line‑breaks and the same field data
        assertNotNull("Pretty JSON must not be null", jsonPretty);
        assertTrue("Pretty JSON should contain newline characters", jsonPretty.contains("\n"));
        assertThat(jsonPretty, Matchers.containsString("\"name\":\"John\""));
        assertThat(jsonPretty, Matchers.containsString("\"age\":30"));
    }
}
