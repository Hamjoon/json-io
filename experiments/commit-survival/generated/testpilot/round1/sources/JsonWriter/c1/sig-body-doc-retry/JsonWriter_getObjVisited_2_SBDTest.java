package com.cedarsoftware.io;

import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SBDTest {

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange – create a simple object graph with a self‑reference to force the writer to
        // record visited objects.
        List<Object> root = new ArrayList<>();
        root.add("first");
        root.add(root); // self‑reference creates a cycle

        StringWriter out = new StringWriter();

        // Use the JsonWriter constructor that does not require a settings object.
        JsonWriter writer = new JsonWriter(root, out);

        // Act – perform the write (this populates the internal objVisited map).
        // In this version of JsonWriter the object to be serialized must be supplied to write().
        writer.write(root);

        // Use reflection to access the protected getObjVisited() method.
        Method getObjVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getObjVisited.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getObjVisited.invoke(writer);

        // Assert – the map should be non‑null and contain the root object.
        assertNotNull("Visited map should not be null after writing", visited);
        assertTrue("Visited map should contain the root object", visited.containsKey(root));

        // The list contains itself as the second element; that object is the same instance as root,
        // so the map size should be 1 (the writer deduplicates the same instance).
        assertEquals("Visited map should contain exactly one entry for the cyclic object graph", 1, visited.size());

        // Additionally, verify that the stored value is a positive long (the visitation id).
        Long id = visited.get(root);
        assertNotNull("Visitation id should not be null", id);
        assertTrue("Visitation id should be positive", id > 0);
    }
}
