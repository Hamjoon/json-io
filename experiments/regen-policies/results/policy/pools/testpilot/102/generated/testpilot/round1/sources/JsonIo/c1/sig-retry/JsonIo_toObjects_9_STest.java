package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonIo#toObjects(InputStream, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_9_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange: create a JSON representation of a Person
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use the builder to create a default ReadOptions instance
        ReadOptions options = new ReadOptionsBuilder().build();

        // Act: deserialize the JSON into a Person instance
        Person result = JsonIo.toObjects(in, options, Person.class);

        // Assert: verify that the deserialized object matches the expected values
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
