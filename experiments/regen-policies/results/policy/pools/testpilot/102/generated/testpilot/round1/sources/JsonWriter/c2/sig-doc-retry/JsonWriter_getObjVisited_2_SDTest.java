package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_getObjVisited_2_SDTest {

    /** Simple node class to create a cyclic object graph */
    public static class Node {
        public String name;
        public Node next;
        public Node(String name) { this.name = name; }
    }

    /** Subclass that exposes the protected getObjVisited() method */
    private static class TestWriter extends JsonWriter {
        public TestWriter(OutputStream out) {
            super(out);
        }
        public Map<Object, Long> getVisitedMap() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Build a cyclic graph: a -> b -> a
        Node a = new Node("a");
        Node b = new Node("b");
        a.next = b;
        b.next = a;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestWriter writer = new TestWriter(baos);

        // Serialize the graph; JsonWriter will track visited objects internally
        writer.write(a);
        writer.flush();

        // Retrieve the visited‑objects map via the exposed method
        Map<Object, Long> visited = writer.getVisitedMap();

        // The map must contain both node instances
        assertNotNull("Visited map should not be null", visited);
        assertThat("Visited map should contain exactly 2 entries", visited.keySet(), hasSize(2));
        assertThat("Visited map should contain node 'a'", visited.keySet(), hasItem((Object) a));
        assertThat("Visited map should contain node 'b'", visited.keySet(), hasItem((Object) b));

        // Verify that the IDs are non‑negative Long values
        for (Long id : visited.values()) {
            assertNotNull("ID should not be null", id);
            assertTrue("ID should be non‑negative", id >= 0);
        }
    }
}
