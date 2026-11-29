package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SBTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Arrange: JSON that represents a Person instance
        String json = "{\"name\":\"Bob\",\"age\":25}";

        // JsonReader provides a static helper to obtain a JsonObject from a JSON string
        JsonObject jsonObject = JsonReader.readJsonObject(json);

        // JsonReader is a concrete subclass of Resolver; instantiate it with default options
        JsonReader resolver = new JsonReader(new java.io.ByteArrayInputStream(new byte[0]), new ReadOptions());

        // Act: use the Resolver (via JsonReader) to convert the JsonObject into a Person
        Person person = resolver.toJavaObjects(jsonObject, Person.class);

        // Assert: the resulting Person matches the JSON data
        assertNotNull("Resolver should return a non‑null object for valid JsonObject", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // Additional check: passing a null JsonObject should return null
        Person nullResult = resolver.toJavaObjects(null, Person.class);
        assertNull("Resolver should return null when the JsonObject argument is null", nullResult);
    }
}
