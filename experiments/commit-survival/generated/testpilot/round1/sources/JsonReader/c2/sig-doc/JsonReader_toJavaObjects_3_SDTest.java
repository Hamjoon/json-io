package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonReader_toJavaObjects_3_SDTest {

    /** Simple POJO used for the conversion test */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() { }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Build a JsonObject that mimics the structure produced by JsonReader when parsing a Person
        JsonObject json = new JsonObject();
        json.put("name", "Ada Lovelace");
        json.put("age", 36);

        // Obtain the protected toJavaObjects method via reflection
        Method toJavaObjects = JsonReader.class.getDeclaredMethod(
                "toJavaObjects", JsonObject.class, Class.class);
        toJavaObjects.setAccessible(true);

        // Invoke the method on a fresh JsonReader instance
        JsonReader reader = new JsonReader();
        Person result = (Person) toJavaObjects.invoke(reader, json, Person.class);

        // Verify that the returned object is correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Ada Lovelace", result.name);
        assertEquals(36, result.age);
    }
}
