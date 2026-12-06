package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReaderResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code JsonReader#resolveObjects(JsonObject, Type)} method.
 * The test creates a concrete subclass of {@code JsonReader} that exposes the
 * protected method, injects mocked collaborators, and verifies that the
 * method returns the value supplied by the resolver and that the resolver's
 * {@code cleanup()} method is invoked when {@code isRoot} is {@code true}.
 */
public class JsonReader_resolveObjects_4_SBDTest {

    @Test
    public void testResolveObjects() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the collaborators used inside JsonReader
        JsonReaderResolver mockResolver = Mockito.mock(JsonReaderResolver.class);
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        JsonObject mockRoot = Mockito.mock(JsonObject.class);

        // The JsonObject has no @type annotation, so getType() returns null
        Mockito.when(mockRoot.getType()).thenReturn(null);
        // readOptions.isCloseStream() = false (no stream‑close handling needed)
        Mockito.when(mockReadOptions.isCloseStream()).thenReturn(false);
        // The resolver should return a known value when asked to convert the root object
        Mockito.when(mockResolver.toJavaObjects(mockRoot, Object.class)).thenReturn("converted-value");

        // Create a concrete JsonReader that simply forwards to the protected method
        JsonReader reader = new JsonReader(new ByteArrayInputStream(new byte[0])) {
            // expose the protected method for testing
            public Object callResolve(JsonObject root, Type type) {
                return resolveObjects(root, type);
            }
        };

        // Inject the mocks into the JsonReader instance via reflection
        setField(reader, "resolver", mockResolver);
        setField(reader, "readOptions", mockReadOptions);
        setField(reader, "isRoot", true);   // trigger cleanup in finally block

        // ----- Act -----------------------------------------------------------
        Object result = ((JsonReader) reader).callResolve(mockRoot, null);

        // ----- Assert ---------------------------------------------------------
        assertEquals("converted-value", result);
        // Verify that the resolver's cleanup() method was called exactly once
        Mockito.verify(mockResolver, Mockito.times(1)).cleanup();
    }

    /**
     * Utility to set a (possibly private/protected) field on an object via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the declared field
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
    }
}
