package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SBDTest {

    /**
     * Subclass of JsonWriter that exposes the protected {@code traceReferences} method
     * and the internal maps used during tracing.
     */
    private static class TestableJsonWriter extends JsonWriter {
        // JsonWriter does not have a no‑arg constructor, so we provide one that
        // supplies a dummy OutputStream (the data written is never inspected).
        public TestableJsonWriter() {
            super(new ByteArrayOutputStream());
        }

        // expose the protected method
        public void trace(Object root) {
            super.traceReferences(root);
        }

        // expose the visited map
        @SuppressWarnings("unchecked")
        public Map<Object, Long> getVisitedMap() throws Exception {
            Field f = JsonWriter.class.getDeclaredField("objVisited");
            f.setAccessible(true);
            return (Map<Object, Long>) f.get(this);
        }

        // expose the referenced map
        @SuppressWarnings("unchecked")
        public Map<Object, Long> getReferencedMap() throws Exception {
            Field f = JsonWriter.class.getDeclaredField("objsReferenced");
            f.setAccessible(true);
            return (Map<Object, Long>) f.get(this);
        }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a simple object graph with a shared reference
        // -----------------------------------------------------------------
        Object shared = new Object();                     // the object that will be referenced twice
        List<Object> list = new ArrayList<>();
        list.add(shared);
        list.add(shared);                                 // second reference to the same instance

        // -----------------------------------------------------------------
        // Arrange – prepare a JsonWriter instance with a mock WriteOptions
        // -----------------------------------------------------------------
        TestableJsonWriter writer = new TestableJsonWriter();

        // Mock WriteOptions so that no class is considered non‑referenceable
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);

        // Inject the mock into the writer (field name is "writeOptions" in JsonWriter)
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        writeOptionsField.set(writer, mockOptions);

        // Initialise the identity counter (field name is "identity") – start at 1
        Field identityField = JsonWriter.class.getDeclaredField("identity");
        identityField.setAccessible(true);
        identityField.setLong(writer, 1L);

        // -----------------------------------------------------------------
        // Act – run the protected traceReferences logic via the public wrapper
        // -----------------------------------------------------------------
        writer.trace(list);

        // -----------------------------------------------------------------
        // Assert – the shared object should be recorded as referenced
        // -----------------------------------------------------------------
        Map<Object, Long> visited = writer.getVisitedMap();
        Map<Object, Long> referenced = writer.getReferencedMap();

        // The visited map must contain the shared instance (and also the list itself)
        assertTrue("Visited map should contain the shared object", visited.containsKey(shared));
        assertTrue("Visited map should contain the list root", visited.containsKey(list));

        // The referenced map must contain the shared instance because it appears twice
        assertTrue("Referenced map should contain the shared object", referenced.containsKey(shared));

        // The list itself is only referenced once (as the root), so it must NOT be in referenced map
        assertFalse("Referenced map should NOT contain the list root", referenced.containsKey(list));

        // The value stored for the shared object should be a positive id (greater than ZERO)
        Long id = referenced.get(shared);
        assertNotNull("Id for shared object should not be null", id);
        assertTrue("Id for shared object should be > 0", id > 0);
    }
}
