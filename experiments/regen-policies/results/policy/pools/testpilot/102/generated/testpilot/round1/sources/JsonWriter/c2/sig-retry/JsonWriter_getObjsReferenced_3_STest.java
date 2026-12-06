package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_STest {

    // Simple POJO used for creating a cyclic object graph
    static class Node {
        String name;
        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetObjsReferenced() {
        // Build a small object graph with a circular reference
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a; // creates a cycle

        // Serialize the graph using a JsonWriter that writes to a byte array
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(a);

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> objsReferenced = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("The map returned by getObjsReferenced() must not be null", objsReferenced);
        assertEquals("Exactly two distinct objects should be tracked", 2, objsReferenced.size());

        // Verify that both objects are present as keys
        assertTrue("Object 'a' must be present in the map", objsReferenced.containsKey(a));
        assertTrue("Object 'b' must be present in the map", objsReferenced.containsKey(b));

        // Verify that the IDs are positive and distinct
        Long idA = objsReferenced.get(a);
        Long idB = objsReferenced.get(b);
        assertNotNull("ID for object 'a' must not be null", idA);
        assertNotNull("ID for object 'b' must not be null", idB);
        assertTrue("ID for object 'a' must be greater than zero", idA > 0);
        assertTrue("ID for object 'b' must be greater than zero", idB > 0);
        assertNotEquals("IDs for distinct objects must differ", idA, idB);
    }
}
