package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link JsonParser#readValue(Class)}.
 */
public class JsonParser_readValue_1_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonParser
        public Person() {}
    }

    @Test
    public void testReadValue() throws Exception {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // JsonParser reads from a Reader; we use a StringReader for the test JSON
        JsonParser parser = new JsonParser(new StringReader(json));

        // Invoke the method under test
        Person result = parser.readValue(Person.class);

        // Verify that the object was created correctly
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name field should be parsed correctly", "Alice", result.name);
        assertEquals("Age field should be parsed correctly", 30, result.age);
    }
}
