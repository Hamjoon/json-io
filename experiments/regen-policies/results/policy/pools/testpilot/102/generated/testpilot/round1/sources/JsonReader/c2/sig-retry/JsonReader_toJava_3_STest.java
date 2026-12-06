package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonReader#toJava(java.lang.reflect.Type, Object)}.
 */
public class JsonReader_toJava_3_STest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testToJava() {
        // Build a map that mimics the structure produced by JsonReader when parsing JSON.
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("name", "Alice");
        jsonMap.put("age", 30);

        // JsonReader does not have a no‑arg constructor; use the constructor that accepts ReadOptions.
        JsonReader reader = new JsonReader(new ReadOptions());

        // Convert the map to a typed Person instance.
        Person result = (Person) reader.toJava(Person.class, jsonMap);

        // Verify that the fields were populated correctly.
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be mapped correctly", "Alice", result.name);
        assertEquals("Age should be mapped correctly", 30, result.age);
    }
}
