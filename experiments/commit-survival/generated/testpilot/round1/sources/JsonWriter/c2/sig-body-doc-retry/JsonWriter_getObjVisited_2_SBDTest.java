package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.util.Map;

/**
 * Tests for the protected {@code JsonWriter#getObjVisited()} method.
 */
public class JsonWriter_getObjVisited_2_SBDTest {

    /**
     * Simple node class that can reference another node – used to create a cyclic graph.
     */
    public static class Node {
        public Node next;
        public Node() {}
    }

    /**
     * Sub‑class of {@link JsonWriter} that exposes the protected {@code getObjVisited()}
     * method as a public one for testing purposes.
     */
    private static class TestJsonWriter extends JsonWriter {
        public TestJsonWriter(ByteArrayOutputStream out) {
            super(out);
        }

        /** Exposes the protected map of visited objects. */
        public Map<Object, Long> getVisitedMap() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Build a cyclic object graph: a -> b -> a
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;

        // Serialize the graph
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestJsonWriter writer = new TestJsonWriter(baos);
        writer.write(a);               // JsonWriter writes the object graph

        // Retrieve the internal visited‑objects map *before* the writer is closed.
        // Closing the writer clears the internal state, which caused the original test to see an empty map.
        Map<Object, Long> visited = writer.getVisitedMap();

        // Ensure all data is flushed but do not clear the internal state.
        writer.flush();

        // The map must contain exactly the two distinct node instances
        assertEquals("Visited map should contain exactly two entries", 2, visited.size());
        assertTrue("Visited map should contain node a", visited.containsKey(a));
        assertTrue("Visited map should contain node b", visited.containsKey(b));

        // The IDs assigned to each object must be positive Long values
        Long idA = visited.get(a);
        Long idB = visited.get(b);
        assertNotNull("ID for node a must not be null", idA);
        assertNotNull("ID for node b must not be null", idB);
        assertThat("ID for node a should be > 0", idA, Matchers.greaterThan(0L));
        assertThat("ID for node b should be > 0", idB, Matchers.greaterThan(0L));

        // IDs must be distinct (different objects get different IDs)
        assertNotEquals("IDs for a and b must be different", idA, idB);

        // Finally close the writer.
        writer.close();
    }
}
