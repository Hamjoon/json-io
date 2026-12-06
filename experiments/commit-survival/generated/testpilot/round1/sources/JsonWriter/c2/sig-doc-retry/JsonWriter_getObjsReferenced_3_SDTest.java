package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonWriter_getObjsReferenced_3_SDTest {

    // Simple POJO used for the test
    public static class Node {
        public String name;
        public Node child;
        public Node other;
    }

    @Test
    public void testGetObjsReferenced() {
        // Build an object graph where the same child node is referenced twice
        Node child = new Node();
        child.name = "child";

        Node parent = new Node();
        parent.name = "parent";
        parent.child = child;   // first reference
        parent.other = child;   // second reference (same instance)

        // Serialize the graph using a JsonWriter that writes to a byte array
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out); // use the constructor that accepts an OutputStream
        writer.write(parent); // the act of writing populates the internal reference map

        // Retrieve the map of referenced objects
        Map<Object, Long> refs = writer.getObjsReferenced();

        // The map must contain exactly two distinct objects: the parent and the child
        assertThat(refs.size(), is(2));
        assertTrue("Map should contain the parent instance", refs.containsKey(parent));
        assertTrue("Map should contain the child instance", refs.containsKey(child));

        // Each object must have a unique, positive reference id
        Long parentId = refs.get(parent);
        Long childId  = refs.get(child);
        assertNotNull("Parent id should not be null", parentId);
        assertNotNull("Child id should not be null", childId);
        assertThat(parentId, greaterThan(0L));
        assertThat(childId, greaterThan(0L));
        assertNotEquals("Parent and child must have different ids", parentId, childId);
    }
}
