package com.cedarsoftware.io;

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

        // 3. Create a real JsonReader using the mocked Resolver and spy it
        //    so we can stub internal helpers.
        JsonReader realReader = new JsonReader(mockResolver);
        JsonReader readerSpy = Mockito.spy(realReader);

        // 4. Stub the helper method handleObjectRoot to return a JsonObject whose
        //    'target' field is set.
        JsonObject returnedJsonObject = new JsonObject();
        returnedJsonObject.target = "EXPECTED_TARGET";

        doReturn(returnedJsonObject)
                .when(readerSpy)
                .handleObjectRoot(any(Type.class), any(JsonObject.class));

        // 5. Prepare a dummy JsonObject to act as the input root.
        JsonObject inputRoot = new JsonObject(); // content is irrelevant for this test.

        // ----- act -------------------------------------------------------------

        Object result = readerSpy.toJava(String.class, inputRoot);

        // ----- assert ----------------------------------------------------------

        // The result should be the target we placed inside the JsonObject returned
        // from handleObjectRoot, because isReturningJavaObjects() is true.
        assertEquals("EXPECTED_TARGET", result);

        // Verify that handleObjectRoot was called exactly once with the expected arguments.
        verify(readerSpy, times(1)).handleObjectRoot(eq(String.class), eq(inputRoot));
    }
}
