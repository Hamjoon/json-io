package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SBTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – a JSON representation of a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Act – deserialize using the overloaded toObjects method
        // Use a plain ReadOptions instance (the builder method is not available in this version)
        Person result = JsonIo.toObjects(json, new ReadOptions(), Person.class);

        // Assert – the resulting object matches the expected state
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
