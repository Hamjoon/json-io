package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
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
    public void testWrite() throws Exception {
        // 1. Null handling – should produce the literal "null".
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(null);
        assertEquals("null", out.toString(StandardCharsets.UTF_8.name()));

        // 2. Serialize a simple POJO – verify that all fields appear in the output.
        out.reset();
        writer = new JsonWriter(out);
        writer.write(new Person("Alice", 25));
        String personJson = out.toString(StandardCharsets.UTF_8.name());
        assertThat(personJson, allOf(
                containsString("\"name\":\"Alice\""),
                containsString("\"age\":25")
        ));

        // 3. Serialize a Map – order of entries is not guaranteed, so check for each entry.
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        out.reset();
        writer = new JsonWriter(out);
        writer.write(map);
        String mapJson = out.toString(StandardCharsets.UTF_8.name());
        assertThat(mapJson, allOf(
                containsString("\"a\":1"),
                containsString("\"b\":2")
        ));
    }
}
