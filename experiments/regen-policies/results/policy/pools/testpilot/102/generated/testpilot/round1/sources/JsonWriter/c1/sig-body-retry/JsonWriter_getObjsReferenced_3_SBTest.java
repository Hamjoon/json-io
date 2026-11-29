package com.cedarsoftware.io;

import org.junit.Test;

import java.io.StringWriter;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBTest {

    @Test
    public void testGetObjsReferenced() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a simple self‑referencing object graph.
        // ------------------------------------------------------------
        class Node {
            Node next;
        }
        Node node = new Node();
        node.next = node;               // circular reference

        // ------------------------------------------------------------
        // Act – serialize the object graph with JsonWriter.
        // ------------------------------------------------------------
        StringWriter out = new StringWriter();

        // JsonWriter does not have a constructor that takes (root, Writer).
        // Instead we create the writer with the output destination and then
        // explicitly write the root object.
        JsonWriter writer = new JsonWriter(out);
        writer.write(node);                     // perform the serialization

        // Retrieve the map that tracks every object that was referenced
        // during the serialization process.
        Map<Object, Long> referenced = writer.getObjsReferenced();

        // ------------------------------------------------------------
        // Assert – the map must contain the original node (and its
        // circular reference) with a non‑null, non‑negative id.
        // ------------------------------------------------------------
        assertNotNull("The referenced map must not be null", referenced);
        assertFalse("The referenced map should contain at least one entry", referenced.isEmpty());

        // The original node must be a key in the map.
        assertTrue("The map must contain the root node as a key", referenced.containsKey(node));

        // The id assigned to the node must be a Long >= 0.
        Long id = referenced.get(node);
        assertNotNull("The id for the root node must not be null", id);
        assertTrue("The id for the root node must be non‑negative", id >= 0L);
    }
}
