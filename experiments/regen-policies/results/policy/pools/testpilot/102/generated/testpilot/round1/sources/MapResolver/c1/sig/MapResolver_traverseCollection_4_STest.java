package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class MapResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // Arrange: create a fresh MapResolver and an empty JsonObject.
        // JsonObject has a public no‑arg constructor in the library.
        JsonObject json = new JsonObject();

        MapResolver resolver = new MapResolver();

        // Use reflection to make the protected method accessible.
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);

        // Act: invoke the method. It should complete without throwing any exception.
        traverse.invoke(resolver, json);

        // Assert: after traversal of an empty JsonObject the resolver should still be in a
        // consistent state.  The internal map that holds resolved objects is called
        // "objects" in the current implementation – we verify that it is empty.
        // (If the field name changes the test will fail, which is appropriate for a
        //  structural regression test.)
        java.lang.reflect.Field objectsField = MapResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<?,?> objectsMap = (java.util.Map<?,?>) objectsField.get(resolver);
        assertTrue("Resolver's internal objects map should be empty after traversing an empty JsonObject",
                objectsMap.isEmpty());
    }
}
