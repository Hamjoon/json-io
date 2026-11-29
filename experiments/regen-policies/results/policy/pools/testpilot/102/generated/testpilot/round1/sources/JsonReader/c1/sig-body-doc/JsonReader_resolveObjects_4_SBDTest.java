package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonReader_resolveObjects_4_SBDTest {

    /**
     * Tests that {@link JsonReader#resolveObjects(JsonObject, Type)} delegates to the {@link JsonResolver},
     * returns the resolver's value, and performs cleanup when the reader is the root.
     */
    @Test
    public void testResolveObjects() {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that will be passed as the root.
        JsonObject rootObj = mock(JsonObject.class);
        // Simulate a missing @type annotation – getType() returns null.
        when(rootObj.getType()).thenReturn(null);

        // Mock the resolver that performs the actual conversion.
        JsonResolver resolver = mock(JsonResolver.class);
        // The resolver should return a known sentinel value.
        String expected = "resolved-value";
        when(resolver.toJavaObjects(rootObj, Object.class)).thenReturn(expected);

        // Mock the read options – we don't want the stream‑close logic to interfere.
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(false);

        // Create a concrete JsonReader that exposes the protected method.
        TestJsonReader reader = new TestJsonReader(resolver, readOptions, true);

        // ----- Act -----------------------------------------------------------
        // Call the method under test with a null rootType to trigger type inference.
        Object actual = reader.callResolveObjects(rootObj, null);

        // ----- Assert --------------------------------------------------------
        // The value returned must be exactly what the resolver supplied.
        assertEquals("Resolver's return value should be propagated", expected, actual);

        // Verify that the resolver was asked to convert the correct arguments.
        verify(resolver, times(1)).toJavaObjects(rootObj, Object.class);

        // Because the reader is the root, cleanup() must be invoked exactly once.
        verify(resolver, times(1)).cleanup();

        // Ensure no unexpected interactions.
        verifyNoMoreInteractions(resolver, readOptions, rootObj);
    }

    /**
     * Minimal concrete subclass that makes the protected {@code resolveObjects}
     * method accessible for testing and allows injection of the required collaborators.
     */
    private static class TestJsonReader extends JsonReader {
        // The fields in JsonReader are protected in the source snippet, so we can assign them directly.
        TestJsonReader(JsonResolver resolver, ReadOptions readOptions, boolean isRoot) {
            this.resolver = resolver;
            this.readOptions = readOptions;
            this.isRoot = isRoot;
        }

        /**
         * Public wrapper that forwards to the protected implementation.
         */
        @SuppressWarnings("unchecked")
        public <T> T callResolveObjects(JsonObject rootObj, Type rootType) {
            return super.resolveObjects(rootObj, rootType);
        }
    }
}
