package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_10_STest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject that represents a Person instance
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 27);

        // Convert the JsonObject back to a Person using the default read options
        Person result = JsonIo.toObjects(json, ReadOptions.DEFAULT, Person.class);

        // Verify that the conversion succeeded and the fields are correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(27, result.age);
    }
}
