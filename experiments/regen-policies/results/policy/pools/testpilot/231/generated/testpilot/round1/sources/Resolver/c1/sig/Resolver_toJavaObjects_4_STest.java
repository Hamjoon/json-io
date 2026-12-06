package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_STest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJavaObjects() {
        // JSON that matches the Person POJO structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into a JsonObject that the Resolver expects
        JsonObject rootObj = JsonReader.readJsonObject(json);

        // Perform the conversion
        Resolver resolver = new Resolver();
        Person result = resolver.toJavaObjects(rootObj, Person.class);

        // Verify the conversion produced a correctly populated object
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name field should be mapped", "Alice", result.name);
        assertEquals("Age field should be mapped", 30, result.age);
    }
}
