package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SDTest {

    /**
     * Simple node class that can form a cyclic graph.
     */
    public static class Node {
        public String name;
        public Node next;

        public Node(String name) {
            this.name = name;
        }
    }

    /**
     * Subclass of JsonWriter that exposes the protected getObjVisited() method.
     */
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter() {
            super(new ByteArrayOutputStream()); // JsonWriter has no no‑arg constructor
        }

        public Map<Object, Long> exposeObjVisited() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Build a cyclic object graph: a -> b -> a
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a;

        // Serialize the graph using the testable writer
        TestableJsonWriter writer = new TestableJsonWriter();
        writer.write(a); // the result is not needed for this test

        // Retrieve the internal visited‑objects map
        Map<Object, Long> visited = writer.exposeObjVisited();

        // The map should contain exactly the two distinct Node instances
        assertNotNull("Visited map should not be null", visited);
        assertEquals("Visited map should contain exactly two entries", 2, visited.size());
        assertTrue("Visited map should contain node 'a'", visited.containsKey(a));
        assertTrue("Visited map should contain node 'b'", visited.containsKey(b));

        // The values are the unique IDs assigned during serialization; they should be positive longs
        Long idA = visited.get(a);
        Long idB = visited.get(b);
        assertNotNull("ID for node a should not be null", idA);
        assertNotNull("ID for node b should not be null", idB);
        assertTrue("ID for node a should be positive", idA > 0);
        assertTrue("ID for node b should be positive", idB > 0);
        // IDs must be distinct
        assertNotEquals("IDs for distinct objects must differ", idA, idB);
    }
}
