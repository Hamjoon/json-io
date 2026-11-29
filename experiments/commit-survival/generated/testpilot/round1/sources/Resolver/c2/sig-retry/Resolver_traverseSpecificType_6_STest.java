package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class Resolver_traverseSpecificType_6_STest {

    @Test
    public void testTraverseSpecificType() throws Exception {
        // Arrange: create a JsonObject that pretends to represent an ArrayList instance
        JsonObject json = new JsonObject();
        // Use the literal "$type" key – the constant is not publicly visible in JsonReader
        json.put("$type", "java.util.ArrayList");

        // Act: invoke the package‑private method that resolves the specific type.
        // Resolver is abstract, so we create an anonymous concrete subclass.
        Resolver resolver = new Resolver() { };
        // The method traverseSpecificType is package‑private, so we can call it directly.
        resolver.traverseSpecificType(json);

        // Assert: the internal 'type' field of JsonObject must now hold the resolved Class object
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object resolved = typeField.get(json);

        assertNotNull("Resolver should have set the type field", resolved);
        assertTrue("Resolved type should be a Class instance", resolved instanceof Class);
        assertEquals("Resolver should resolve to java.util.ArrayList", ArrayList.class, resolved);
    }
}
