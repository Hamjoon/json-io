package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_toJavaObjects_3_SDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // default constructor required by JsonReader
        public Person() {}
    }

    /** Subclass that exposes the protected toJavaObjects method */
    private static class TestReader extends JsonReader {
        // JsonReader does not have a no‑arg constructor, so we invoke one of the available constructors.
        public TestReader() {
            super(new ReadOptions());   // use the constructor that takes only ReadOptions
        }

        public <T> T toJavaObjectsPublic(JsonObject rootObj, Class<T> root) {
            return super.toJavaObjects(rootObj, root);
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Build a JsonObject that mimics the structure produced by JsonReader when parsing a Person
        JsonObject root = new JsonObject();
        root.put("@type", Person.class.getName()); // type metadata required by JsonReader
        root.put("name", "Alice");
        root.put("age", 30);

        // Use the exposed method to convert the JsonObject back to a Person instance
        TestReader reader = new TestReader();
        Person result = reader.toJavaObjectsPublic(root, Person.class);

        // Verify that the conversion succeeded and fields are correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
