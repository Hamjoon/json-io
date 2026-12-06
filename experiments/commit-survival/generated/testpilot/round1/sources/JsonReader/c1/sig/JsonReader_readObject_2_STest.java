package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_readObject_2_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testReadObject() {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Create a JsonReader for the JSON string
        JsonReader reader = new JsonReader(json);

        // Read the JSON into a Person instance
        Person result = reader.readObject(Person.class);

        // Verify that the object was created and fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
