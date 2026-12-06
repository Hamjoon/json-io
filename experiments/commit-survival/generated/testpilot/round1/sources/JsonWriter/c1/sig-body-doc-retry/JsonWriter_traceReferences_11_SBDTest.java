package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected {@code JsonWriter#traceReferences(Object)} method.
 * The test creates a small object graph with cycles and shared references,
 * invokes the method via reflection and then inspects the internal
 * {@code objVisited} and {@code objsReferenced} maps to verify that
 * objects referenced more than once are correctly recorded.
 */
public class JsonWriter_traceReferences_11_SBDTest {

    /** Simple node class used to create a cyclic graph. */
    static class Node {
        Node next;
    }

    @Test
    public void testTraceReferences() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a JsonWriter instance with a mocked WriteOptions that treats
        // every class as referenceable (i.e. isNonReferenceableClass returns false).
        // --------------------------------------------------------------------
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // Mock the WriteOptions dependency.
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);

        // Inject the mock into the writer (the field is package‑private/protected).
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        writeOptionsField.set(writer, mockOptions);

        // --------------------------------------------------------------------
        // Build an object graph:
        //   - Two Node instances referencing each other (cycle).
        //   - An ArrayList that contains the first node twice (shared reference).
        // --------------------------------------------------------------------
        Node n1 = new Node();
        Node n2 = new Node();
        n1.next = n2;
        n2.next = n1;               // creates a cycle

        List<Object> list = new ArrayList<>();
        list.add(n1);
        list.add(n2);
        list.add(n1);               // n1 appears twice → shared reference

        // --------------------------------------------------------------------
        // Invoke the protected traceReferences method via reflection.
        // --------------------------------------------------------------------
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, list);

        // --------------------------------------------------------------------
        // Retrieve the internal maps that traceReferences populates.
        // --------------------------------------------------------------------
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> referenced = (Map<Object, Long>) referencedField.get(writer);

        // --------------------------------------------------------------------
        // Verify that the nodes were visited and that they are recorded as
        // referenced (i.e., they received a non‑zero ID because they were seen
        // more than once during the walk).
        // --------------------------------------------------------------------
        assertTrue("Node n1 should be present in visited map", visited.containsKey(n1));
        assertTrue("Node n2 should be present in visited map", visited.containsKey(n2));

        assertTrue("Node n1 should be recorded as referenced", referenced.containsKey(n1));
        assertTrue("Node n2 should be recorded as referenced", referenced.containsKey(n2));

        Long n1Id = referenced.get(n1);
        Long n2Id = referenced.get(n2);
        assertNotNull("Reference ID for n1 must not be null", n1Id);
        assertNotNull("Reference ID for n2 must not be null", n2Id);
        assertTrue("Reference ID for n1 must be > 0", n1Id > 0);
        assertTrue("Reference ID for n2 must be > 0", n2Id > 0);

        // The list itself is only visited once, so it should NOT appear in the
        // referenced map.
        assertFalse("Root list should not be recorded as referenced", referenced.containsKey(list));

        // Ensure that at least the two nodes are the only entries in referenced.
        // (Other internal objects like the ArrayList's internal array are not
        // referenceable and therefore are not added.)
        assertEquals("Only the two nodes should be in the referenced map", 2, referenced.size());
    }
}
