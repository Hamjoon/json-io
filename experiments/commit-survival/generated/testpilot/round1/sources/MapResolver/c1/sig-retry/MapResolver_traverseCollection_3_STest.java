package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link MapResolver}.
 * The test invokes the method via reflection on a {@link JsonObject} that contains a simple
 * collection and verifies that the collection is left unchanged (i.e., the method does not
 * corrupt or remove the data). This also ensures that the method can be called without
 * throwing unexpected exceptions for a normal collection payload.
 */
public class MapResolver_traverseCollection_3_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // Arrange: create a JsonObject with a simple List collection.
        JsonObject json = new JsonObject();
        List<Integer> originalList = Arrays.asList(1, 2, 3);
        json.put("myList", originalList);

        // Act: invoke the protected traverseCollection method via reflection.
        // MapResolver requires three constructor arguments; for this test they can be null
        // because traverseCollection only works with the supplied JsonObject.
        MapResolver resolver = new MapResolver((ReadOptions) null, (ReferenceTracker) null, (Converter) null);
        Method traverseMethod = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverseMethod.setAccessible(true);
        traverseMethod.invoke(resolver, json);

        // Assert: the collection stored under "myList" is unchanged.
        Object after = json.get("myList");
        assertNotNull("The collection should still be present after traversal", after);
        assertTrue("The stored object should be a List", after instanceof List);
        @SuppressWarnings("unchecked")
        List<Integer> afterList = (List<Integer>) after;
        assertEquals("The list contents should remain unchanged", originalList, afterList);
    }
}
