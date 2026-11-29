package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Type;
import java.io.InputStream;

/**
 * Tests for the protected {@code JsonReader#resolveObjects(JsonObject, Type)} method.
 */
public class JsonReader_resolveObjects_4_SBDTest {

    /**
     * Subclass that makes the protected {@code resolveObjects} method accessible
     * and allows injection of the otherwise‑private fields via reflection.
     */
    public static class TestJsonReader extends JsonReader {
        /**
         * Creates a {@code TestJsonReader} and injects the required internal fields.
         *
         * @param resolver    the {@link Resolver} to delegate to
         * @param readOptions the {@link ReadOptions} instance used by the reader
         * @param isRoot      whether this call is the root deserialization (triggers cleanup)
         */
        TestJsonReader(Resolver resolver, ReadOptions readOptions, boolean isRoot) {
            // Call a super‑constructor that exists; we pass {@code null} because we will
            // overwrite the fields we need via reflection.
            super((ReadOptions) null);
            try {
                java.lang.reflect.Field resolverField = JsonReader.class.getDeclaredField("resolver");
                resolverField.setAccessible(true);
                resolverField.set(this, resolver);

                java.lang.reflect.Field readOptionsField = JsonReader.class.getDeclaredField("readOptions");
                readOptionsField.setAccessible(true);
                readOptionsField.set(this, readOptions);

                java.lang.reflect.Field isRootField = JsonReader.class.getDeclaredField("isRoot");
                isRootField.setAccessible(true);
                isRootField.set(this, isRoot);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @SuppressWarnings("unchecked")
        public <T> T callResolveObjects(JsonObject rootObj, Type rootType) {
            return super.resolveObjects(rootObj, rootType);
        }
    }

    @Test
    public void testResolveObjects() {
        // Arrange – mock the JsonObject that will be the root of deserialization
        JsonObject rootObj = Mockito.mock(JsonObject.class);
        Mockito.when(rootObj.getType()).thenReturn(String.class); // @type present

        // Arrange – mock the Resolver that JsonReader delegates to
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.toJavaObjects(rootObj, String.class)).thenReturn("resolved-value");

        // Arrange – mock the ReadOptions (close‑stream flag not relevant for this path)
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(readOptions.isCloseStream()).thenReturn(false);

        // Create the testable JsonReader instance, marking it as the root call so cleanup occurs
        TestJsonReader reader = new TestJsonReader(resolver, readOptions, true);

        // Act – invoke the protected method via the public wrapper, passing null for rootType
        Object result = reader.callResolveObjects(rootObj, null);

        // Assert – the value returned by the resolver is propagated unchanged
        assertEquals("resolved-value", result);

        // Verify – resolver was called with the inferred type (String.class)
        Mockito.verify(resolver, Mockito.times(1))
                .toJavaObjects(rootObj, String.class);

        // Verify – cleanup was performed because this was the root deserialization
        Mockito.verify(resolver, Mockito.times(1)).cleanup();
    }
}
