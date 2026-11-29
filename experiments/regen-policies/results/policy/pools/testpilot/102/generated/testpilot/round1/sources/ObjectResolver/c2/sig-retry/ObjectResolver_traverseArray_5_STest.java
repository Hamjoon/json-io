package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 */
public class ObjectResolver_traverseArray_5_STest {

    /**
     * Sub‑class that exposes the protected {@code traverseArray} method as a public one.
     */
    private static class TestResolver extends ObjectResolver {
        /**
         * Creates a resolver that uses the supplied {@link JsonObject} as the root.
         *
         * @param root the JsonObject that represents the JSON structure to be traversed
         */
        TestResolver(JsonObject root) {
            // The current ObjectResolver constructor requires three arguments:
            //   ReadOptions, ReferenceTracker and Converter.
            // We can safely use the default instances of each.
            super(new ReadOptions(), new ReferenceTracker(), new Converter());

            // The root field is protected in ObjectResolver, so we can assign it directly.
            this.root = root;
        }

        /** Calls the protected method in the superclass. */
        void publicTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() throws Exception {
        // ------------------------------------------------------------
        // Build a JsonObject that represents the JSON array [1,2,3]
        // ------------------------------------------------------------
        // The easiest way is to let JsonReader parse the JSON text.
        JsonReader jsonReader = new JsonReader("[1,2,3]");
        JsonObject arrayObj = jsonReader.readObject();   // this is a JsonObject of type ARRAY

        // ------------------------------------------------------------
        // Create a resolver and invoke the protected method via the subclass
        // ------------------------------------------------------------
        TestResolver resolver = new TestResolver(arrayObj);
        resolver.publicTraverseArray(arrayObj);

        // ------------------------------------------------------------
        // Verify that the resolver now contains a single Object[] with the three integers
        // ------------------------------------------------------------
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> objects = (List<Object>) objectsField.get(resolver);

        assertEquals("Resolver should have exactly one created object (the array)", 1, objects.size());

        Object created = objects.get(0);
        assertTrue("Created object should be an array", created instanceof Object[]);

        Object[] createdArray = (Object[]) created;
        assertArrayEquals("Array contents should match the JSON values",
                new Object[]{1, 2, 3},
                createdArray);
    }
}
