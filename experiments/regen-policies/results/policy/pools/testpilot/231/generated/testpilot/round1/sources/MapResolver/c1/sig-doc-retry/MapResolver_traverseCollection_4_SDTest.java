package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class MapResolver_traverseCollection_4_SDTest {

    /**
     * Tests that {@code MapResolver#traverseCollection(JsonObject)} correctly
     * converts a {@link JsonObject} that represents a JSON array into a Java
     * {@link Collection} containing the same elements.
     *
     * The test creates a {@code JsonObject} whose internal {@code array}
     * field is a {@link List} of three integers.  It then invokes the protected
     * {@code traverseCollection} method via reflection on a concrete
     * {@code MapResolver} instance.  After the call, the private {@code collection}
     * field of the resolver is inspected (again via reflection) and asserted
     * to contain the three integers in the same order.
     */
    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a JsonObject that mimics a JSON array [1,2,3]
        // --------------------------------------------------------------------
        JsonObject jsonArray = new JsonObject();

        // JsonObject stores the raw array in a private field named "array".
        // Use reflection to inject our test data.
        Field arrayField = JsonObject.class.getDeclaredField("array");
        arrayField.setAccessible(true);
        List<Integer> sourceList = List.of(1, 2, 3);
        arrayField.set(jsonArray, sourceList);

        // --------------------------------------------------------------------
        // 2. Create a concrete MapResolver instance.
        //    MapResolver is abstract, so we subclass it only to expose a public
        //    wrapper around the protected method.
        // --------------------------------------------------------------------
        class TestResolver extends MapResolver {
            // The MapResolver constructor requires three arguments.
            // For the purpose of this unit test we can safely pass nulls
            // because the method under test does not use them.
            public TestResolver() {
                super(null, null, null);
            }

            // expose the protected method for testing
            public void invokeTraverseCollection(JsonObject obj) {
                super.traverseCollection(obj);
            }
        }

        TestResolver resolver = new TestResolver();

        // --------------------------------------------------------------------
        // 3. Invoke the protected method.
        // --------------------------------------------------------------------
        resolver.invokeTraverseCollection(jsonArray);

        // --------------------------------------------------------------------
        // 4. Retrieve the internal collection that the resolver built.
        //    The field is named "collection" in the actual implementation.
        // --------------------------------------------------------------------
        Field collField = MapResolver.class.getDeclaredField("collection");
        collField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Integer> resultCollection = (Collection<Integer>) collField.get(resolver);

        // --------------------------------------------------------------------
        // 5. Verify that the collection matches the source data.
        // --------------------------------------------------------------------
        assertNotNull("Resulting collection should not be null", resultCollection);
        assertEquals("Resulting collection should contain exactly three elements",
                sourceList.size(), resultCollection.size());
        assertTrue("Resulting collection should contain all source elements",
                resultCollection.containsAll(sourceList));

        // Preserve order check (if the implementation uses a List)
        if (resultCollection instanceof List) {
            assertEquals("Elements should be in the same order",
                    sourceList, resultCollection);
        }
    }
}
