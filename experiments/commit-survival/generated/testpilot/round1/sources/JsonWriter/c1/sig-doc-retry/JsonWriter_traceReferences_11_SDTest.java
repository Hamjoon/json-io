package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SDTest {

    /** Simple node class to create cycles and shared references */
    private static class Node {
        Node next;
        Node(Node n) { this.next = n; }
    }

    /** Subclass that exposes the protected traceReferences method */
    private static class TestWriter extends JsonWriter {
        public TestWriter() {
            super(new ByteArrayOutputStream());
        }

        public void trace(Object root) {
            super.traceReferences(root);
        }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Build a graph:
        // nodeA -> nodeB -> nodeA (cycle)
        // nodeC also points to nodeA (shared reference)
        Node nodeA = new Node(null);
        Node nodeB = new Node(nodeA);
        nodeA.next = nodeB;               // complete the cycle
        Node nodeC = new Node(nodeA);    // shared reference to nodeA

        TestWriter writer = new TestWriter();

        // Invoke the protected method via the public wrapper
        writer.trace(nodeC); // root is nodeC, which references nodeA (shared) and then the cycle

        // Access the internal maps that traceReferences populates
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objVisited = (Map<Object, Integer>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objsReferenced = (Map<Object, Integer>) referencedField.get(writer);

        // Verify that all three distinct objects were visited
        assertEquals("All three distinct nodes should be visited", 3, objVisited.size());

        // nodeA is referenced more than once (root via nodeC and via nodeB)
        assertTrue("nodeA should be in objsReferenced", objsReferenced.containsKey(nodeA));
        assertTrue("nodeA reference count should be > 1", objsReferenced.get(nodeA) > 1);

        // nodeB and nodeC are each referenced only once
        assertFalse("nodeB should not be in objsReferenced", objsReferenced.containsKey(nodeB));
        assertFalse("nodeC should not be in objsReferenced", objsReferenced.containsKey(nodeC));
    }
}
