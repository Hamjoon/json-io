package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SDTest {

    /** Simple POJO that can reference itself to force JsonWriter to record a visited object. */
    public static class Node {
        public Node next;
    }

    /** Subclass that exposes the protected getObjVisited() method for testing. */
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter(ByteArrayOutputStream out) {
            super(out);
        }

        /** Public wrapper around the protected method. */
        public Map<Object, Long> getVisitedMap() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Create a self‑referencing object graph.
        Node a = new Node();
        a.next = a;               // a points to itself

        // Initialise the writer with a ByteArrayOutputStream (no actual file I/O needed).
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableJsonWriter writer = new TestableJsonWriter(baos);

        // Perform the write – this should populate the internal visited map.
        writer.write(a);

        // Retrieve the visited map via the public wrapper.
        Map<Object, Long> visited = writer.getVisitedMap();

        // The map must contain exactly one entry (the self‑referencing node).
        assertNotNull("Visited map should not be null", visited);
        assertEquals("Visited map should contain exactly one entry", 1, visited.size());
        assertTrue("Visited map should contain the original node", visited.containsKey(a));
        assertNotNull("The visitation id for the node should not be null", visited.get(a));
    }
}
