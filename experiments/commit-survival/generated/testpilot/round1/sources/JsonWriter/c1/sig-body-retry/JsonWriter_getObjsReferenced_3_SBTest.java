package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBTest {

    // Simple POJO used for the test
    public static class Node {
        public String name;
        public Node next;

        public Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Build an object graph where the same child node is referenced twice
        Node sharedChild = new Node("shared");
        Node parent1 = new Node("parent1");
        Node parent2 = new Node("parent2");
        parent1.next = sharedChild;
        parent2.next = sharedChild;

        List<Node> graph = Arrays.asList(parent1, parent2);

        // Configure WriteOptions – we only need reference tracking for this test
        WriteOptions options = new WriteOptions()
                .setPrettyPrint(false)
                .setWriteRoot(false)
                .setWriteClassName(false)
                .setWriteClass(false)
                .setWriteIdentity(false)
                .setWriteReferences(true);   // enable reference tracking

        // JsonWriter constructor that accepts a Writer and WriteOptions
        JsonWriter writer = new JsonWriter(new StringWriter(), options);

        // Serialize the graph – this populates the internal reference map
        writer.write(graph);

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("Reference map should not be null", refs);
        assertTrue("Reference map should contain the shared child object",
                refs.containsKey(sharedChild));
        assertNotNull("Reference id for shared child should not be null",
                refs.get(sharedChild));

        // The map should contain at least one entry (the shared child)
        assertTrue("Reference map should have at least one entry", refs.size() >= 1);
    }
}
