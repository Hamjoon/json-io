package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_getObjsReferenced_3_STest {

    // Simple POJO used to create a cyclic object graph.
    public static class Node {
        public String name;
        public Node next;

        public Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetObjsReferenced() {
        // Build a cyclic graph: A -> B -> A
        Node nodeA = new Node("A");
        Node nodeB = new Node("B");
        nodeA.next = nodeB;
        nodeB.next = nodeA;

        // Serialize the graph using JsonWriter.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);   // JsonWriter requires an OutputStream
        writer.write(nodeA);                       // perform the write

        // Retrieve the map of objects that were referenced during serialization.
        Map<Object, Long> refs = writer.getObjsReferenced();

        // The map must contain exactly the two distinct Node instances.
        assertNotNull("Reference map should not be null", refs);
        assertEquals("Reference map should contain two entries (the two nodes)", 2, refs.size());

        // Verify that both node instances are present as keys.
        assertTrue("Reference map should contain nodeA", refs.containsKey(nodeA));
        assertTrue("Reference map should contain nodeB", refs.containsKey(nodeB));

        // Verify that the assigned reference IDs are positive and distinct.
        Long idA = refs.get(nodeA);
        Long idB = refs.get(nodeB);
        assertNotNull("Reference ID for nodeA should not be null", idA);
        assertNotNull("Reference ID for nodeB should not be null", idB);
        assertThat("Reference IDs should be positive", idA, greaterThan(0L));
        assertThat("Reference IDs should be positive", idB, greaterThan(0L));
        assertNotEquals("Reference IDs for nodeA and nodeB should differ", idA, idB);
    }
}
