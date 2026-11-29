package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link JsonParser#readValue(java.lang.reflect.Type)}.
 */
public class JsonParser_readValue_1_STest {

    // Simple POJO used for deserialization testing
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testReadValue() throws IOException {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Create a parser for the JSON string
        JsonParser parser = new JsonParser(json);

        // Parse the JSON into a Person instance
        Object result = parser.readValue(Person.class);

        // Verify the result type and field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
