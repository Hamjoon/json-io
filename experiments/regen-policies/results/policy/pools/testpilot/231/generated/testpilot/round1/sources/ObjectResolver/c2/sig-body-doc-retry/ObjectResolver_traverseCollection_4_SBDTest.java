package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test verifies that simple (non‑reference) items are added to the target collection
 * exactly as they appear in the {@code JsonObject} items array.
 */
public class ObjectResolver_traverseCollection_4_SBDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create the required collaborators for ObjectResolver.
        ReadOptions readOptions = new ReadOptions();          // default read options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // tracks object references
        Converter converter = new Converter();                // handles type conversion

        // Create a resolver instance using the public constructor.
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Prepare a JsonObject that represents a List with three simple items.
        JsonObject json = new JsonObject();
        List<Object> target = new ArrayList<>();
        json.setTarget(target);                                 // the collection that will be filled
        json.setItems(new Object[] { "hello", 42, null });      // items to traverse
        json.setType(java.util.List.class);                    // raw type – element type defaults to Object

        // ----- Act -----------------------------------------------------------
        // Invoke the protected method via reflection.
        Method traverse = ObjectResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // ----- Assert ---------------------------------------------------------
        // The target list should now contain the three items in order.
        assertEquals("The collection should contain three elements", 3, target.size());
        assertEquals("First element should be the string \"hello\"", "hello", target.get(0));
        assertEquals("Second element should be the integer 42", 42, target.get(1));
        assertNull("Third element should be null", target.get(2));
    }
}
