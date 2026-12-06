package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_STest {

    // Simple POJO to create a cyclic reference
    static class Node {
        Node next;
    }

    // Subclass JsonWriter to expose the protected getObjVisited() method
    static class TestWriter extends JsonWriter {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        TestWriter() {
            // JsonWriter does not have a no‑arg constructor; it requires an OutputStream.
            // We provide a ByteArrayOutputStream so the writer can operate without touching the file system.
            super(out);
        }

        Map<Object, Long> exposeVisited() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() {
        // Arrange: create a cyclic object graph
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a; // creates a cycle

        // Act: write the object graph using the test writer
        TestWriter writer = new TestWriter();
        try {
            writer.write(a);
        } catch (Exception e) {
            fail("JsonWriter threw an unexpected exception: " + e);
        }

        // Assert: the visited map should contain both nodes with non‑null IDs
        Map<Object, Long> visited = writer.exposeVisited();
        assertNotNull("Visited map should not be null", visited);
        assertEquals("Visited map should contain exactly two entries", 2, visited.size());
        assertTrue("Visited map should contain node 'a'", visited.containsKey(a));
        assertTrue("Visited map should contain node 'b'", visited.containsKey(b));

        Long idA = visited.get(a);
        Long idB = visited.get(b);
        assertNotNull("ID for node 'a' should not be null", idA);
        assertNotNull("ID for node 'b' should not be null", idB);
        assertTrue("ID for node 'a' should be positive", idA > 0);
        assertTrue("ID for node 'b' should be positive", idB > 0);
        assertNotEquals("IDs for distinct objects should differ", idA, idB);
    }
}
