package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_resolveObjects_4_STest {

    // Simple POJO used for deserialization test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() {}
    }

    /**
     * Subclass that makes the protected {@code resolveObjects} method visible for testing.
     * Uses a constructor that matches one of JsonReader's available constructors.
     */
    private static class TestableJsonReader extends JsonReader {
        public TestableJsonReader() {
            // JsonReader has a constructor that accepts a ReadOptions instance.
            super(new ReadOptions());
        }

        public Object resolve(JsonObject rootObj, Type rootType) {
            // The protected method is generic; we delegate to it directly.
            return super.resolveObjects(rootObj, rootType);
        }
    }

    @Test
    public void testResolveObjects() {
        // JSON that encodes a Person instance.  The @type field must contain the fully‑qualified
        // class name so that JsonReader can locate the class.
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonReader_resolveObjects_4_STest$Person\","
                    + "\"name\":\"Alice\",\"age\":25}";

        // Parse the JSON into a JsonObject (the intermediate representation used by JsonReader)
        JsonObject rootObj = JsonReader.readJsonObject(new StringReader(json));

        // Resolve the JsonObject into a concrete Java object
        TestableJsonReader reader = new TestableJsonReader();
        Object result = reader.resolve(rootObj, Person.class);

        // Verify that the result is a Person with the expected field values
        assertNotNull("Resulting object should not be null", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(25, p.age);
    }
}
