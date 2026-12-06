package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.junit.Assert.*;

public class Resolver_traverseSpecificType_6_STest {

    /**
     * A minimal concrete implementation of the abstract {@link Resolver} class.
     * The only abstract method {@code resolveClass} is implemented by delegating to
     * {@link Class#forName(String)} which is sufficient for the purpose of this test.
     */
    private static final class SimpleResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) throws ClassNotFoundException {
            return Class.forName(className);
        }
    }

    @Test
    public void testTraverseSpecificType() throws Exception {
        // -------------------------------------------------
        // 1️⃣  Prepare a JsonObject that represents a UUID.
        // -------------------------------------------------
        JsonObject jsonUuid = new JsonObject();
        // The `type` field is a java.lang.reflect.Type, not a String.
        jsonUuid.type = UUID.class;
        // The raw JSON value is a String that should be converted to a UUID.
        jsonUuid.value = "123e4567-e89b-12d3-a456-426655440000";

        // -------------------------------------------------
        // 2️⃣  Prepare a JsonObject with an unknown type.
        // -------------------------------------------------
        JsonObject jsonUnknown = new JsonObject();
        // Use a type that Resolver does not handle specially (e.g., Object.class).
        jsonUnknown.type = Object.class;
        jsonUnknown.value = "someString";

        // -------------------------------------------------
        // 3️⃣  Create a concrete Resolver instance.
        // -------------------------------------------------
        Resolver resolver = new SimpleResolver();

        // -------------------------------------------------
        // 4️⃣  Access the protected method via reflection.
        // -------------------------------------------------
        Method traverseSpecificType = Resolver.class
                .getDeclaredMethod("traverseSpecificType", JsonObject.class);
        traverseSpecificType.setAccessible(true);

        // -------------------------------------------------
        // 5️⃣  Invoke for the known UUID type.
        // -------------------------------------------------
        traverseSpecificType.invoke(resolver, jsonUuid);

        // After traversal the JsonObject's value should be a real UUID instance.
        assertTrue("Value should be converted to UUID", jsonUuid.value instanceof UUID);
        assertEquals("UUID value should match the original string",
                UUID.fromString("123e4567-e89b-12d3-a456-426655440000"),
                jsonUuid.value);

        // -------------------------------------------------
        // 6️⃣  Invoke for the unknown type – the value must stay unchanged.
        // -------------------------------------------------
        traverseSpecificType.invoke(resolver, jsonUnknown);
        assertTrue("Value for unknown type must stay as original String",
                jsonUnknown.value instanceof String);
        assertEquals("Original string must be preserved for unknown type",
                "someString", jsonUnknown.value);
    }
}
