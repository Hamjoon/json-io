package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_SBTest {

    // Simple class used for creating a self‑referencing object graph.
    public static class Node {
        public Node next;
    }

    @Test
    public void testGetReferences() {
        // Create a concrete Resolver (Resolver is abstract, so we use an anonymous subclass)
        Resolver resolver = new Resolver() {};

        // Build the ReadOptions that will use the resolver during deserialization
        ReadOptions options = new ReadOptionsBuilder()
                .withResolver(resolver)
                .build();

        // JSON that describes a Node instance that references itself.
        // The fully‑qualified class name must match the nested class above.
        String json = "{"
                + "\"@type\":\"com.cedarsoftware.io.Resolver_getReferences_2_SBTest$Node\","
                + "\"@id\":1,"
                + "\"next\":{\"@ref\":1}"
                + "}";

        // Deserialize the JSON using the resolver‑aware options
        Object result = JsonReader.read(json, options);

        // Verify the deserialized object
        assertNotNull("Deserialized object should not be null", result);
        assertTrue("Deserialized object should be an instance of Node", result instanceof Node);
        Node node = (Node) result;
        assertSame("Node should reference itself via 'next'", node, node.next);

        // The Resolver should have recorded the reference with id 1.
        Object referenced = resolver.getReferences().getReference(1);
        assertSame("Resolver should return the same instance for id 1", node, referenced);
    }
}
