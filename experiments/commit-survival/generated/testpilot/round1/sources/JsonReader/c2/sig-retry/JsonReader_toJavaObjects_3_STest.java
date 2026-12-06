package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected JsonReader#toJavaObjects(JsonObject, Class<T>) method.
 */
public class JsonReader_toJavaObjects_3_STest {

    /** Simple POJO used for deserialization testing. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonReader to instantiate the object.
        public Person() { }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Build a JsonObject that mimics the JSON: {"name":"John","age":30}
        JsonObject root = new JsonObject();
        root.put("name", "John");
        root.put("age", 30);

        // Create a JsonReader instance using a constructor that is available.
        JsonReader reader = new JsonReader(new ReadOptions());

        // Use reflection to make the protected method accessible
        Method toJavaObjects = JsonReader.class.getDeclaredMethod(
                "toJavaObjects", JsonObject.class, Class.class);
        toJavaObjects.setAccessible(true);

        // Invoke the method, requesting a Person instance
        Person result = (Person) toJavaObjects.invoke(reader, root, Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("John", result.name);
        assertEquals(30, result.age);
    }
}
