package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SBDTest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // JSON that matches the Person structure; no @type needed because we supply the root class
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Call the legacy toObjects method with default (null) ReadOptions
        Person result = JsonIo.toObjects(json, (ReadOptions) null, Person.class);

        // Verify that the object was created and populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
