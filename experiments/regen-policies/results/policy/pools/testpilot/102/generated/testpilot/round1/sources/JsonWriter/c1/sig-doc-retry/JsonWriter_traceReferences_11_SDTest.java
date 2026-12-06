package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SDTest {

    /**
     * Verify that {@code JsonWriter#traceReferences(Object)} correctly records objects that are
     * referenced more than once in the internal {@code objsReferenced} map.
     *
     * The test builds a simple object graph where the same child object appears twice in an
     * array (the root). After invoking the protected {@code traceReferences} method via reflection,
     * the test inspects the private fields {@code objVisited} and {@code objsReferenced} to ensure
     * that:
     * <ul>
     *   <li>The root array and the child object are both present in {@code objVisited}.</li>
     *   <li>The child object is present in {@code objsReferenced}, indicating it was seen more than once.</li>
     * </ul>
     */
    @Test
    public void testTraceReferences() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // a simple bean to be used as the shared child object
        class SimpleBean {
            // no fields needed; identity is sufficient
        }

        SimpleBean child = new SimpleBean();

        // root object: an array that contains the same child twice
        Object[] root = new Object[]{child, child};

        // JsonWriter needs an OutputStream; a ByteArrayOutputStream is sufficient for the test
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // ----- act -------------------------------------------------------------
        // invoke the protected traceReferences method via reflection
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, root);

        // ----- assert ----------------------------------------------------------
        // obtain the private maps that traceReferences populates
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objVisited = (Map<Object, Integer>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objsReferenced = (Map<Object, Integer>) referencedField.get(writer);

        // The root array must have been visited
        assertTrue("Root array should be recorded as visited", objVisited.containsKey(root));

        // The child object must have been visited
        assertTrue("Child object should be recorded as visited", objVisited.containsKey(child));

        // Because the child appears twice, it must be recorded as referenced
        assertTrue("Child object should be recorded as referenced (multiple occurrences)",
                objsReferenced.containsKey(child));

        // Optional sanity check: the reference count for the child should be at least 1
        Integer refCount = objsReferenced.get(child);
        assertNotNull("Reference count for child should not be null", refCount);
        assertTrue("Reference count for child should be >= 1", refCount >= 1);
    }
}
