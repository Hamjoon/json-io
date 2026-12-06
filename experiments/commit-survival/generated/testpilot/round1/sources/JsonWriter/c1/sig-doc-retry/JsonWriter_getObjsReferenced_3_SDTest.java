package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SDTest {

    /** Simple POJO used to create a graph with shared / circular references. */
    public static class Node {
        public String name;
        public Node next;

        public Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Build a small object graph with two distinct objects that reference each other.
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a;   // creates a circular reference

        // JsonWriter requires an OutputStream; use a ByteArrayOutputStream as a sink.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Serialize the graph – this populates the internal objsReferenced map.
        writer.write(a);

        // Retrieve the map of referenced objects.
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Verify that both distinct objects are present in the map.
        assertEquals("Exactly two distinct objects should be recorded", 2, refs.size());
        assertTrue("Root object 'a' must be a key in the map", refs.containsKey(a));
        assertTrue("Referenced object 'b' must be a key in the map", refs.containsKey(b));

        // Verify that each object has a non‑null, unique identifier.
        Long idA = refs.get(a);
        Long idB = refs.get(b);
        assertNotNull("Identifier for 'a' must not be null", idA);
        assertNotNull("Identifier for 'b' must not be null", idB);
        assertNotEquals("Identifiers for distinct objects must differ", idA, idB);

        // Additional sanity check: the set of IDs should contain exactly two entries.
        Set<Long> idSet = new HashSet<>(refs.values());
        assertEquals("There should be two unique IDs", 2, idSet.size());
    }
}
