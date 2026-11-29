package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SBDTest {

    /**
     * Simple POJO used to create a cyclic object graph.
     */
    static class Node {
        public String name;
        public Node next;

        Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Build a cyclic graph: a -> b -> a
        Node a = new Node("a");
        Node b = new Node("b");
        a.next = b;
        b.next = a;

        // Serialize the graph using JsonWriter.
        // JsonWriter expects an OutputStream, so we use a ByteArrayOutputStream.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(a);               // triggers traversal and populates objVisited

        // Access the protected getObjVisited() method via reflection
        Method getVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getVisited.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getVisited.invoke(writer);

        // Verify that the map contains both objects from the graph
        assertNotNull("Visited map should not be null", visited);
        assertEquals("Visited map should contain exactly 2 entries (a and b)", 2, visited.size());
        assertTrue("Visited map should contain object 'a'", visited.containsKey(a));
        assertTrue("Visited map should contain object 'b'", visited.containsKey(b));

        // Verify that the IDs assigned are positive and distinct
        Long idA = visited.get(a);
        Long idB = visited.get(b);
        assertNotNull("ID for object 'a' should not be null", idA);
        assertNotNull("ID for object 'b' should not be null", idB);
        assertTrue("ID for object 'a' should be positive", idA > 0);
        assertTrue("ID for object 'b' should be positive", idB > 0);
        assertNotEquals("IDs for 'a' and 'b' should be different", idA, idB);
    }
}
