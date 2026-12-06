package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SDTest {

    /** Simple node class used only for the test – it must be a static nested class so that the
     *  JsonWriter can access it via reflection without needing a public constructor. */
    public static class Node {
        public Node next;
        public Node(String name) { this.name = name; }
        public final String name;
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Build an object graph:
        // a -> b -> a (cycle) and c -> a (extra reference)
        Node a = new Node("a");
        Node b = new Node("b");
        Node c = new Node("c");
        a.next = b;
        b.next = a;   // creates a cycle
        c.next = a;   // a is referenced a second time from a different root

        // JsonWriter has a protected traceReferences method.  We invoke it via reflection.
        // Use a ByteArrayOutputStream because JsonWriter requires an OutputStream.
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // ----------------------------------------------------------------------
        // 1. Invoke the protected method
        // ----------------------------------------------------------------------
        java.lang.reflect.Method traceMethod = JsonWriter.class
                .getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, a);   // start tracing from node a

        // ----------------------------------------------------------------------
        // 2. Pull out the internal maps that the method populates
        // ----------------------------------------------------------------------
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> visited = (Map<Object, Integer>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> referenced = (Map<Object, Integer>) referencedField.get(writer);

        // ----------------------------------------------------------------------
        // 3. Verify the maps contain the expected data
        // ----------------------------------------------------------------------
        // The graph contains three distinct Node instances (a, b, c)
        assertEquals("All three nodes should be visited", 3, visited.size());

        // Node 'a' is referenced twice (once from b.next and once from c.next)
        // JsonWriter records objects that are referenced more than once in objsReferenced.
        assertTrue("Node 'a' should be in the referenced map", referenced.containsKey(a));

        // Nodes 'b' and 'c' are each referenced only once, so they must NOT appear in objsReferenced.
        assertFalse("Node 'b' should not be in the referenced map", referenced.containsKey(b));
        assertFalse("Node 'c' should not be in the referenced map", referenced.containsKey(c));

        // The value stored for a referenced object is the reference count (>=2)
        Integer aCount = referenced.get(a);
        assertNotNull("Reference count for 'a' must be non‑null", aCount);
        assertTrue("Reference count for 'a' must be at least 2", aCount >= 2);
    }
}
