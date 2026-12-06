package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Use default options (null) and also an explicit ReadOptions instance
        Person fromNullOptions = JsonIo.toObjects(json, null, Person.class);
        assertNotNull("Result should not be null when using null ReadOptions", fromNullOptions);
        assertEquals("Alice", fromNullOptions.name);
        assertEquals(30, fromNullOptions.age);

        // Explicitly created ReadOptions (empty – same as defaults)
        // The builder() method is not available in this version of ReadOptions,
        // so we instantiate it directly.
        ReadOptions opts = new ReadOptions();
        Person fromExplicitOptions = JsonIo.toObjects(json, opts, Person.class);
        assertNotNull("Result should not be null when using explicit ReadOptions", fromExplicitOptions);
        assertEquals("Alice", fromExplicitOptions.name);
        assertEquals(30, fromExplicitOptions.age);

        // Verify that the returned object is indeed of the requested type
        assertTrue("Returned object must be an instance of Person", fromExplicitOptions instanceof Person);
    }
}
