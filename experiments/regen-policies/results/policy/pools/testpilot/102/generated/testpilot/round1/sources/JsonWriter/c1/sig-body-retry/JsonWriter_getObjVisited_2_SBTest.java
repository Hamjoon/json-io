package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SBTest {

    /** Simple POJO that references itself to force JsonWriter to record a visited object. */
    public static class SelfRef {
        public SelfRef self;
        public SelfRef() {
            this.self = this;
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange – create a self‑referencing object and a writer that writes to a byte array.
        SelfRef obj = new SelfRef();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act – serialize the object. JsonWriter will populate its internal objVisited map.
        writer.write(obj);

        // Capture the visited map *before* the writer clears it (the clear happens in flush/close).
        // We copy the map to avoid it being cleared later.
        Map<Object, Long> visited = new HashMap<>(writer.getObjVisited());

        // Flush after we have taken the snapshot – this mirrors normal usage but does not affect the test.
        writer.flush();

        // Assert – the map must contain the original object (the self‑reference is the same instance).
        assertNotNull("Visited map should not be null", visited);
        assertTrue("Visited map should contain the root object", visited.containsKey(obj));
        assertEquals("Visited map should contain exactly one entry", 1, visited.size());

        // The stored value is the unique id assigned by JsonWriter; it must be a positive number.
        Long id = visited.get(obj);
        assertNotNull("Id for visited object should not be null", id);
        assertTrue("Id should be positive", id > 0);
    }
}
