package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonWriter_getObjVisited_2_SBDTest {

    // Simple POJO that references itself to force the writer to record a visited object.
    private static class SelfRef {
        SelfRef self;
        SelfRef() { this.self = this; }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange: create a self‑referencing object graph.
        SelfRef root = new SelfRef();

        // Act: write the object graph using JsonWriter.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(root, out);

        // The actual serialization work is performed by the protected writeRoot(Object) method.
        // Invoke it via reflection.
        Method writeRoot = JsonWriter.class.getDeclaredMethod("writeRoot", Object.class);
        writeRoot.setAccessible(true);
        writeRoot.invoke(writer, root);

        // Use reflection to access the protected getObjVisited() method.
        Method getVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getVisited.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getVisited.invoke(writer);

        // Assert: the visited map must contain the root object (and possibly other internal objects).
        assertNotNull("Visited map should not be null", visited);
        assertThat("Visited map should contain at least one entry", visited.size(), greaterThanOrEqualTo(1));
        assertTrue("Visited map should contain the root object", visited.containsKey(root));
    }
}
