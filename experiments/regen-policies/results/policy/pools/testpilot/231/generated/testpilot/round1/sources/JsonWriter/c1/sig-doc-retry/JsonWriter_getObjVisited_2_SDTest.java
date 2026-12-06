package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the protected {@code JsonWriter#getObjVisited()} method.
 */
public class JsonWriter_getObjVisited_2_SDTest {

    /** Simple POJO used to create a self‑referencing object graph. */
    private static class Node {
        Node next;
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange – create a JsonWriter that writes to a dummy OutputStream and a self‑referencing object.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);   // use the available constructor

        Node node = new Node();
        node.next = node;               // creates a cycle, forcing JsonWriter to track the object

        // Act – serialize the object graph (the call populates the visited map).
        writer.write(node);

        // Use reflection to access the protected getObjVisited() method.
        Method getObjVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getObjVisited.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getObjVisited.invoke(writer);

        // Assert – the visited map is non‑null and contains the node instance.
        assertNotNull("Visited map should not be null", visited);
        assertThat("Visited map should contain the root node", visited.keySet(),
                Matchers.hasItem((Object) node));
        // At least one entry should be present (the root node). Additional entries may appear for internal objects.
        assertTrue("Visited map should contain at least one entry", visited.size() >= 1);
    }
}
