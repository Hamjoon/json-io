package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SBTest {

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
        Person alice = new Person("Alice", 30);

        // Act – serialize without type information (default includes it)
        WriteOptions optsNoType = WriteOptions.builder()
                                               .showTypeInfo(false)   // suppress @type metadata
                                               .build();
        String json = JsonIo.toJson(alice, optsNoType);

        // Assert – compact JSON matches the expected string
        assertEquals("{\"name\":\"Alice\",\"age\":30}", json);

        // Act – serialize with pretty‑print enabled
        WriteOptions optsPretty = WriteOptions.builder()
                                              .showTypeInfo(false)
                                              .prettyPrint(true)
                                              .build();
        String prettyJson = JsonIo.toJson(alice, optsPretty);

        // Assert – pretty‑printed JSON contains line‑breaks and indentation
        assertThat(prettyJson, Matchers.containsString("\n"));
        assertThat(prettyJson, Matchers.containsString("  \"name\""));
        assertThat(prettyJson, Matchers.containsString("  \"age\""));
    }
}
