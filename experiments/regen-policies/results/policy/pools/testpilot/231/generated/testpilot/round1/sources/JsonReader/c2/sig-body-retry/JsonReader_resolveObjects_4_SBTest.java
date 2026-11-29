package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_resolveObjects_4_SBTest {

    /**
     * Subclass that exposes the protected {@code resolveObjects} method for testing.
     * It supplies a dummy {@link ReadOptions} to satisfy the superclass constructor.
     */
    private static class TestJsonReader extends JsonReader {
        // JsonReader does not have a no‑arg constructor, so we invoke one of the
        // existing constructors (the one that accepts a ReadOptions) with a null.
        @SuppressWarnings("unused")
        TestJsonReader() {
            super((ReadOptions) null);
        }

        @SuppressWarnings("unchecked")
        public <T> T invokeResolve(JsonObject rootObj, Type rootType) {
            return super.resolveObjects(rootObj, rootType);
        }
    }

    @Test
    public void testResolveObjects() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that will be passed to resolveObjects
        JsonObject mockRoot = Mockito.mock(JsonObject.class);
        // When getType() is called on the mock, return null to trigger default handling
        Mockito.when(mockRoot.getType()).thenReturn(null);

        // Mock the Resolver that JsonReader uses internally
        @SuppressWarnings("unchecked")
        Resolver mockResolver = Mockito.mock(Resolver.class);
        // The resolver should return a known value when toJavaObjects is invoked
        String expectedResult = "resolved-value";
        Mockito.when(mockResolver.toJavaObjects(Mockito.eq(mockRoot), Mockito.any(Type.class)))
               .thenReturn(expectedResult);
        // No need to stub cleanup(); we only verify that it is called

        // Mock the ReadOptions – we set isCloseStream() to false so the stream‑close path is not exercised
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(mockReadOptions.isCloseStream()).thenReturn(false);

        // Create the test instance of JsonReader
        TestJsonReader reader = new TestJsonReader();

        // Use reflection to inject the mocked fields into the JsonReader instance
        // (the fields are private in the real implementation)
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        Field readOptionsField = JsonReader.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(reader, mockReadOptions);

        // Force the reader to treat this call as the root call so cleanup() is expected
        Field isRootField = JsonReader.class.getDeclaredField("isRoot");
        isRootField.setAccessible(true);
        isRootField.setBoolean(reader, true);

        // ----- Act -----------------------------------------------------------
        // Call the method under test with a null rootType to trigger default type handling
        Object actualResult = reader.invokeResolve(mockRoot, null);

        // ----- Assert ---------------------------------------------------------
        // Verify that the value returned by resolveObjects is exactly what the resolver supplied
        assertEquals("The resolved object should be returned unchanged", expectedResult, actualResult);

        // Verify that the resolver's cleanup method was invoked exactly once (root cleanup)
        Mockito.verify(mockResolver, Mockito.times(1)).cleanup();

        // Verify that toJavaObjects was called with the correct arguments
        Mockito.verify(mockResolver, Mockito.times(1))
               .toJavaObjects(Mockito.eq(mockRoot), Mockito.eq(Object.class));
    }
}
