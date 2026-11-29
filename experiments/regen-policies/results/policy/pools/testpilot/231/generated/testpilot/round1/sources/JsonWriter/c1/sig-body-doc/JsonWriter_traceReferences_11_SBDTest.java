package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for the protected {@code JsonWriter#traceReferences(Object)} method.
 */
public class JsonWriter_traceReferences_11_SBDTest {

    /** Simple node class to create a cyclic object graph. */
    static class Node {
        Node next;
        Node(Node next) { this.next = next; }
        Node() {}
    }

    /** Subclass that makes {@code traceReferences} visible for testing. */
    static class TestableJsonWriter extends JsonWriter {
        void publicTraceReferences(Object root) {
            // The method under test is protected, so we simply delegate.
            super.traceReferences(root);
        }
    }

    @Test
    public void testTraceReferences() {
        // Build a two‑node cycle: node1 -> node2 -> node1
        Node node1 = new Node();
        Node node2 = new Node();
        node1.next = node2;
        node2.next = node1;

        // Create the writer and invoke the method under test.
        TestableJsonWriter writer = new TestableJsonWriter();
        writer.publicTraceReferences(node1);

        // The writer keeps two maps: objVisited (all visited objects) and
        // objsReferenced (objects that were seen more than once).
        Map<Object, Long> visited = writer.objVisited;
        Map<Object, Long> referenced = writer.objsReferenced;

        // Both nodes must have been visited.
        assertTrue("node1 should be in visited map", visited.containsKey(node1));
        assertTrue("node2 should be in visited map", visited.containsKey(node2));

        // Only the node that was encountered a second time (node1) should be
        // placed in the referenced map.
        assertEquals("Only one object should be referenced", 1, referenced.size());
        assertTrue("node1 should be in referenced map", referenced.containsKey(node1));
        assertFalse("node2 should NOT be in referenced map", referenced.containsKey(node2));

        // The ID stored for the referenced object must be a positive number
        // (the writer starts counting from 1).  We do not rely on the exact
        // value, only that it is > 0.
        Long refId = referenced.get(node1);
        assertNotNull("Reference ID for node1 must not be null", refId);
        assertTrue("Reference ID should be positive", refId > 0);
    }
}
