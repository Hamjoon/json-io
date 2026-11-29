package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 */
public class ObjectResolver_traverseArray_5_STest {

    /**
     * Sub‑class that exposes the protected {@code traverseArray} method as a public one.
     */
    private static class TestResolver extends ObjectResolver {
        TestResolver(JsonReader reader, JsonObject root) {
            super(reader, root);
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
        JsonObject arrayObj = new JsonObject();
        // JsonObject uses integer constants for the type; TYPE_ARRAY = 2, TYPE_PRIMITIVE = 0
        // (these constants are public in the JsonObject class)
        arrayObj.type = JsonObject.TYPE_ARRAY;

        List<JsonObject> elements = new ArrayList<>(3);
        for (int i = 1; i <= 3; i++) {
            JsonObject elem = new JsonObject();
            elem.type = JsonObject.TYPE_PRIMITIVE;
            elem.value = i;               // primitive value (Integer)
            elements.add(elem);
        }
        arrayObj.list = elements;          // the list of array elements

        // ------------------------------------------------------------
        // Create a resolver and invoke the protected method via the subclass
        // ------------------------------------------------------------
        TestResolver resolver = new TestResolver(null, arrayObj);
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
        assertArrayEquals("Array contents should match the JSON values", new Object[]{1, 2, 3}, createdArray);
    }
}
