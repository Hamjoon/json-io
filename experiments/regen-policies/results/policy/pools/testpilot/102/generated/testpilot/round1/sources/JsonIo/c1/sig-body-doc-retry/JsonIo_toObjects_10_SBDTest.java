package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SBDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // Required no‑arg constructor for JsonIo
        public Person() {
        }
    }

    @Test
    public void testToObjects() {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into a generic object (the library returns a Map‑like structure)
        Object jsonObject = JsonIo.fromJson(json);

        // Convert using the legacy toObjects method with a null ReadOptions
        Person person = JsonIo.toObjects(jsonObject, null, Person.class);
        assertNotNull("Resulting Person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // Convert again using an explicit (but default) ReadOptions instance.
        // ReadOptions is abstract in this version, so we instantiate it via an anonymous subclass.
        ReadOptions opts = new ReadOptions() {};
        Person personWithOpts = JsonIo.toObjects(jsonObject, opts, Person.class);
        assertNotNull("Resulting Person with explicit ReadOptions should not be null", personWithOpts);
        assertEquals(person.name, personWithOpts.name);
        assertEquals(person.age, personWithOpts.age);
    }
}
