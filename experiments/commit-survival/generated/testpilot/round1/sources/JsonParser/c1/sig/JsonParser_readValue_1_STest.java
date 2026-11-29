package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests the {@link JsonParser#readValue(Class)} method.
 */
public class JsonParser_readValue_1_STest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testReadValue() throws Exception {
        // JSON that represents a Person instance.
        String json = "{\"name\":\"Alice\",\"age\":25}";

        // Create a JsonParser that reads from the JSON string.
        JsonParser parser = new JsonParser(new StringReader(json), false, false, null, null);

        // Ask the parser to read the value as a Person.
        Person result = parser.readValue(Person.class);

        // Verify that the deserialized object matches the JSON content.
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(25, result.age);
    }
}
