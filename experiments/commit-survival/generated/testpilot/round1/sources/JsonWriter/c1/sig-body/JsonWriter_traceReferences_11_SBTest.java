package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonWriter_traceReferences_11_SBTest {

    // Simple POJO used for the reference graph
    public static class Node {
        public Node next;
    }

    @Test
    public void testTraceReferences() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a cyclic object graph: a -> b -> a
        // ------------------------------------------------------------
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;

        // ------------------------------------------------------------
        // Arrange – mock WriteOptions so that every class is considered
        // referenceable (i.e. isNonReferenceableClass returns false)
        // ------------------------------------------------------------
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);

        // ------------------------------------------------------------
        // Arrange – instantiate JsonWriter (use reflection if no public ctor)
        // ------------------------------------------------------------
        JsonWriter writer;
        try {
            // most recent versions have a public no‑arg constructor
            writer = new JsonWriter();
        } catch (Throwable t) {
            // fallback: use the protected constructor that takes a Writer
            java.io.StringWriter sw = new java.io.StringWriter();
            writer = (JsonWriter) JsonWriter.class
                    .getDeclaredConstructor(java.io.Writer.class)
                    .newInstance(sw);
        }

        // ------------------------------------------------------------
        // Arrange – inject the mocked WriteOptions into the writer
        // ------------------------------------------------------------
        Field optField = JsonWriter.class.getDeclaredField("writeOptions");
        optField.setAccessible(true);
        optField.set(writer, mockOptions);

        // ------------------------------------------------------------
        // Act – invoke the protected traceReferences method on the root object
        // ------------------------------------------------------------
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, a);

        // ------------------------------------------------------------
        // Assert – retrieve the internal maps that traceReferences populates
        // ------------------------------------------------------------
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> referenced = (Map<Object, Long>) referencedField.get(writer);

        // Both nodes must have been visited
        assertThat("Both nodes should be present in visited map", visited.keySet(), containsInAnyOrder(a, b));

        // The first encounter of each node is marked with ZERO (0L)
        Long zero = 0L;
        assertThat(visited.get(a), anyOf(is(zero), greaterThan(zero)));
        assertThat(visited.get(b), anyOf(is(zero), greaterThan(zero)));

        // Only the node that is seen a second time (node 'a') should be placed in referenced map
        assertTrue("Referenced map should contain node 'a'", referenced.containsKey(a));
        assertFalse("Referenced map should NOT contain node 'b'", referenced.containsKey(b));

        // The ID assigned to the referenced node must be > 0 (i.e., not ZERO)
        Long aId = referenced.get(a);
        assertThat("ID for referenced node must be greater than ZERO", aId, greaterThan(zero));
    }
}
