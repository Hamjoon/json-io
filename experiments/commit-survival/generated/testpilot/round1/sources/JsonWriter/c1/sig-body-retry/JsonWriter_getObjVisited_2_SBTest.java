package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

/**
 * Tests the protected {@code getObjVisited()} method of {@link JsonWriter}.
 */
public class JsonWriter_getObjVisited_2_SBTest {

    /** Simple POJO that can reference itself to create a circular graph. */
    public static class Node {
        public Node next;
    }

    /**
     * Subclass of {@link JsonWriter} that exposes the protected {@code getObjVisited()}
     * method for testing purposes.
     */
    private static class TestWriter extends JsonWriter {
        public TestWriter(ByteArrayOutputStream out) {
            super(out);
        }

        /** Exposes the protected map that tracks visited objects. */
        public Map<Object, Long> getVisited() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws IOException {
        // Arrange – create a writer and verify the visited‑object map starts empty.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestWriter writer = new TestWriter(baos);
        assertTrue("Visited map should be empty before any write", writer.getVisited().isEmpty());

        // Act – serialize a self‑referencing object (creates a circular reference).
        Node n = new Node();
        n.next = n;               // circular reference
        writer.write(n);          // triggers population of the visited map

        // Assert – the visited map now contains the object we wrote.
        Map<Object, Long> visited = writer.getVisited();
        assertThat("Visited map should contain the root object after write",
                visited.keySet(), Matchers.hasItem((Object) n));
        assertThat("Visited map should have at least one entry", visited.size(),
                Matchers.greaterThanOrEqualTo(1));
    }
}
