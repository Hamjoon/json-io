package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() { }
    }

    @Test
    public void testToJava() {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // First parse the JSON into the generic representation (Map, List, etc.)
        JsonReader reader = new JsonReader();
        Object genericRoot = reader.read(json);

        // Now convert the generic representation into a strongly‑typed Person object
        Person result = (Person) reader.toJava(Person.class, genericRoot);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
