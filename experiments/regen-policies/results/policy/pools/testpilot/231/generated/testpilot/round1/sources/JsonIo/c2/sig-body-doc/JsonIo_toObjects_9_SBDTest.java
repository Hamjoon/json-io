package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_9_SBDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonIo
        public Person() { }

        // Convenience constructor for readability (not used by JsonIo)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Call the legacy toObjects method with a null ReadOptions (should use defaults)
        Person result = JsonIo.toObjects(in, null, Person.class);

        // Verify that the object was correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
