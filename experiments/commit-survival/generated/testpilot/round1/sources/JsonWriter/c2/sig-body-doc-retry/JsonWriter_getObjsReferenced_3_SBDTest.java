package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBDTest {

    /** Simple POJO used for creating a cyclic object graph. */
    public static class Node {
        public String name;
        public Node ref;
        public Node(String name) { this.name = name; }
    }

    @Test
    public void testGetObjsReferenced() {
        // Build a small cyclic graph: a -> b -> a
        Node a = new Node("A");
        Node b = new Node("B");
        a.ref = b;
        b.ref = a;

        // Serialize the graph. The act of calling write() forces the writer to
        // walk the object graph and populate the internal reference map.
        JsonWriter writer = new JsonWriter();   // default writer uses an internal StringWriter
        writer.write(a);                        // serialize the root object
        writer.toString();                      // trigger any lazy processing (optional)

        // Retrieve the map of objects that were referenced during serialization.
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("Reference map should not be null", refs);
        assertEquals("Exactly two distinct objects should be recorded", 2, refs.size());

        // Both objects must be present as keys.
        assertTrue("Map should contain the first node", refs.containsKey(a));
        assertTrue("Map should contain the second node", refs.containsKey(b));

        // The IDs assigned should be positive and distinct.
        Long idA = refs.get(a);
        Long idB = refs.get(b);
        assertNotNull("ID for first node should not be null", idA);
        assertNotNull("ID for second node should not be null", idB);
        assertTrue("ID for first node should be positive", idA > 0);
        assertTrue("ID for second node should be positive", idB > 0);
        assertNotEquals("IDs for distinct objects should differ", idA, idB);
    }
}
