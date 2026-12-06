package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.lang.reflect.Type;

public class Resolver_toJavaObjects_4_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // default constructor required by the resolver
        public Person() {}
    }

    @Test
    public void testToJavaObjects() {
        // Build a JSON string that includes the @type metadata so the resolver knows which class to instantiate
        String json = "{\"@type\":\"" + Person.class.getName() + "\",\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into the internal JsonObject representation used by the resolver
        JsonObject jsonObj = (JsonObject) JsonReader.readJsonObject(new StringReader(json));

        // Resolve the JsonObject back into a concrete Java object.
        // JsonReader is a concrete subclass of Resolver, so we can use it.
        Resolver resolver = new JsonReader();
        Type targetType = Person.class;
        Person result = (Person) resolver.toJavaObjects(jsonObj, targetType);

        // Verify that the resulting object is correctly populated
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
