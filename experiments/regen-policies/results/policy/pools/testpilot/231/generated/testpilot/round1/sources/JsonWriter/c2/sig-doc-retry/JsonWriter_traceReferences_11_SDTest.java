package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SDTest {

    @Test
    public void testTraceReferences() throws Exception {
        // -----------------------------------------------------------------
        // Build an object graph where a single object is referenced twice.
        // -----------------------------------------------------------------
        class Simple {
            int value = 42;
        }
        Simple shared = new Simple();

        List<Object> root = new ArrayList<>();
        root.add(shared);   // first reference
        root.add(shared);   // second reference (duplicate)

        // -----------------------------------------------------------------
        // Create a JsonWriter instance and invoke the protected traceReferences
        // method via reflection.
        // -----------------------------------------------------------------
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream()); // dummy output stream
        Method trace = JsonWriter.class.getDeclaredMethod(
                "traceReferences", Object.class);
        trace.setAccessible(true);
        trace.invoke(writer, root);

        // -----------------------------------------------------------------
        // Pull out the internal maps that traceReferences populates.
        // -----------------------------------------------------------------
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> visited = (Map<Object, Integer>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> referenced = (Map<Object, Integer>) referencedField.get(writer);

        // -----------------------------------------------------------------
        // Verify that both the list and the shared object were visited.
        // -----------------------------------------------------------------
        assertTrue("Root list should be visited", visited.containsKey(root));
        assertTrue("Shared object should be visited", visited.containsKey(shared));

        // -----------------------------------------------------------------
        // Verify that the shared object is recorded as being referenced more
        // than once, while the list itself is only referenced once.
        // -----------------------------------------------------------------
        Integer sharedCount = referenced.get(shared);
        assertNotNull("Shared object must appear in objsReferenced map", sharedCount);
        assertTrue("Shared object should have a reference count > 1", sharedCount > 1);

        Integer listCount = referenced.get(root);
        // The root list is the entry point; it may or may not be in the map
        // depending on implementation. If present, its count should be 1.
        if (listCount != null) {
            assertEquals("Root list should be referenced only once", Integer.valueOf(1), listCount);
        }
    }
}
