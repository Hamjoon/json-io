package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SDTest {

    @Test
    public void testGetObjsReferenced() {
        // Simple POJO with a back‑reference to create a cyclic graph
        class Simple {
            public String value;
            public Simple ref;
            public Simple(String v) { this.value = v; }
        }

        Simple a = new Simple("a");
        Simple b = new Simple("b");
        a.ref = b;
        b.ref = a;   // creates a cycle

        // Serialize the object graph using a JsonWriter that writes to a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(a);

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> objsReferenced = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("The map returned by getObjsReferenced() must not be null", objsReferenced);
        assertEquals("The map should contain exactly the two distinct objects we serialized", 2, objsReferenced.size());
        assertTrue("Map must contain the first object (a) as a key", objsReferenced.containsKey(a));
        assertTrue("Map must contain the second object (b) as a key", objsReferenced.containsKey(b));

        // Verify that IDs are assigned and are distinct positive numbers
        Long idA = objsReferenced.get(a);
        Long idB = objsReferenced.get(b);
        assertNotNull("ID for object a must not be null", idA);
        assertNotNull("ID for object b must not be null", idB);
        assertTrue("ID for object a must be positive", idA > 0);
        assertTrue("ID for object b must be positive", idB > 0);
        assertNotEquals("IDs for distinct objects must differ", idA, idB);
    }
}
