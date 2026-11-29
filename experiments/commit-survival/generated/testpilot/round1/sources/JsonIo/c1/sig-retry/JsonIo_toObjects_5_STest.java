package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code JsonIo.toObjects(JsonObject, ReadOptions, Class<T>)} method.
 */
public class JsonIo_toObjects_5_STest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject that represents {"name":"Alice","age":42}
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 42);

        // Use the default read options – they are sufficient for this simple case
        // In json‑io 5 the default options are obtained via the builder.
        ReadOptions readOptions = ReadOptions.builder().build();

        // Convert the JsonObject into a strongly‑typed Person instance
        Person result = JsonIo.toObjects(json, readOptions, Person.class);

        // Verify that the conversion produced a correctly populated Person object
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 42, result.age);
    }
}
