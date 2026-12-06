package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDUTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testToJava() {
        // Build a JSON‑like map that represents a Person instance
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("name", "Alice");
        jsonMap.put("age", 30);

        // Create a JsonReader with default options (no special features needed)
        JsonReader reader = new JsonReader(jsonMap, new ReadOptionsBuilder().build());

        // Convert the map to a Person object using the toJava(Type, Object) method
        Type targetType = Person.class;
        Object result = reader.toJava(targetType, jsonMap);

        // Verify the conversion result
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);

        Person person = (Person) result;
        assertEquals("Name should be deserialized correctly", "Alice", person.name);
        assertEquals("Age should be deserialized correctly", 30, person.age);
    }
}
