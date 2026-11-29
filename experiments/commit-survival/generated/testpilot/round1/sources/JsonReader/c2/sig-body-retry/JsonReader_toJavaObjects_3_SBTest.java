package com.cedarsoftware.io;

import org.junit.Test;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonReader_toJavaObjects_3_SBTest {

    /**
     * Simple stand‑in for the internal JsonReaderResolver.  It records how many times
     * {@code cleanup()} is called and returns a predefined value from {@code toJavaObjects(...)}.
     */
    private static class DummyResolver {
        private final Object toReturn;
        private int cleanupCalls = 0;

        DummyResolver(Object toReturn) {
            this.toReturn = toReturn;
        }

        @SuppressWarnings("unchecked")
        public <T> T toJavaObjects(JsonObject json, Class<T> clazz) {
            // In the real resolver this would convert the JsonObject to a Java object.
            // For the test we simply return the pre‑configured value.
            return (T) toReturn;
        }

        public void cleanup() {
            cleanupCalls++;
        }

        public int getCleanupCalls() {
            return cleanupCalls;
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // JsonReader does not have a no‑arg constructor; use the constructor that
        // accepts a ReadOptions instance (the default options are fine for the test).
        JsonReader reader = new JsonReader(new ReadOptions());

        // Mock (actually stub) the JsonObject that will be passed as the root.
        JsonObject rootObj = new JsonObject();

        // Prepare a dummy resolver that will return a known value and record cleanup calls.
        String expected = "resolvedValue";
        DummyResolver dummyResolver = new DummyResolver(expected);

        // Inject the dummy resolver into the JsonReader instance via reflection.
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, dummyResolver);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        // Invoke the protected method using reflection.
        Method toJavaObjects = JsonReader.class.getDeclaredMethod(
                "toJavaObjects", JsonObject.class, Class.class);
        toJavaObjects.setAccessible(true);
        Object actual = toJavaObjects.invoke(reader, rootObj, String.class);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify the returned value is the one supplied by the dummy resolver.
        assertEquals(expected, actual);

        // Verify that cleanup() was called exactly once.
        assertEquals(1, dummyResolver.getCleanupCalls());
    }
}
