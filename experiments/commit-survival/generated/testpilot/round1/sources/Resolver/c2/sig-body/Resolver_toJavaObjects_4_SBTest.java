package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SBTest {

    // Simple POJO used for the conversion test
    public static class Person {
        private String name;
        private int age;

        // getters / setters required for the library to populate fields
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testToJavaObjects() {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into a JsonObject (the internal representation used by Resolver)
        JsonReader reader = new JsonReader();
        Object parsed = reader.read(json);
        assertTrue("Parsed root must be a JsonObject", parsed instanceof JsonObject);
        JsonObject rootObj = (JsonObject) parsed;

        // Resolve the JsonObject into a concrete Person instance
        Resolver resolver = new Resolver();
        Person person = resolver.toJavaObjects(rootObj, Person.class);

        // Verify the conversion succeeded and the fields were populated correctly
        assertNotNull("Resolver should return a non‑null Person", person);
        assertEquals("Alice", person.getName());
        assertEquals(30, person.getAge());

        // Verify that a null JsonObject yields a null result (edge case)
        Person nullPerson = resolver.toJavaObjects(null, Person.class);
        assertNull("Resolver should return null when the JsonObject argument is null", nullPerson);
    }
}
