package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;   // kept as requested in the header
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SDTest {

    /** Simple DTO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by Json‑io
        public Person() {}
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // JSON that includes the @type hint so Json‑io knows which class to instantiate.
        String json = "{\"@type\":\"" + Person.class.getName() + "\",\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON but ask JsonReader to give us a JsonObject (Map‑of‑Maps) instead of a fully
        // materialised Java object.
        ReadOptions options = ReadOptions.builder()
                                         .returnAsJsonObjects()
                                         .build();

        JsonReader reader = new JsonReader(json, options);
        Object parsed = reader.readObject();

        assertTrue("Parsed root should be a JsonObject", parsed instanceof JsonObject);
        JsonObject rootObj = (JsonObject) parsed;

        // Obtain the internal Resolver that performs the conversion.
        Resolver resolver = reader.getResolver();

        // Convert the JsonObject back to a concrete Java instance.
        Person result = resolver.toJavaObjects(rootObj, Person.class);

        // Verify that the conversion succeeded and the fields were populated correctly.
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
