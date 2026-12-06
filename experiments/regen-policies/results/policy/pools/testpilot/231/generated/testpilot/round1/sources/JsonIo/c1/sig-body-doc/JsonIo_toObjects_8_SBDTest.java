package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SBDTest {

    /** Simple POJO used for JSON deserialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // Arrange – a JSON representation of a Person
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toObjects_8_SBDTest$Person\",\"name\":\"Alice\",\"age\":30}";

        // Act – deserialize using the legacy toObjects method with a null ReadOptions (default options)
        Person result = JsonIo.toObjects(json, null, Person.class);

        // Assert – the resulting object should have the expected field values
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
