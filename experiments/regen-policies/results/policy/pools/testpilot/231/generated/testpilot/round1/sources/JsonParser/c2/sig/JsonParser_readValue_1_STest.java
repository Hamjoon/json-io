package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;
import java.io.IOException;
import java.lang.reflect.Type;
import static org.junit.Assert.*;

public class JsonParser_readValue_1_STest {

    /** Simple POJO used for deserialization */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonParser
        public Person() { }
    }

    @Test
    public void testReadValue() throws IOException {
        // JSON that matches the Person POJO
        String json = "{\"name\":\"Bob\",\"age\":25}";

        // JsonParser has a constructor that accepts a JSON string.
        // (If the library version uses a different constructor, adjust accordingly.)
        JsonParser parser = new JsonParser(json);

        // Ask the parser to read the value as a Person instance
        Type suggestedType = Person.class;
        Person result = parser.readValue(suggestedType);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Bob", result.name);
        assertEquals(25, result.age);
    }
}
