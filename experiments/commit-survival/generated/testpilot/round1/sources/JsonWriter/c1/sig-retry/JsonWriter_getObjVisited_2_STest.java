package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_STest {

    /**
     * Subclass that makes the protected {@code getObjVisited()} method public for testing.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(OutputStream out) {
            super(out);
        }

        /** expose the protected method */
        public Map<Object, Long> getObjVisitedPublic() {
            return super.getObjVisited();
        }
    }

    /** Simple class that can reference itself to create a cycle. */
    private static class Node {
        Node next;
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange – an OutputStream to capture output and a JsonWriter instance.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestJsonWriter writer = new TestJsonWriter(out);

        // Before any write the visited map should be empty.
        Map<Object, Long> before = writer.getObjVisitedPublic();
        assertTrue("Visited map should be empty before writing", before.isEmpty());

        // Create an object graph with a self‑reference (cycle).
        Node n = new Node();
        n.next = n;   // self‑reference creates a cycle.

        // Act – write the object graph.
        writer.write(n);
        writer.flush();

        // Assert – after writing the map must contain the root object (and possibly the same object again).
        Map<Object, Long> after = writer.getObjVisitedPublic();
        assertFalse("Visited map should contain entries after writing", after.isEmpty());
        assertTrue("Visited map must contain the root node", after.containsKey(n));
        // The value stored is the unique id assigned during serialization; it must be a positive Long.
        Long id = after.get(n);
        assertNotNull("Id for visited object must not be null", id);
        assertTrue("Id must be positive", id > 0);
    }
}
