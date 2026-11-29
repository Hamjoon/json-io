package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link JsonReader#toJava(java.lang.reflect.Type, Object)}.
 */
public class JsonReader_toJava_3_SUTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() { }
    }

    @Test
    public void testToJava() {
        // Build a map that mimics the JSON structure for a Person instance
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("name", "Bob");
        jsonMap.put("age", 40);

        // Create a JsonReader with the map as the root object and default options
        JsonReader reader = new JsonReader(jsonMap, new ReadOptionsBuilder().build());

        // Convert the map to a Person instance using the toJava method
        Object result = reader.toJava(Person.class, jsonMap);

        // Verify the conversion produced a Person with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Bob", person.name);
        assertEquals(40, person.age);
    }
}
