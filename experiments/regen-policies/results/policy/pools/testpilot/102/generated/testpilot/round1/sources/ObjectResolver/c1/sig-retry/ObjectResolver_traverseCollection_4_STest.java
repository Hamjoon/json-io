package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a {@link JsonObject} that represents a Java {@code ArrayList} with two integer
 * elements, invokes the method via reflection, and verifies that {@code resolveObject}
 * is called for each element and that the resulting collection is stored in the
 * {@link JsonObject} under the key {@code "value"}.
 */
public class ObjectResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the collaborators required by ObjectResolver's constructor
        // -----------------------------------------------------------------
        ReadOptions readOptions   = Mockito.mock(ReadOptions.class);
        ReferenceTracker tracker  = Mockito.mock(ReferenceTracker.class);
        Converter converter        = Mockito.mock(Converter.class);

        // Create a spy so we can verify calls to the protected resolveObject method
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, tracker, converter));

        // Stub resolveObject to simply return the "value" field of the JsonObject.
        // This mimics the normal behaviour for primitive wrapper types.
        Mockito.doAnswer(invocation -> {
            JsonObject arg = invocation.getArgument(0);
            return arg.get("value");
        }).when(resolver).resolveObject(Mockito.any(JsonObject.class));

        // ---------------------------------------------------------------
        // Build JsonObject representation of an ArrayList<Integer> with two elements
        // ---------------------------------------------------------------
        JsonObject element1 = new JsonObject();
        element1.put("type", "java.lang.Integer");
        element1.put("value", 1);

        JsonObject element2 = new JsonObject();
        element2.put("type", "java.lang.Integer");
        element2.put("value", 2);

        List<JsonObject> values = new ArrayList<>();
        values.add(element1);
        values.add(element2);

        JsonObject collectionJson = new JsonObject();
        collectionJson.put("type", "java.util.ArrayList");
        collectionJson.put("values", values);

        // ---------------------------------------------------------------
        // Invoke the protected method via reflection
        // ---------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, collectionJson);

        // ---------------------------------------------------------------
        // Verify that resolveObject was called exactly twice – once for each element
        // ---------------------------------------------------------------
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        Mockito.verify(resolver, Mockito.times(2)).resolveObject(captor.capture());

        List<JsonObject> captured = captor.getAllValues();
        assertTrue("First element should be resolved", captured.contains(element1));
        assertTrue("Second element should be resolved", captured.contains(element2));

        // ---------------------------------------------------------------
        // After traversal, the JsonObject should contain the resolved collection under "value"
        // ---------------------------------------------------------------
        Object resolved = collectionJson.get("value");
        assertTrue("Resolved object should be a List", resolved instanceof List);
        List<?> resolvedList = (List<?>) resolved;
        assertEquals("List should contain two elements", 2, resolvedList.size());
        assertEquals("First element should be Integer 1", 1, resolvedList.get(0));
        assertEquals("Second element should be Integer 2", 2, resolvedList.get(1));
    }
}
