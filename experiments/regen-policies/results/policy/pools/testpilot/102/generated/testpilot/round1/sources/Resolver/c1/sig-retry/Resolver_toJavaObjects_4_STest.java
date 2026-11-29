package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_STest {

    // Simple POJO used for the test
    public static class Person {
        public int id;
        public String name;
        public List<String> tags;
    }

    @Test
    public void testToJavaObjects() {
        // JSON representation of a Person (no @type needed because we supply the target type)
        String json = "{\"id\":42,\"name\":\"Alice\",\"tags\":[\"alpha\",\"beta\"]}";

        // Parse the JSON into a JsonObject (the internal representation used by Resolver)
        JsonReader jsonReader = new JsonReader();
        JsonObject rootObj = jsonReader.readJsonObject(json);

        // Resolve the JsonObject into a concrete Java object of type Person
        // JsonReader is a concrete implementation of Resolver, so we can use it directly.
        Type targetType = Person.class;
        Person result = jsonReader.toJavaObjects(rootObj, targetType);

        // Verify that the resulting object is correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Incorrect id value", 42, result.id);
        assertEquals("Incorrect name value", "Alice", result.name);
        assertNotNull("Tags list should not be null", result.tags);
        assertEquals("Incorrect number of tags", 2, result.tags.size());
        assertEquals("First tag mismatch", "alpha", result.tags.get(0));
        assertEquals("Second tag mismatch", "beta", result.tags.get(1));
    }
}
