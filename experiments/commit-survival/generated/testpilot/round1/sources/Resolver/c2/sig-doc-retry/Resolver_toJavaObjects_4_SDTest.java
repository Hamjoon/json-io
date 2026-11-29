package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

public class Resolver_toJavaObjects_4_SDTest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for json‑io deserialization
        public Person() { }

        // Convenience constructor for readability (not used by the test)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into a JsonObject (the map‑based representation used by Resolver)
        JsonObject jsonObject = JsonReader.readJsonObject(new StringReader(json));

        // Use Resolver to convert the JsonObject back into a typed Person instance
        Person person = Resolver.toJavaObjects(jsonObject, Person.class);

        // Verify that the fields were correctly populated
        assertNotNull("Resolver returned null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
