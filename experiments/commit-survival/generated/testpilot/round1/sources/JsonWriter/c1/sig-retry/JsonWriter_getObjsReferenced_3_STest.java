package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_STest {

    // Simple POJO used for creating a cyclic object graph
    public static class Node {
        public String name;
        public Node ref;
        public Node(String name) { this.name = name; }
    }

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Arrange: create a cyclic graph (a <-> b)
        Node a = new Node("A");
        Node b = new Node("B");
        a.ref = b;
        b.ref = a;

        // Act: write the graph using JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(a);                     // serialize the root object
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Assert: both objects should be present in the reference map
        assertNotNull("Reference map must not be null", refs);
        assertTrue("Reference map should contain object 'a'", refs.containsKey(a));
        assertTrue("Reference map should contain object 'b'", refs.containsKey(b));

        // The IDs assigned should be positive (non‑zero) longs
        Long idA = refs.get(a);
        Long idB = refs.get(b);
        assertNotNull("ID for object 'a' must not be null", idA);
        assertNotNull("ID for object 'b' must not be null", idB);
        assertTrue("ID for object 'a' should be > 0", idA > 0);
        assertTrue("ID for object 'b' should be > 0", idB > 0);

        // The map should contain at least the two objects we created
        assertTrue("Reference map should contain at least 2 entries", refs.size() >= 2);
    }
}
