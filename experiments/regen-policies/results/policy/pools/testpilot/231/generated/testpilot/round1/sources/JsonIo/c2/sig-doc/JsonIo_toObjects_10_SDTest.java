package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the legacy {@code JsonIo.toObjects(JsonObject, ReadOptions, Class<T>)} method.
 */
public class JsonIo_toObjects_10_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo
        public Person() { }
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject that represents a Person instance
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Convert using the legacy API (null ReadOptions means defaults)
        Person result = JsonIo.toObjects(json, null, Person.class);

        // Verify that the fields were populated correctly
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
