package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 * The method is expected to delegate to {@code traverseCollection(JsonObject)}.
 */
public class MapResolver_traverseArray_4_SBTest {

    /**
     * A concrete subclass that exposes {@code traverseArray} and records the argument
     * passed to {@code traverseCollection}.
     */
    private static class TestMapResolver extends MapResolver {
        JsonObject capturedJsonObject = null;

        /** Construct the superclass with mock dependencies. */
        TestMapResolver() {
            super(
                Mockito.mock(ReadOptions.class),
                Mockito.mock(ReferenceTracker.class),
                Mockito.mock(Converter.class)
            );
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // Record the argument so the test can verify it.
            capturedJsonObject = jsonObj;
        }

        /** Expose the protected method for testing. */
        public void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() {
        // Arrange: create a mock JsonObject and the test resolver.
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        TestMapResolver resolver = new TestMapResolver();

        // Act: invoke the method under test.
        resolver.callTraverseArray(mockJson);

        // Assert: traverseCollection should have been called with the same JsonObject.
        assertSame(
            "traverseCollection should receive the exact JsonObject passed to traverseArray",
            mockJson,
            resolver.capturedJsonObject
        );
    }
}
