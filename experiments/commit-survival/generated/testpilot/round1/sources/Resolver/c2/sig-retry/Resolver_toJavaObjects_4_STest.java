package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by Resolver
        public Person() {}
    }

    /**
     * The {@code Resolver} class in this library is abstract, so we create an
     * anonymous concrete implementation that simply returns {@code null} for the
     * {@code resolve} method.  The {@code toJavaObjects} implementation in the
     * abstract class performs the actual conversion using reflection, so the
     * concrete {@code resolve} implementation is never invoked for standard POJOs.
     */
    private static final Resolver RESOLVER = new Resolver() {
        @Override
        public Object resolve(JsonObject jsonObject, Class<?> type) {
            // No custom resolution required for this test – return null to let the
            // default conversion logic handle the mapping.
            return null;
        }
    };

    @Test
    public void testToJavaObjects() {
        // Build a JsonObject that mimics the JSON: {"name":"Alice","age":30,"extra":"ignored"}
        JsonObject root = new JsonObject();
        root.put("name", "Alice");
        root.put("age", 30);
        root.put("extra", "ignored"); // field not present in Person – should be ignored

        // Convert the JsonObject to a Person instance
        Person result = RESOLVER.toJavaObjects(root, Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
        // The extra field must not affect the conversion; there is no way to check it directly,
        // but the absence of an exception and correct values prove it was ignored.
    }
}
