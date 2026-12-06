package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDUTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by Json-io
        public Person() { }
    }

    @Test
    public void testToJava() {
        // Json‑io requires a type hint when deserialising to a concrete class.
        // The @type property tells JsonReader which class to instantiate.
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonReader_toJava_3_SDUTest$Person\",\"name\":\"Alice\",\"age\":25}";

        // Build default read options (no special features needed for this test)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Create the JsonReader – it parses the JSON string immediately.
        JsonReader reader = new JsonReader(json, options);

        // Convert the parsed JSON structure to a Person instance.
        // Passing null for the root argument tells JsonReader to use the internally parsed root.
        Object result = reader.toJava(Person.class, null);

        // Verify that the conversion succeeded and the fields are populated correctly.
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(25, person.age);
    }
}
