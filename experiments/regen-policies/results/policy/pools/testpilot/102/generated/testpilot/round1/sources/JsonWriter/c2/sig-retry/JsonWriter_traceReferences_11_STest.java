package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_STest {

    // Simple POJO to create a cyclic graph
    static class Dummy {
        public Dummy ref;
    }

    // Subclass JsonWriter to expose the protected traceReferences method
    static class TestWriter extends JsonWriter {
        TestWriter() {
            // JsonWriter expects an OutputStream in this version of the library
            super(new ByteArrayOutputStream());
        }

        void callTrace(Object root) {
            super.traceReferences(root);
        }

        @SuppressWarnings("unchecked")
        Map<Object, Integer> getReferencesMap() {
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("references");
                f.setAccessible(true);
                return (Map<Object, Integer>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testTraceReferences() {
        // Build a cyclic object graph: a -> b -> a
        Dummy a = new Dummy();
        Dummy b = new Dummy();
        a.ref = b;
        b.ref = a;

        TestWriter writer = new TestWriter();
        writer.callTrace(a);

        Map<Object, Integer> refs = writer.getReferencesMap();

        // Verify that the internal references map was populated with both objects
        assertNotNull("References map should not be null", refs);
        assertTrue("References map should contain object a", refs.containsKey(a));
        assertTrue("References map should contain object b", refs.containsKey(b));
        assertEquals("References map should contain exactly two entries", 2, refs.size());
    }
}
