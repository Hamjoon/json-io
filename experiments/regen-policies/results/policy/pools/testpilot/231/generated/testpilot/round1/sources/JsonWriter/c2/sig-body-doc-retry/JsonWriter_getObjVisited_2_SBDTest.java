package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonWriter_getObjVisited_2_SBDTest {

    /** Simple POJO that can form a cyclic graph. */
    static class Node {
        Node next;
    }

    /** Subclass that exposes the protected getObjVisited() method for testing. */
    static class TestJsonWriter extends JsonWriter {
        public TestJsonWriter() {
            super(new ByteArrayOutputStream()); // JsonWriter has no no‑arg constructor
        }

        public Map<Object, Long> exposeObjVisited() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Build a cyclic object graph: a <-> b
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;

        // Serialize the graph using JsonWriter
        TestJsonWriter writer = new TestJsonWriter();
        writer.write(a);               // JSON output is not needed for this test

        // Retrieve the internal visited‑objects map
        Map<Object, Long> visited = writer.exposeObjVisited();

        // Verify the map is populated correctly
        assertNotNull("Visited map should not be null", visited);
        assertThat("Visited map should contain both nodes", visited.keySet(),
                hasItems((Object) a, (Object) b));
        assertEquals("Visited map should contain exactly 2 entries", 2, visited.size());

        // Verify that each entry has a positive, distinct identifier
        Long idA = visited.get(a);
        Long idB = visited.get(b);
        assertNotNull("ID for node a should not be null", idA);
        assertNotNull("ID for node b should not be null", idB);
        assertTrue("ID for node a should be positive", idA > 0);
        assertTrue("ID for node b should be positive", idB > 0);
        assertNotEquals("IDs for a and b should be distinct", idA, idB);
    }
}
