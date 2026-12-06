package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_traceReferences_11_SBTest {

    /** Simple POJO used for reference‑tracking tests. */
    static class Node {
        String name;
        Node child;

        Node(String name) { this.name = name; }

        Node(String name, Node child) {
            this.name = name;
            this.child = child;
        }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Build an object graph where two distinct objects reference the same child.
        Node shared = new Node("shared");
        Node parent1 = new Node("parent1", shared);
        Node parent2 = new Node("parent2", shared);
        Object[] root = new Object[]{parent1, parent2};

        // Create a JsonWriter instance (default constructor is sufficient for the test).
        JsonWriter writer = new JsonWriter();

        // Invoke the protected traceReferences method via reflection.
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, root);

        // Access the internal maps that hold visitation information.
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> referenced = (Map<Object, Long>) referencedField.get(writer);

        // The shared node must have been detected as a repeated reference.
        assertThat("shared node should be present in the referenced map", referenced, hasKey(shared));
        Long sharedId = referenced.get(shared);
        assertNotNull("shared node id must not be null", sharedId);
        assertThat("shared node id must be greater than zero", sharedId, greaterThan(0L));

        // The visited map must contain the same entry for the shared node.
        assertThat("shared node should also be present in the visited map", visited, hasKey(shared));
        assertEquals("visited id must match referenced id for shared node", sharedId, visited.get(shared));

        // The root array itself should be visited (its id is ZERO, i.e., not a repeated reference).
        assertThat("root array should be visited", visited, hasKey(root));
        Long rootId = visited.get(root);
        assertNotNull(rootId);
        // The exact value of ZERO is internal; we only assert that it is present.
        // Ensure that no other objects are incorrectly marked as referenced.
        for (Object key : visited.keySet()) {
            if (key != shared && key != root) {
                // All other objects should have the ZERO placeholder (i.e., not in referenced map).
                assertFalse("Only the shared node should be in referenced map", referenced.containsKey(key));
            }
        }
    }
}
