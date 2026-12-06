package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SBDTest {

    /** Simple POJO used for deserialization testing. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // JsonIo expects a @type property that contains the fully‑qualified class name.
        String json = "{"
                + "\"@type\":\"com.cedarsoftware.io.JsonIo_toObjects_3_SBDTest$Person\","
                + "\"name\":\"Alice\","
                + "\"age\":30"
                + "}";

        // Deserialize the JSON string to a Person instance.
        Person result = JsonIo.toObjects(json, null, Person.class);

        // Verify that the object was created correctly.
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
