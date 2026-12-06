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

        // Default constructor required for JsonIo
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Call the legacy toObjects method with a null ReadOptions (should use defaults)
        Person result = JsonIo.toObjects(json, null, Person.class);

        // Verify that the object was created and fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
