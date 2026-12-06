package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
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
        // JsonReader.TYPE is the constant for the "$type" key used by json‑io
        json.put(JsonReader.TYPE, "java.util.ArrayList");

        // Act: invoke the package‑private method that resolves the specific type
        Resolver resolver = new Resolver();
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
