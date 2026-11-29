package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code JsonReader#toJavaObjects(JsonObject, Class<T>)} method.
 */
public class JsonReader_toJavaObjects_3_STest {

    // Simple POJO used for conversion testing
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Build a JsonObject that mimics the JSON: {"name":"Bob","age":25}
        JsonObject json = new JsonObject();
        json.put("name", "Bob");
        json.put("age", 25);

        // Create a JsonReader instance using a constructor that is actually available.
        // The ReadOptions instance can be the default one; no InputStream is needed for this test.
        JsonReader reader = new JsonReader(new ReadOptions());

        // Use reflection to make the protected method accessible
        Method toJavaObjects = JsonReader.class.getDeclaredMethod(
                "toJavaObjects", JsonObject.class, Class.class);
        toJavaObjects.setAccessible(true);

        // Invoke the method and obtain the resulting Person instance
        Person result = (Person) toJavaObjects.invoke(reader, json, Person.class);

        // Verify that the conversion succeeded
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Bob", result.name);
        assertEquals(25, result.age);
    }
}
