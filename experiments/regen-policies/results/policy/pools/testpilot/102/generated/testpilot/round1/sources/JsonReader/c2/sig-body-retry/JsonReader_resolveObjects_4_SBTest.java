package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code JsonReader#resolveObjects(JsonObject, Type)} method.
 * The test creates a concrete subclass that exposes the method, injects mocked
 * collaborators and verifies the expected behavior when {@code rootType} is {@code null}.
 */
public class JsonReader_resolveObjects_4_SBTest {

    /**
     * Concrete subclass exposing the protected {@code resolveObjects} method.
     */
    static class TestableJsonReader extends JsonReader {
        // JsonReader has no no‑arg constructor, so we invoke a constructor that
        // accepts a {@code ReadOptions} (we pass {@code null} because we will
        // inject the real mock later via reflection).
        TestableJsonReader() {
            super((ReadOptions) null);
        }

        // expose the protected method
        @SuppressWarnings("unchecked")
        public <T> T callResolveObjects(JsonObject rootObj, Type rootType) {
            return super.resolveObjects(rootObj, rootType);
        }
    }

    @Test
    public void testResolveObjects() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that will be passed to resolveObjects
        JsonObject mockJsonObject = Mockito.mock(JsonObject.class);
        // When getType() is called, return String.class (simulating a typed JSON object)
        Mockito.when(mockJsonObject.getType()).thenReturn(String.class);

        // Mock the resolver that JsonReader uses internally
        Resolver mockResolver = Mockito.mock(Resolver.class);
        // The resolver should return a specific value when invoked
        String expectedValue = "resolved-string";
        Mockito.when(mockResolver.toJavaObjects(mockJsonObject, String.class))
               .thenReturn(expectedValue);

        // Mock the read options (not used in this happy‑path test but required for field injection)
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(mockReadOptions.isCloseStream()).thenReturn(false);

        // Create the testable reader and inject the mocks via reflection
        TestableJsonReader reader = new TestableJsonReader();

        // resolver field
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        // readOptions field
        Field readOptionsField = JsonReader.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(reader, mockReadOptions);

        // isRoot field – set to true to verify cleanup is called
        Field isRootField = JsonReader.class.getDeclaredField("isRoot");
        isRootField.setAccessible(true);
        isRootField.setBoolean(reader, true);

        // ----- Act -----------------------------------------------------------
        // Call resolveObjects with a null rootType – the method should pick up the type from the JsonObject
        Object actual = reader.callResolveObjects(mockJsonObject, null);

        // ----- Assert --------------------------------------------------------
        // The value returned must be exactly what the resolver supplied
        assertThat(actual, is((Object) expectedValue));

        // Verify that the resolver was called with the correct arguments
        Mockito.verify(mockResolver, Mockito.times(1))
               .toJavaObjects(mockJsonObject, String.class);

        // Verify that cleanup() was invoked because isRoot == true
        Mockito.verify(mockResolver, Mockito.times(1)).cleanup();

        // Ensure no unexpected interactions
        Mockito.verifyNoMoreInteractions(mockResolver, mockReadOptions, mockJsonObject);
    }
}
