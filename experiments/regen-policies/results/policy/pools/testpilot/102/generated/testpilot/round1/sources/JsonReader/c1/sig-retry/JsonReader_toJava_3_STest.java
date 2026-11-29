package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;

/**
 * Tests the {@link JsonReader#toJava(Type, Object)} method.
 */
public class JsonReader_toJava_3_STest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJava() throws Exception {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Obtain a JsonReader for the JSON string using the factory method
        JsonReader reader = JsonReader.jsonReader(json);

        // Parse the JSON into the intermediate representation used by JsonReader
        Object root = reader.readObject();   // root is typically a Map<String,Object>

        // Convert the intermediate representation to a concrete Person object
        Type targetType = Person.class;
        Object result = reader.toJava(targetType, root);

        // Verify the conversion produced a Person with the expected state
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
