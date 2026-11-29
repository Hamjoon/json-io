package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by the resolver
        public Person() { }
    }

    @Test
    public void testCreateJavaFromJson() {
        // Build a JSON string that contains the fully‑qualified type name
        String json = "{"
                + "\"@type\":\"" + Person.class.getName() + "\","
                + "\"name\":\"Bob\","
                + "\"age\":25"
                + "}";

        // Parse the JSON into the intermediate representation used by the resolver
        Object root = JsonReader.jsonToJava(json);

        // Resolve the intermediate representation into a concrete Java object
        Resolver resolver = new Resolver();
        Object result = resolver.createJavaFromJson(root);

        // Verify that the result is a Person instance with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Bob", p.name);
        assertEquals(25, p.age);
    }
}
