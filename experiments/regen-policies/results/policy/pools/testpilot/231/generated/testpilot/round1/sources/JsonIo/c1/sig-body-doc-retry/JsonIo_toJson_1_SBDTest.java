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
        // Arrange – a simple object to serialize
        Person p = new Person("Alice", 25);

        // Act – serialize with default (type‑info suppressed) options
        WriteOptions noTypeInfo = new WriteOptionsBuilder()
                .showTypeInfoNever()   // ensure no @type field appears
                .build();
        String json = JsonIo.toJson(p, noTypeInfo);

        // Assert – compact JSON matches the expected string exactly
        assertEquals("{\"name\":\"Alice\",\"age\":25}", json);

        // Act – serialize with pretty‑print enabled
        WriteOptions pretty = new WriteOptionsBuilder()
                .prettyPrint(true)
                .showTypeInfoNever()
                .build();
        String prettyJson = JsonIo.toJson(p, pretty);

        // Assert – pretty JSON contains the expected field fragments.
        // JsonIo's pretty printer inserts spaces before each field but does not add spaces
        // around the colon, nor does it necessarily insert line‑breaks.
        assertThat(prettyJson, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(prettyJson, Matchers.containsString("\"age\":25"));

        // Additional sanity check – removing whitespace yields the compact form
        String compactFromPretty = prettyJson.replaceAll("\\s+", "");
        assertEquals(json, compactFromPretty);
    }
}
