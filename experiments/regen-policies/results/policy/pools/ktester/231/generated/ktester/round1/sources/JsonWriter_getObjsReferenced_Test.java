package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjsReferenced_Test {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    /**
     * -----------------------------------------------------------------
     *  Simple POJO used for serialization
     *  ----------------------------------------------------------------- **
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
}
