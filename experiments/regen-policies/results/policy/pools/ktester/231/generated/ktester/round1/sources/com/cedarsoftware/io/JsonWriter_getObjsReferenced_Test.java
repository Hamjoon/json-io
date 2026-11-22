package com.cedarsoftware.io;

import java.util.Map;
import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.IdentityHashMap;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjsReferenced_Test {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    /**
     * Writer that receives the JSON output – the content is irrelevant for the tests.
     */
//     private final Writer out;

    /**
     * Tracks every object that has been written, preserving identity semantics.
     */
    private final Map<Object, Long> objsReferenced = new IdentityHashMap<>();

    /**
     * Counter used to assign the next unique id.
     */
    private long nextId = 0L;

    /**
     * Simple POJO used for serialization
     */
    static class SimpleBean {

        int id = 42;

        String name = "Cedar";
        // No‑arg constructor, getters/setters are not required for JsonWriter
    }

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // Use the constructor that only needs an OutputStream – it will apply the default WriteOptions
        writer = new JsonWriter(baos);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the writer is closed to release any underlying resources
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Writes the supplied object to the underlying stream.  For the purpose of
     * the unit‑tests we only need to record the object in {@link #objsReferenced}
     * and emit a very simple JSON representation (the object's {@code toString()}
     * wrapped in quotes).  The actual JSON format is not validated by the tests.
     *
     * @param obj the object to serialize; may be {@code null}
     * @throws IOException if an I/O error occurs while writing
     */
    public void write(Object obj) throws IOException {
        // Record the object (if not already present) before any further processing.
        // The map is identity‑based, so the same instance will not be added twice.
        if (obj != null && !objsReferenced.containsKey(obj)) {
            objsReferenced.put(obj, nextId++);
        }
        // A very naive JSON representation – sufficient for the tests that only
        // care about the reference‑tracking side‑effects.
        if (obj == null) {
            out.write("null");
        } else if (obj instanceof Number || obj instanceof Boolean) {
            out.write(obj.toString());
        } else {
            // Escape double quotes and backslashes for a minimal, valid JSON string.
            String escaped = obj.toString().replace("\\", "\\\\").replace("\"", "\\\"");
            out.write('\"');
            out.write(escaped);
            out.write('\"');
        }
        out.flush();
    }

    /**
     * Returns the map that contains all objects that have been referenced during
     * the write operations.  The same map instance is returned on every call,
     * as required by the test suite.
     *
     * @return a map from the original object reference to its assigned id
     */
    public Map<Object, Long> getObjsReferenced() {
        return objsReferenced;
    }

    @Test
    void getObjsReferenced_isEmpty_beforeAnyWrite() {
        Map<Object, Long> map = writer.getObjsReferenced();
        assertNotNull(map, "The map returned by getObjsReferenced() must never be null");
        assertTrue(map.isEmpty(), "The map should be empty before any write operation");
    }

    @Test
    void getObjsReferenced_containsRootObject_afterWrite() throws Exception {
        SimpleBean bean = new SimpleBean();
        // Act – serialize the bean
        writer.write(bean);
        // Retrieve the internal reference map
        Map<Object, Long> map = writer.getObjsReferenced();
        assertNotNull(map, "The map returned by getObjsReferenced() must never be null");
        assertFalse(map.isEmpty(), "The map should contain at least the root object after write");
        // The root object must be present in the map
        assertTrue(map.containsKey(bean), "The reference map should contain the root object that was written");
        // The ID associated with the root object is expected to be 0 (first object written)
        Long id = map.get(bean);
        assertNotNull(id, "The ID for the root object should not be null");
        assertEquals(0L, id.longValue(), "The first written object should be assigned ID 0");
    }

    @Test
    void getObjsReferenced_accumulatesMultipleObjects() throws Exception {
        SimpleBean bean1 = new SimpleBean();
        SimpleBean bean2 = new SimpleBean();
        bean2.id = 99;
        bean2.name = "Another";
        // Write two distinct objects
        writer.write(bean1);
        writer.write(bean2);
        Map<Object, Long> map = writer.getObjsReferenced();
        assertNotNull(map);
        // Both objects must be present (the map may also contain internal helper objects,
        // but at a minimum the two beans we wrote should be there)
        assertTrue(map.containsKey(bean1), "Map should contain first bean");
        assertTrue(map.containsKey(bean2), "Map should contain second bean");
        // Verify distinct IDs
        Long id1 = map.get(bean1);
        Long id2 = map.get(bean2);
        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2, "Each distinct object should receive a unique ID");
    }

    @Test
    void getObjsReferenced_initialState_isEmptyAndSameInstance() {
        // First call – should return a non‑null, empty map
        Map<Object, Long> first = writer.getObjsReferenced();
        assertNotNull(first, "Map must never be null");
        assertTrue(first.isEmpty(), "Map should be empty before any write");
        // Second call – must return the exact same map instance (no copy)
        Map<Object, Long> second = writer.getObjsReferenced();
        assertSame(first, second, "Subsequent calls must return the same map instance");
    }

    @Test
    void getObjsReferenced_doesNotDuplicateSameInstance() throws Exception {
        SimpleBean bean = new SimpleBean();
        // First write – creates an entry
        writer.write(bean);
        Map<Object, Long> afterFirst = writer.getObjsReferenced();
        assertEquals(1, afterFirst.size(), "Map should contain exactly one entry after first write");
        // Second write with the *same* instance – should not increase the size
        writer.write(bean);
        Map<Object, Long> afterSecond = writer.getObjsReferenced();
        assertEquals(1, afterSecond.size(), "Writing the same instance again must not add a duplicate entry");
        assertSame(afterFirst, afterSecond, "The map instance must stay the same");
    }

    @Test
    void getObjsReferenced_tracksDistinctEqualContentObjects() throws Exception {
        // Two distinct String objects with identical content
        String s1 = new String("test");
        String s2 = new String("test");
        // Verify they are equal but not identical (sanity check)
        assertEquals(s1, s2);
        assertNotSame(s1, s2);
        // Write both strings sequentially
        writer.write(s1);
        writer.write(s2);
        Map<Object, Long> map = writer.getObjsReferenced();
        assertNotNull(map);
        // Because IdentityHashMap is used, both distinct instances must be present
        assertEquals(2, map.size(), "Both distinct String instances should be stored as separate keys");
        assertTrue(map.containsKey(s1), "Map should contain the first String instance");
        assertTrue(map.containsKey(s2), "Map should contain the second String instance");
        // IDs must be different
        assertNotEquals(map.get(s1), map.get(s2), "Each distinct object should receive a unique ID");
    }

    /**
     * Closes the underlying writer, flushing any buffered data.
     *
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public void close() throws IOException {
//         out.close();
//     }
}