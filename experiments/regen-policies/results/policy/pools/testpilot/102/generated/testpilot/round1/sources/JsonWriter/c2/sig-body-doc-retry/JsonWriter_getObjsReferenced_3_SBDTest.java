package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBDTest {

    // Simple POJO used for the test
    public static class Node {
        public String name;
        public Node child;
        public Node sibling;
    }

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Build an object graph where the same child node is referenced twice
        Node child = new Node();
        child.name = "child";

        Node root = new Node();
        root.name = "root";
        root.child = child;      // first reference
        root.sibling = child;    // second reference (same instance)

        // Serialize the graph using an OutputStream (JsonWriter expects an OutputStream)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(root);

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> objsReferenced = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("The map of referenced objects should not be null", objsReferenced);
        assertEquals("There should be exactly two distinct objects (root and child)", 2, objsReferenced.size());

        // Verify that both the root and child objects are present as keys
        assertTrue("Root object must be present in the map", objsReferenced.containsKey(root));
        assertTrue("Child object must be present in the map", objsReferenced.containsKey(child));

        // Verify that each object has a positive, unique identifier
        Long rootId = objsReferenced.get(root);
        Long childId = objsReferenced.get(child);
        assertNotNull("Root ID should not be null", rootId);
        assertNotNull("Child ID should not be null", childId);
        assertTrue("Root ID should be positive", rootId > 0);
        assertTrue("Child ID should be positive", childId > 0);
        assertNotEquals("Root and child IDs must be different", rootId, childId);
    }
}
