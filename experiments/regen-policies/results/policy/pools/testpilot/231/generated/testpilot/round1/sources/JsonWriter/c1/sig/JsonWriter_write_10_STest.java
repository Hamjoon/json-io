package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_STest {

    /** Simple POJO used for JSON serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() {
        // 1. Null handling – should produce the literal "null".
        JsonWriter writer = new JsonWriter();
        writer.write(null);
        assertEquals("null", writer.toString());

        // 2. Serialize a simple POJO – verify that all fields appear in the output.
        writer = new JsonWriter();
        writer.write(new Person("Alice", 25));
        String personJson = writer.toString();
        assertThat(personJson, allOf(
                containsString("\"name\":\"Alice\""),
                containsString("\"age\":25")
        ));

        // 3. Serialize a Map – order of entries is not guaranteed, so check for each entry.
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        writer = new JsonWriter();
        writer.write(map);
        String mapJson = writer.toString();
        assertThat(mapJson, allOf(
                containsString("\"a\":1"),
                containsString("\"b\":2")
        ));
    }
}
