package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // Arrange: create a fresh MapResolver with its required collaborators and an empty JsonObject.
        // JsonObject has a public no‑arg constructor in the library.
        JsonObject json = new JsonObject();

        // The MapResolver constructor now requires three arguments.
        ReadOptions readOptions = new ReadOptions();          // default read options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // default reference tracker
        Converter converter = new Converter();                // default converter

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Use reflection to make the protected method accessible.
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);

        // Act: invoke the method. It should complete without throwing any exception.
        traverse.invoke(resolver, json);

        // Assert: after traversal of an empty JsonObject the resolver should still be in a
        // consistent state. The internal map that holds resolved objects is called
        // "objects" in the current implementation – we verify that it is empty.
        // (If the field name changes the test will fail, which is appropriate for a
        //  structural regression test.)
        java.lang.reflect.Field objectsField = MapResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> objectsMap = (Map<?, ?>) objectsField.get(resolver);
        assertTrue("Resolver's internal objects map should be empty after traversing an empty JsonObject",
                objectsMap.isEmpty());
    }
}
