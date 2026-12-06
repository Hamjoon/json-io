package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link MapResolver}.
 * The test uses reflection to invoke the method and verifies that a JsonObject representing
 * a collection is correctly materialised into a concrete Java {@link List}.
 */
public class MapResolver_traverseCollection_4_SBDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // Arrange: create a JsonObject that represents an ArrayList with three simple items.
        JsonObject json = new JsonObject();
        json.setType(ArrayList.class);                     // the target collection type
        json.setItems(new Object[] { "alpha", 42L, Boolean.TRUE }); // items to be deserialized
        // Ensure the JsonObject is not marked as finished before traversal.
        assertFalse("JsonObject should not be finished initially", json.isFinished());

        // Act: invoke the protected traverseCollection method via reflection.
        // MapResolver requires three constructor arguments: ReadOptions, ReferenceTracker, and Converter.
        // Use their default constructors (or nulls if defaults are not available) to create a resolver.
        ReadOptions readOptions = new ReadOptions();          // default read options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // default reference tracker
        Converter converter = new Converter();                // default converter

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // Assert: the JsonObject must now be marked as finished.
        assertTrue("JsonObject should be marked finished after traversal", json.isFinished());

        // The target should be a List containing the three items in order.
        Object target = json.getTarget();
        assertNotNull("Target collection should not be null", target);
        assertTrue("Target should be a List", target instanceof List);
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) target;

        assertEquals("List size should match number of items", 3, list.size());
        assertEquals("First element should be the original String", "alpha", list.get(0));
        assertEquals("Second element should be the original Long", Long.valueOf(42L), list.get(1));
        assertEquals("Third element should be the original Boolean", Boolean.TRUE, list.get(2));
    }
}
