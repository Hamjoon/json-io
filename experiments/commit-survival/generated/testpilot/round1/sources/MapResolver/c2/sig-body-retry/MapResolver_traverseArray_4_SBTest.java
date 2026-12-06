package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 * The method simply delegates to {@code traverseCollection(JsonObject)}; this test
 * verifies that delegation occurs with the exact same {@link JsonObject} instance.
 */
public class MapResolver_traverseArray_4_SBTest {

    @Test
    public void testTraverseArray() {
        // Arrange: create a mock JsonObject and a resolver that records the argument
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        RecordingResolver resolver = new RecordingResolver();

        // Act: invoke the protected method (accessible because the test class is in the same package)
        resolver.traverseArray(mockJson);

        // Assert: the same JsonObject instance was passed to traverseCollection
        assertSame("traverseArray should delegate the same JsonObject to traverseCollection",
                mockJson, resolver.captured);
    }

    /**
     * Subclass of {@link MapResolver} that overrides {@code traverseCollection}
     * to capture the argument for verification.
     *
     * The superclass constructor requires {@code ReadOptions}, {@code ReferenceTracker},
     * and {@code Converter}. For the purpose of this test we provide Mockito mocks,
     * because the overridden {@code traverseCollection} does not depend on them.
     */
    static class RecordingResolver extends MapResolver {
        JsonObject captured = null;

        RecordingResolver() {
            super(Mockito.mock(ReadOptions.class),
                  Mockito.mock(ReferenceTracker.class),
                  Mockito.mock(Converter.class));
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // Capture the argument instead of performing the real traversal logic
            this.captured = jsonObj;
        }
    }
}
