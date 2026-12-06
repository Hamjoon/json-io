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
        public Person() { }

        // Convenience constructor for readability (not used by JsonReader)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testReadObject() {
        // JSON that matches the Person POJO (no @type needed because we supply the target Type)
        String json = "{\"name\":\"Alice\",\"age\":25}";

        // Create a JsonReader for the JSON string
        JsonReader reader = new JsonReader(json);

        // Read the object using the Class object as the Type argument
        Person result = reader.readObject(Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(25, result.age);
    }
}
