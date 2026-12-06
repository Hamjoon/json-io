package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriterSettings;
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
        JsonWriterSettings settings = new JsonWriterSettings(); // default settings
        JsonWriter writer = new JsonWriter(root, out, settings);

        // Act – perform the write (this populates the internal objVisited map)
        writer.write();

        // Use reflection to access the protected getObjVisited() method
        Method getObjVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getObjVisited.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getObjVisited.invoke(writer);

        // Assert – the map should be non‑null and contain the root object and the inner list entry
        assertNotNull("Visited map should not be null after writing", visited);
        assertTrue("Visited map should contain the root object", visited.containsKey(root));
        // The list contains itself as the second element; that object is the same instance as root,
        // so the map size should be 1 (the writer deduplicates the same instance)
        assertEquals("Visited map should contain exactly one entry for the cyclic object graph", 1, visited.size());

        // Additionally, verify that the stored value is a positive long (the visitation id)
        Long id = visited.get(root);
        assertNotNull("Visitation id should not be null", id);
        assertTrue("Visitation id should be positive", id > 0);
    }
}
