package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonWriter_traceReferences_11_SDTest {

    /** Simple POJO used for building an object graph with shared references. */
    public static class Node {
        public Node child;
    }

    /** Wrapper that holds two separate roots that both reference the same child node. */
    public static class Wrapper {
        public Node first;
        public Node second;
    }

    /**
     * Subclass of {@link JsonWriter} that makes the protected {@code traceReferences}
     * method accessible for testing.
     */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; supply a dummy OutputStream.
            super(new ByteArrayOutputStream());
        }

        /** Expose the protected method. */
        void invokeTraceReferences(Object root) {
            super.traceReferences(root);
        }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Build an object graph where a single Node instance is referenced twice.
        Node shared = new Node();                 // the node that will be shared
        Node rootA = new Node();                  // first root node
        Node rootB = new Node();                  // second root node
        rootA.child = shared;
        rootB.child = shared;

        Wrapper wrapper = new Wrapper();
        wrapper.first = rootA;
        wrapper.second = rootB;

        // Run the trace.
        TestableJsonWriter writer = new TestableJsonWriter();
        writer.invokeTraceReferences(wrapper);

        // Use reflection to obtain the internal maps that traceReferences populates.
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objVisited = (Map<Object, Integer>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> objsReferenced = (Map<Object, Integer>) referencedField.get(writer);

        // Verify that every distinct object in the graph was visited.
        assertThat("All nodes should be visited",
                objVisited.keySet(),
                containsInAnyOrder(wrapper, rootA, rootB, shared));

        // Verify that the shared node is recorded as referenced more than once.
        assertThat("Exactly one object should be recorded as referenced multiple times",
                objsReferenced.keySet(), hasSize(1));
        assertTrue("The shared node must be the one that is referenced multiple times",
                objsReferenced.containsKey(shared));
        assertThat("Reference count for the shared node should be 2",
                objsReferenced.get(shared), is(2));
    }
}
