package com.cedarsoftware.io;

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

        // Convert the map to a Person instance using the static toJava method
        Object result = JsonReader.toJava(Person.class, jsonMap);

        // Verify the conversion produced a Person with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Bob", person.name);
        assertEquals(40, person.age);
    }
}
