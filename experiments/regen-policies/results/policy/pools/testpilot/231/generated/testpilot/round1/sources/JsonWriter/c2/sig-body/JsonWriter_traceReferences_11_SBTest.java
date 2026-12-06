package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.Deque;
import java.util.ArrayDeque;

/**
 * Tests the protected {@code traceReferences(Object)} method of {@link JsonWriter}.
 * The test creates a simple cyclic object graph and verifies that the internal
 * bookkeeping maps are populated as expected.
 */
public class JsonWriter_traceReferences_11_SBTest {

    /** Simple node class used to create a cyclic reference graph. */
    public static class Node {
        public Node next;
        public Node(Node next) { this.next = next; }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a JsonWriter with a mocked WriteOptions that
        // treats every class as reference‑able.
        // -----------------------------------------------------------------
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // Mock WriteOptions so that isNonReferenceableClass(..) always returns false
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);

        // Inject the mock into the writer (the field is private)
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        writeOptionsField.set(writer, mockOptions);

        // -----------------------------------------------------------------
        // Arrange – build a cyclic object graph: node1 -> node2 -> node1
        // -----------------------------------------------------------------
        Node node1 = new Node(null);
        Node node2 = new Node(node1);
        node1.next = node2;   // creates the cycle

        // -----------------------------------------------------------------
        // Act – invoke the protected traceReferences method via reflection
        // -----------------------------------------------------------------
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, node1);

        // -----------------------------------------------------------------
        // Assert – inspect the internal maps (objVisited & objsReferenced)
        // -----------------------------------------------------------------
        // Obtain the ZERO constant used by JsonWriter
        Field zeroField = JsonWriter.class.getDeclaredField("ZERO");
        zeroField.setAccessible(true);
        Long ZERO = (Long) zeroField.get(null);

        // Get the visited map
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) visitedField.get(writer);

        // Get the referenced map
        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> referenced = (Map<Object, Long>) referencedField.get(writer);

        // Both nodes must have been visited
        assertThat("Both nodes should be present in visited map",
                visited.keySet(), Matchers.hasItems(node1, node2));

        // node1 is encountered a second time, therefore it should be in the referenced map
        assertThat("node1 should be recorded as a referenced object",
                referenced.keySet(), Matchers.hasItem(node1));

        // node2 is only visited once, therefore it must NOT be in the referenced map
        assertThat("node2 should NOT be recorded as a referenced object",
                referenced.keySet(), Matchers.not(Matchers.hasItem(node2)));

        // Verify IDs: node1 gets a non‑ZERO id, node2 stays at ZERO
        assertTrue("node1 id must be greater than ZERO", visited.get(node1) > ZERO);
        assertEquals("node2 id must be ZERO", ZERO, visited.get(node2));
    }
}
