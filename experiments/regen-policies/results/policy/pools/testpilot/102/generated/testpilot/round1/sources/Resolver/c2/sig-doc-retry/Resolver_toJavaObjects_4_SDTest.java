package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;   // kept as requested in the header
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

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

        // Configure the reader to return JsonObject instances (Map‑of‑Maps) instead of fully
        // materialised Java objects.
        ReadOptions options = new ReadOptions();
        // In the version of json‑io used for the test the field is public; set it directly.
        options.returnAsJsonObjects = true;

        // JsonReader expects an InputStream, so wrap the JSON string.
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        JsonReader reader = new JsonReader(bais, options);

        // Read the root as a JsonObject.
        Object parsed = reader.readObject(JsonObject.class);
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
