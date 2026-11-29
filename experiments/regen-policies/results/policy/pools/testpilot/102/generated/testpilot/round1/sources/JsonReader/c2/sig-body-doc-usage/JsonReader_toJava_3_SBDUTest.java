package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link JsonReader#toJava(Type, Object)}.
 */
public class JsonReader_toJava_3_SBDUTest {

    /**
     * Verifies that when the root object is a {@code JsonObject},
     * {@code JsonReader} delegates to {@code handleObjectRoot},
     * then (when {@code isReturningJavaObjects()} is {@code true})
     * it extracts the {@code target} field from the returned {@code JsonObject}
     * and returns that target.
     */
    @Test
    public void testToJava() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // 1. Mock the ReadOptions to say we want Java objects back.
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        when(mockReadOptions.isReturningJavaObjects()).thenReturn(true);

        // 2. Mock the Resolver to return the mocked ReadOptions.
        Resolver mockResolver = mock(Resolver.class);
        when(mockResolver.getReadOptions()).thenReturn(mockReadOptions);

        // 3. Create a real JsonReader and spy it so we can stub internal helpers.
        JsonReader realReader = new JsonReader();
        JsonReader readerSpy = Mockito.spy(realReader);

        // 4. Inject the mocked Resolver into the spy (the field is package‑private).
        java.lang.reflect.Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(readerSpy, mockResolver);

        // 5. Stub the helper methods used by toJava().
        //    a) The root is not an array.
        doReturn(false).when(readerSpy).isRootArray(any());

        //    b) The root is a JsonObject – we let the real instanceof check pass.
        //    c) handleObjectRoot should return a JsonObject whose 'target' field is set.
        JsonObject returnedJsonObject = new JsonObject();
        returnedJsonObject.target = "EXPECTED_TARGET";

        doReturn(returnedJsonObject).when(readerSpy).handleObjectRoot(any(Type.class), any(JsonObject.class));

        // 6. Prepare a dummy JsonObject to act as the input root.
        JsonObject inputRoot = new JsonObject(); // content is irrelevant for this test.

        // ----- act -------------------------------------------------------------

        Object result = readerSpy.toJava(String.class, inputRoot);

        // ----- assert ----------------------------------------------------------

        // The result should be the target we placed inside the JsonObject returned
        // from handleObjectRoot, because isReturningJavaObjects() is true.
        assertEquals("EXPECTED_TARGET", result);

        // Verify that the conversion path for primitives was NOT taken.
        verify(readerSpy, never()).convertIfNeeded(any(Type.class), any());

        // Verify that handleObjectRoot was called exactly once with the expected arguments.
        verify(readerSpy, times(1)).handleObjectRoot(eq(String.class), eq(inputRoot));
    }

    // -------------------------------------------------------------------------
    // Minimal stub of the library's JsonObject class – only the 'target' field
    // is required for the test. The real library provides this class; we declare
    // it here only to make the test compile when the library is not on the
    // class‑path.
    // -------------------------------------------------------------------------
    public static class JsonObject {
        public Object target;
    }

    // -------------------------------------------------------------------------
    // Minimal stubs for the library's Resolver and ReadOptions interfaces.
    // They are declared only to allow the test to compile without the full
    // library. In a real environment the actual classes would be used.
    // -------------------------------------------------------------------------
    public interface Resolver {
        ReadOptions getReadOptions();
    }

    public interface ReadOptions {
        boolean isReturningJavaObjects();
    }
}
