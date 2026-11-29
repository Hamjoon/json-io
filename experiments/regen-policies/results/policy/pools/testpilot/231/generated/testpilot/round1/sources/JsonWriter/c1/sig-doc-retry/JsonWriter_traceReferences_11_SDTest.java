package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SDTest {

    /**
     * Verify that {@code JsonWriter#traceReferences(Object)} correctly records objects that are
     * referenced more than once in the internal {@code objsReferenced} map.
     */
    @Test
    public void testTraceReferences() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a simple object graph with a duplicated reference
        // -----------------------------------------------------------------
        Object shared = new Object();                     // the object that will be referenced twice
        Object[] root = new Object[]{shared, shared};      // root array contains the same instance twice

        // -----------------------------------------------------------------
        // Act – invoke the protected traceReferences method via reflection
        // -----------------------------------------------------------------
        // JsonWriter does not have a no‑arg constructor; use a dummy OutputStream.
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // make the protected method accessible
        java.lang.reflect.Method traceMethod = JsonWriter.class
                .getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, root);

        // -----------------------------------------------------------------
        // Assert – inspect the internal maps that traceReferences populates
        // -----------------------------------------------------------------
        // objVisited – all objects that were visited during the walk
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objVisited = (Map<Object, Integer>) visitedField.get(writer);
        assertNotNull("objVisited map should be created", objVisited);
        // The root array and the shared object must both be present
        assertTrue("Root array should be recorded as visited", objVisited.containsKey(root));
        assertTrue("Shared object should be recorded as visited", objVisited.containsKey(shared));

        // objsReferenced – objects that were encountered more than once
        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objsReferenced = (Map<Object, Integer>) referencedField.get(writer);
        assertNotNull("objsReferenced map should be created", objsReferenced);
        // The shared object is referenced twice, therefore it must appear in objsReferenced
        assertTrue("Shared object should be recorded as referenced", objsReferenced.containsKey(shared));
        // The count stored is the number of extra references (implementation detail);
        // we only need to guarantee it is at least 1.
        Integer count = objsReferenced.get(shared);
        assertNotNull("Reference count for shared object should not be null", count);
        assertTrue("Reference count for shared object should be >= 1", count >= 1);
    }
}
