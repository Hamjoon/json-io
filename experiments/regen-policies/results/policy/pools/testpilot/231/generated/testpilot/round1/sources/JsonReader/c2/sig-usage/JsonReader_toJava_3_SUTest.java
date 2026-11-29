package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_toJava_3_SUTest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonReader
        public Person() {}
    }

    @Test
    public void testToJava() {
        // JSON representation of a Person instance
        String json = "{\"name\":\"Alice\",\"age\":25}";

        // JsonReader can be constructed directly from a JSON string
        JsonReader reader = new JsonReader(json);

        // Convert the JSON to a Person object using the toJava(Type, Object) method.
        // The second argument (root) is not used when the JsonReader is already
        // instantiated with the JSON source, so we pass null.
        Object result = reader.toJava(Person.class, null);

        // Verify that the conversion produced a Person instance with the expected values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(25, person.age);
    }
}
