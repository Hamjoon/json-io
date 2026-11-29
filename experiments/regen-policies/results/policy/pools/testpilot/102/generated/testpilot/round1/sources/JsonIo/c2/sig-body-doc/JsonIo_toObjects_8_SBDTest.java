package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SBDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() { }

        // Convenience constructor for readability (not used by JsonIo)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Call the legacy toObjects method with a null ReadOptions (default options)
        Person result = JsonIo.toObjects(json, null, Person.class);

        // Verify that the object was created and fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
