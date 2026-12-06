package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;

/**
 * Tests the {@link Resolver#toJavaObjects(JsonObject, Type)} method.
 */
public class Resolver_toJavaObjects_4_SDTest {

    /** Simple DTO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for reflection‑based instantiation
        public Person() {}
    }

    @Test
    public void testToJavaObjects() {
        // JSON that matches the Person DTO
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON as a JsonObject (Map‑of‑Maps) rather than a concrete Java object
        ReadOptions options = ReadOptions.builder()
                                         .returnAsJsonObjects()
                                         .build();
        Object parsed = JsonReader.read(json, options);
        assertTrue("Parsed result should be a JsonObject (Map)", parsed instanceof JsonObject);
        JsonObject jsonObject = (JsonObject) parsed;

        // Resolve the JsonObject back into a concrete Person instance
        Resolver resolver = new Resolver();
        Person result = resolver.toJavaObjects(jsonObject, Person.class);

        // Verify that the fields were correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
