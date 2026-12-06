package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonIo#toJava(String, ReadOptions)}.
 */
public class JsonIo_toJava_3_SBDUTest {

    /** Simple POJO used for JSON deserialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by many JSON libraries
        public Person() {}
    }

    @Test
    public void testToJava() {
        // Arrange: a JSON representation of a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Build default read options (equivalent to calling new ReadOptionsBuilder().build())
        ReadOptions options = new ReadOptionsBuilder().build();

        // Act: deserialize the JSON string to a Person object
        Person result = JsonIo.toJava(json, options).asClass(Person.class);

        // Assert: the resulting object has the expected field values
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
