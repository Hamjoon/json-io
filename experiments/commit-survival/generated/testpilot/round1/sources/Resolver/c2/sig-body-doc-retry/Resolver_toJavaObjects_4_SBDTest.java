package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SBDTest {

    /** Simple POJO used for the deserialization test. */
    public static class Person {
        public String name;
        public int age;

        // default constructor required by the resolver
        public Person() { }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Obtain a concrete Resolver instance.  The library provides a static
        // factory method that returns the default implementation.
        Resolver resolver = Resolver.getResolver();

        // 1. Verify that a null JsonObject yields null (guard clause).
        assertNull("Resolver should return null when the JsonObject argument is null",
                resolver.toJavaObjects(null, Object.class));

        // 2. Build a JSON string that represents a Person instance.
        //    The @type entry tells json‑io which concrete class to instantiate.
        String json = "{\"@type\":\"" + Person.class.getName() + "\",\"name\":\"Alice\",\"age\":30}";

        // 3. Parse the JSON into a JsonObject (the intermediate representation used by Resolver).
        JsonObject root = JsonReader.readJsonObject(new StringReader(json));

        // 4. Convert the JsonObject back into a typed Java object.
        Person result = resolver.toJavaObjects(root, Person.class);

        // 5. Verify that the object was correctly instantiated and populated.
        assertNotNull("Resolver should produce a non‑null Person instance", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
