package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SBTest {

    /**
     * Simple POJO that can reference itself to create a cycle.
     */
    public static class Node {
        public Node next;
    }

    /**
     * Subclass of JsonWriter that exposes the protected getObjVisited() method.
     */
    private static class ExposedJsonWriter extends JsonWriter {
        public ExposedJsonWriter(ByteArrayOutputStream out) {
            super(out);
        }

        public Map<Object, Long> exposedGetObjVisited() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange: create a self‑referencing object to force JsonWriter to track visited objects.
        Node node = new Node();
        node.next = node; // creates a cycle

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ExposedJsonWriter writer = new ExposedJsonWriter(baos);

        // Act: write the object. This will populate the internal objVisited map.
        writer.write(node);

        // Retrieve the visited map via the exposed method.
        Map<Object, Long> visited = writer.exposedGetObjVisited();

        // Assert: the map should contain exactly one entry (the node itself).
        assertNotNull("Visited map should not be null", visited);
        assertEquals("Visited map should contain exactly one entry", 1, visited.size());

        // The key should be the original node instance.
        assertTrue("Visited map should contain the node instance as a key", visited.containsKey(node));

        // The stored value should be a non‑null Long (the internal object id).
        Long id = visited.get(node);
        assertNotNull("The id associated with the node should not be null", id);
        assertTrue("The id should be a positive number", id > 0);
    }
}
