package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests the JsonReader#readObject(Type) method.
 */
public class JsonReader_readObject_2_STest {

    // Simple POJO used for deserialization testing
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testReadObject() {
        // JSON representing a Person instance
        String json = "{\"name\":\"Bob\",\"age\":25}";

        // Use the static convenience method that accepts a JSON string and a target type
        Person result = JsonReader.readObject(json, Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Bob", result.name);
        assertEquals(25, result.age);
    }
}
