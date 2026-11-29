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
public class JsonIo_toJson_1_SBTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by json‑io for deserialization (not used here but good practice)
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object and default write options
        Person p = new Person("Alice", 25);
        // Use the builder to obtain the default WriteOptions instance
        WriteOptions opts = WriteOptions.builder().build();

        // Act – serialize the object
        String json = JsonIo.toJson(p, opts);

        // Assert – the JSON string is not null, contains the expected fields,
        // and is not pretty‑printed (no line‑breaks) when default options are used.
        assertNotNull("Resulting JSON should not be null", json);
        assertThat(json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json, Matchers.containsString("\"age\":25"));
        assertFalse("Default options should produce compact JSON without line breaks", json.contains("\n"));
    }
}
