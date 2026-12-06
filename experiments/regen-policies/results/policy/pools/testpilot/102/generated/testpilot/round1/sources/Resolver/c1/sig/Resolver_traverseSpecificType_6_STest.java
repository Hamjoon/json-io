package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.junit.Assert.*;

public class Resolver_traverseSpecificType_6_STest {

    @Test
    public void testTraverseSpecificType() throws Exception {
        // Prepare a JsonObject that represents a UUID value as it would appear in the JSON stream.
        JsonObject jsonUuid = new JsonObject();
        jsonUuid.type = "java.util.UUID";
        jsonUuid.value = "123e4567-e89b-12d3-a456-426655440000";

        // Prepare a JsonObject with an unknown type – the resolver should leave it untouched.
        JsonObject jsonUnknown = new JsonObject();
        jsonUnknown.type = "com.example.Unknown";
        jsonUnknown.value = "someString";

        // Resolver instance (uses the default constructor – it does not need any external state for this test).
        Resolver resolver = new Resolver();

        // Access the protected method via reflection.
        Method traverseSpecificType = Resolver.class.getDeclaredMethod("traverseSpecificType", JsonObject.class);
        traverseSpecificType.setAccessible(true);

        // Invoke for the known UUID type.
        traverseSpecificType.invoke(resolver, jsonUuid);

        // After traversal the JsonObject's value should be a real UUID instance.
        assertTrue("Value should be converted to UUID", jsonUuid.value instanceof UUID);
        assertEquals("UUID value should match the original string",
                UUID.fromString("123e4567-e89b-12d3-a456-426655440000"),
                jsonUuid.value);

        // Invoke for the unknown type – the value must remain unchanged.
        traverseSpecificType.invoke(resolver, jsonUnknown);
        assertTrue("Value for unknown type must stay as original String",
                jsonUnknown.value instanceof String);
        assertEquals("Original string must be preserved for unknown type",
                "someString", jsonUnknown.value);
    }
}
