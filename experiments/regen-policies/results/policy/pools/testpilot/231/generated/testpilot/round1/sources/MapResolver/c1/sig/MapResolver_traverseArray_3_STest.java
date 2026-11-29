package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the protected {@code MapResolver.traverseArray(JsonObject)} method.
 * The test uses a concrete subclass that exposes the method publicly and a Mockito
 * mock of {@code JsonObject} to verify the expected interaction.
 */
public class MapResolver_traverseArray_3_STest {

    /**
     * Simple concrete subclass that makes the protected {@code traverseArray}
     * method accessible for testing.
     */
    private static class TestableMapResolver extends MapResolver {
        public void callTraverseArray(JsonObject jsonObj) {
            // invoke the protected method from the superclass
            super.traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() {
        // Arrange ------------------------------------------------------------
        // Create a mock JsonObject that pretends to represent a JSON array.
        JsonObject mockJson = Mockito.mock(JsonObject.class);

        // The implementation of traverseArray is expected to call getArray()
        // (or a similarly named method) on the JsonObject.  We stub it to
        // return an empty list to keep the test simple.
        List<JsonObject> emptyList = new ArrayList<>();
        Mockito.when(mockJson.getArray()).thenReturn(emptyList);

        TestableMapResolver resolver = new TestableMapResolver();

        // Act ----------------------------------------------------------------
        // Invoke the method under test.  Any exception would cause the test to fail.
        resolver.callTraverseArray(mockJson);

        // Assert -------------------------------------------------------------
        // Verify that the JsonObject's getArray() method was indeed consulted.
        Mockito.verify(mockJson, Mockito.atLeastOnce()).getArray();

        // Additionally, ensure that the resolver's internal state (the
        // 'objects' map defined in MapResolver) remains non‑null after the call.
        // This is a lightweight sanity check that the method completed without
        // corrupting the resolver.
        assertThat("Resolver's internal objects map should not be null after traversal",
                resolver.getObjects(), notNullValue());
    }
}
