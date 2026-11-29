package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_readObject_2_STest {

    // Simple POJO used for deserialization testing
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() { }
    }

    @Test
    public void testReadObject() throws Exception {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Deserialize using the static JsonReader method that accepts a JSON string and a target type
        Person result = JsonReader.readObject(json, Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
