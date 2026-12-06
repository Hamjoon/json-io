package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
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

        // Create a JsonReader over the JSON string
        JsonReader reader = new JsonReader(new StringReader(json));

        // Deserialize using the Class object as the Type argument
        Person result = reader.readObject(Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Bob", result.name);
        assertEquals(25, result.age);
    }
}
