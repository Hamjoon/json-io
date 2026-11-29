package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBDTest {

    @Test
    public void testGetObjsReferenced() throws Exception {
        // A simple self‑referencing class – this forces JsonWriter to record the object
        // in its internal reference map.
        class SelfRef {
            public SelfRef self;
            public SelfRef() { self = this; }
        }

        SelfRef obj = new SelfRef();

        // JsonWriter requires an OutputStream; use a ByteArrayOutputStream for the test.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(obj);                     // serialise – the exact method name is public in JsonWriter

        // Retrieve the map of objects that were referenced during serialisation.
        Map<Object, Long> refs = writer.getObjsReferenced();

        // The map must be non‑null.
        assertNotNull("Reference map should not be null", refs);
        // The original object must be present in the map.
        assertTrue("Reference map should contain the original object", refs.containsKey(obj));
        // The first object that JsonWriter encounters is assigned id 0.
        assertEquals("First referenced object should have id 0", Long.valueOf(0L), refs.get(obj));
    }
}
