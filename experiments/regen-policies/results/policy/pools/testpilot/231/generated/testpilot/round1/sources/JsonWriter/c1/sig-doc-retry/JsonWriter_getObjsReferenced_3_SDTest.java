package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonWriter#getObjsReferenced()}.
 */
public class JsonWriter_getObjsReferenced_3_SDTest {

    /** Simple POJO used for building an object graph with shared references. */
    public static class MyBean {
        public MyBean ref;
        public MyBean other;
    }

    @Test
    public void testGetObjsReferenced() {
        // Build an object graph where the same instance (b) is referenced twice.
        MyBean a = new MyBean();
        MyBean b = new MyBean();
        a.ref = b;
        a.other = b;   // b is referenced twice from a

        // Serialize the graph using a JsonWriter that writes to a dummy OutputStream.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);   // JsonWriter requires an OutputStream
        writer.write(a);                            // perform the serialization

        // Retrieve the map of objects that were referenced during serialization.
        Map<Object, Long> objsReferenced = writer.getObjsReferenced();

        // The map should contain exactly the two distinct objects we created.
        assertEquals("Exactly two distinct objects should be recorded", 2, objsReferenced.size());
        assertTrue("Root object should be present", objsReferenced.containsKey(a));
        assertTrue("Shared child object should be present", objsReferenced.containsKey(b));

        // The IDs assigned should be positive and distinct.
        Long idA = objsReferenced.get(a);
        Long idB = objsReferenced.get(b);
        assertThat("Root object ID should be > 0", idA, Matchers.greaterThan(0L));
        assertThat("Shared child object ID should be > 0", idB, Matchers.greaterThan(0L));
        assertNotEquals("IDs for distinct objects must differ", idA, idB);
    }
}
