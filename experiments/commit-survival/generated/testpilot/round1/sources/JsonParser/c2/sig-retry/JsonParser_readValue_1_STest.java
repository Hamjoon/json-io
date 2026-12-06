package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.FastStringReader;
import com.cedarsoftware.io.Resolver;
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

        // JsonParser expects a FastReader and a Resolver.
        // FastStringReader is a concrete FastReader implementation that reads from a String.
        JsonParser parser = new JsonParser(new FastStringReader(json), new Resolver());

        // Invoke the method under test (the method returns Object, so we cast)
        Person result = (Person) parser.readValue(Person.class);

        // Verify that the object was created correctly
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name field should be parsed correctly", "Alice", result.name);
        assertEquals("Age field should be parsed correctly", 30, result.age);
    }
}
