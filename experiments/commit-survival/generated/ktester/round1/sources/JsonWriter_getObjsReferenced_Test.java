package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjsReferenced_Test {

    private JsonWriter writer;

    private ByteArrayOutputStream out;

    /**
     * Simple POJO used for serialization
     */
    private static class Person {

        public String name;

        public Person friend;

        Person(String name) {
            this.name = name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        // uses default WriteOptions
        writer = new JsonWriter(out);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (writer != null) {
            // ensure the underlying stream is closed
            writer.close();
        }
    }

    @Test
    void getObjsReferenced_isInitiallyEmpty() {
        Map<Object, Long> refs = writer.getObjsReferenced();
        assertNotNull(refs, "The returned map must never be null");
        assertTrue(refs.isEmpty(), "The map should be empty before any write operation");
    }

    @Test
    void getObjsReferenced_returnsSameInstanceAcrossCalls() {
        Map<Object, Long> first = writer.getObjsReferenced();
        Map<Object, Long> second = writer.getObjsReferenced();
        assertSame(first, second, "Multiple calls must return the same map instance");
    }

    @Test
    void getObjsReferenced_containsObjectsAfterWrite() {
        // Arrange: create a small object graph
        Person alice = new Person("Alice");
        Person bob = new Person("Bob");
        // create a reference from Alice to Bob
        alice.friend = bob;
        // Act: serialize the graph
        writer.write(alice);
        // Assert: the internal reference map must contain at least the root object
        Map<Object, Long> refs = writer.getObjsReferenced();
        assertNotNull(refs);
        assertFalse(refs.isEmpty(), "Reference map should contain entries after serialization");
        // The root object (alice) must be present
        assertTrue(refs.containsKey(alice), "Reference map should contain the root object");
        // The friend object (bob) is also a distinct object and should be recorded
        assertTrue(refs.containsKey(bob), "Reference map should contain the nested friend object");
    }

    @Test
    void getObjsReferenced_idsAreMonotonicallyIncreasing() {
        Person p1 = new Person("One");
        Person p2 = new Person("Two");
        p1.friend = p2;
        writer.write(p1);
        Map<Object, Long> refs = writer.getObjsReferenced();
        // Extract ids and verify they are non‑negative and increasing
        Long idAlice = refs.get(p1);
        Long idBob = refs.get(p2);
        assertNotNull(idAlice, "Alice should have an id");
        assertNotNull(idBob, "Bob should have an id");
        assertTrue(idAlice >= 0 && idBob >= 0, "Ids should be non‑negative");
        assertTrue(idBob > idAlice, "Bob's id should be greater than Alice's id (serialization order)");
    }

    @Test
    void getObjsReferenced_allowsDirectPutAndReflectsSize() {
        // Insert a custom key/value pair directly into the returned map
        Object key = new Object();
        writer.getObjsReferenced().put(key, 1L);
        Map<Object, Long> map = writer.getObjsReferenced();
        assertEquals(1, map.size(), "Map size should become 1 after a single put");
        assertTrue(map.containsKey(key), "Map must contain the exact key object (identity)");
        assertEquals(1L, map.get(key), "Stored value should be retrievable");
    }

    @Test
    void getObjsReferenced_allowsNullKey() {
        // IdentityHashMap permits a single null key – verify that behaviour
        writer.getObjsReferenced().put(null, 42L);
        Map<Object, Long> map = writer.getObjsReferenced();
        assertEquals(1, map.size(), "Map size should be 1 after inserting a null key");
        assertTrue(map.containsKey(null), "Map must contain the null key");
        assertEquals(42L, map.get(null), "Value associated with null key should be 42");
    }

    @Test
    void getObjsReferenced_overwritesSameIdentityKey() {
        Object key = new Object();
        Map<Object, Long> map = writer.getObjsReferenced();
        // first insertion
        map.put(key, 10L);
        // same object, different value
        map.put(key, 20L);
        assertEquals(1, map.size(), "Size must stay 1 when the same key object is put again");
        assertEquals(20L, map.get(key), "Value should be replaced by the second put");
    }

    @Test
    void getObjsReferenced_distinguishesDistinctEqualObjects() {
        // Two distinct String instances with identical content
        String s1 = new String("abc");
        String s2 = new String("abc");
        assertNotSame(s1, s2, "Strings must be distinct objects for the test");
        assertEquals(s1, s2, "Strings are equal according to equals()");
        Map<Object, Long> map = writer.getObjsReferenced();
        map.put(s1, 1L);
        map.put(s2, 2L);
        assertEquals(2, map.size(), "IdentityHashMap must treat equal‑by‑equals objects as distinct keys");
        assertEquals(1L, map.get(s1));
        assertEquals(2L, map.get(s2));
    }

    @Test
    void getObjsReferenced_allowsRemovalAndReflectsEmptyState() {
        Object key = new Object();
        Map<Object, Long> map = writer.getObjsReferenced();
        map.put(key, 99L);
        assertFalse(map.isEmpty(), "Map should contain the entry after put");
        map.remove(key);
        assertTrue(map.isEmpty(), "Map should be empty after removing the sole entry");
    }

    @Test
    void getObjsReferenced_allowsNullValue() {
        Object key = new Object();
        Map<Object, Long> map = writer.getObjsReferenced();
        // null value is permitted
        map.put(key, null);
        assertEquals(1, map.size(), "Map size should be 1 after inserting a null value");
        assertTrue(map.containsKey(key), "Key must still be present");
        assertNull(map.get(key), "Value retrieved for the key should be null");
    }
}
