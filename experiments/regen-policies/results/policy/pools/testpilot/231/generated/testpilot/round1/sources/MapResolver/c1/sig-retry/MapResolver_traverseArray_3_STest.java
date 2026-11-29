package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the protected {@code MapResolver.traverseArray(JsonObject)} method.
 * The test uses a concrete subclass that exposes the method publicly and a Mockito
 * mock of {@code JsonObject} to verify that the method can be invoked without
 * throwing an exception and that the resolver's internal state remains intact.
 */
public class MapResolver_traverseArray_3_STest {

    /**
     * Simple concrete subclass that makes the protected {@code traverseArray}
     * method accessible for testing.
     */
    private static class TestableMapResolver extends MapResolver {
        public TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        public void callTraverseArray(JsonObject jsonObj) {
            // invoke the protected method from the superclass
            super.traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the three constructor dependencies of MapResolver.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Create a mock JsonObject.  We give it a generic Answer that returns an
        // empty List for any method that returns a List – this covers the
        // getArray()/getList() call that traverseArray is expected to make.
        JsonObject mockJson = Mockito.mock(JsonObject.class, invocation -> {
            Class<?> ret = invocation.getMethod().getReturnType();
            if (List.class.isAssignableFrom(ret)) {
                return new ArrayList<>();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        TestableMapResolver resolver =
                new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        // Invoke the method under test.  Any exception will cause the test to fail.
        resolver.callTraverseArray(mockJson);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the resolver's internal 'objects' map (a protected field)
        // is still non‑null after traversal.
        Field objectsField = MapResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        Object objects = objectsField.get(resolver);
        assertNotNull("Resolver's internal objects map should not be null after traversal", objects);
    }
}
