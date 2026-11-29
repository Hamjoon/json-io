package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.FastStringReader;
import com.cedarsoftware.io.Resolver;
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

        // JsonParser now expects a FastReader and a Resolver.
        // FastStringReader is a concrete FastReader implementation that reads from a String.
        JsonParser parser = new JsonParser(new FastStringReader(json), new Resolver());

        // Parse the JSON into a Person instance
        Object result = parser.readValue(Person.class);

        // Verify the result type and field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
