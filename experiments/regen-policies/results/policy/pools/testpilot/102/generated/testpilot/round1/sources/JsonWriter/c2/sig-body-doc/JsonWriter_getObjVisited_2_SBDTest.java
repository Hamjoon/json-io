package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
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
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(root, out);
        // The writer does not automatically serialize in the constructor; invoke the public entry point.
        writer.writeRoot();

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
