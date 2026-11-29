package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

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

    /** Subclass that makes {@code traceReferences} visible for testing and
     *  provides access to the internal maps via reflection. */
    static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; it requires an OutputStream.
            // A ByteArrayOutputStream is sufficient for the test – we never actually
            // write anything to it.
            super(new ByteArrayOutputStream());
        }

        /** Delegates to the protected method under test. */
        void publicTraceReferences(Object root) {
            super.traceReferences(root);
        }

        /** Retrieves the private {@code objVisited} map via reflection. */
        @SuppressWarnings("unchecked")
        Map<Object, Long> getVisited() {
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("objVisited");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Retrieves the private {@code objsReferenced} map via reflection. */
        @SuppressWarnings("unchecked")
        Map<Object, Long> getReferenced() {
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("objsReferenced");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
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

        // Access the internal maps.
        Map<Object, Long> visited = writer.getVisited();
        Map<Object, Long> referenced = writer.getReferenced();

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
