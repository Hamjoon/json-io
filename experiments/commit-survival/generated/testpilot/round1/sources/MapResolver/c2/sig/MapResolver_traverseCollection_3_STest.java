package com.cedarsoftware.io;

// com.cedarsoftware.io.MapResolver
// protected void traverseCollection(final JsonObject jsonObj)

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link MapResolver}.
 * The test creates a mock {@link MapResolver} that calls real methods (so the protected
 * method can be exercised without needing a concrete constructor) and invokes the
 * method via reflection. The JSON object contains a simple collection; after traversal
 * the object should remain unchanged and no exception should be thrown.
 */
public class MapResolver_traverseCollection_3_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a JsonObject that holds a simple collection.
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        List<Integer> numbers = Arrays.asList(1, 2, 3);
        json.put("numbers", numbers);   // the key/value pair the resolver will see

        // ------------------------------------------------------------
        // Create a mock MapResolver that will invoke real (non‑static) methods.
        // The constructor of MapResolver is not needed for this test, so we
        // use CALLS_REAL_METHODS to avoid executing any constructor logic.
        // ------------------------------------------------------------
        MapResolver resolver = Mockito.mock(MapResolver.class, Mockito.CALLS_REAL_METHODS);

        // ------------------------------------------------------------
        // Use reflection to make the protected method accessible.
        // ------------------------------------------------------------
        Method traverseCollection = MapResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverseCollection.setAccessible(true);

        // ------------------------------------------------------------
        // Act – invoke the method and verify that no exception is thrown.
        // ------------------------------------------------------------
        try {
            traverseCollection.invoke(resolver, json);
        } catch (Exception e) {
            fail("traverseCollection threw an unexpected exception: " + e);
        }

        // ------------------------------------------------------------
        // Assert – the JsonObject should still contain the original list.
        // ------------------------------------------------------------
        assertThat("The collection stored in the JsonObject must remain unchanged",
                json.get("numbers"), Matchers.equalTo(numbers));
    }
}
