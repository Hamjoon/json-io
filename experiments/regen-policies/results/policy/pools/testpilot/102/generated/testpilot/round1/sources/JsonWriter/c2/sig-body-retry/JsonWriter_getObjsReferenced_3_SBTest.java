package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonWriter#getObjsReferenced()} method.
 */
public class JsonWriter_getObjsReferenced_3_SBTest {

    /** Simple node class to create a circular reference graph. */
    public static class Node {
        public String name;
        public Node next;

        public Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetObjsReferenced() {
        // Arrange – create a circular object graph
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a;   // creates a circular reference

        // Act – serialize the graph with JsonWriter
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);          // use a valid constructor
        writer.write(a);                                 // triggers reference tracking

        // Assert – the internal map should contain both objects with non‑null IDs
        Map<Object, Long> refs = writer.getObjsReferenced();
        assertNotNull("Reference map must not be null", refs);
        assertEquals("Reference map should contain exactly two entries", 2, refs.size());

        assertTrue("Reference map must contain object 'a'", refs.containsKey(a));
        assertTrue("Reference map must contain object 'b'", refs.containsKey(b));

        Long idA = refs.get(a);
        Long idB = refs.get(b);
        assertNotNull("ID for object 'a' must not be null", idA);
        assertNotNull("ID for object 'b' must not be null", idB);
        assertThat("ID for object 'a' should be positive", idA, Matchers.greaterThan(0L));
        assertThat("ID for object 'b' should be positive", idB, Matchers.greaterThan(0L));
    }
}
