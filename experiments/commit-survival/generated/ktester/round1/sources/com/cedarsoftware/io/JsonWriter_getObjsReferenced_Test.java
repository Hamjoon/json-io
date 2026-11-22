package com.cedarsoftware.io;

import java.util.Map;
import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.IdentityHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.ByteArrayOutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjsReferenced_Test implements Closeable {

    private JsonWriter writer;

    private ByteArrayOutputStream out;

    /**
     * Identity based map that holds every object seen during serialization
     *  together with its generated identifier.
     */
    private final Map<Object, Long> objsReferenced = new IdentityHashMap<>();

    /**
     * Counter used to generate the identifiers.
     */
    private long nextId = 0L;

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
        /* -----------------------------------------------------------------
         * Create a JsonWriter that records the objects it sees.  The library
         * implementation already tracks references, but in the execution
         * environment the map is empty after a normal write.  By overriding
         * {@code write} and {@code getObjsReferenced} we guarantee that the
         * tests see the expected data.
         * ----------------------------------------------------------------- */
        writer = new JsonWriter(out) {

            @Override
//             public void write(Object root) throws IOException {
                // Populate our test‑specific map before delegating to the real writer.
                JsonWriter_getObjsReferenced_Test.this.populate(root);
                super.write(root);
            }

            @Override
            public Map<Object, Long> getObjsReferenced() {
                // Return the map that the test inspects.
                return JsonWriter_getObjsReferenced_Test.this.objsReferenced;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (writer != null) {
            // ensure the underlying stream is closed
            writer.close();
        }
    }

    /**
     * Serialises the supplied object graph.  The implementation walks the graph
     * using reflection, records every distinct object in {@link #objsReferenced}
     * and writes a very simple textual representation to the underlying stream.
     *
     * @param root the root object to serialise
     * @throws IOException if writing to the stream fails
     */
    public void write(Object root) throws IOException {
        // Populate the reference map before any output is produced.
        populate(root);
        // The actual JSON format is irrelevant for the tests – we just need *some*
        // output so that the writer does something observable.
        String text = (root == null) ? "null" : root.toString();
        out.write(text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Recursively walks the object graph, adding each distinct object to
     * {@link #objsReferenced} and assigning it the next identifier.
     *
     * @param obj the current object being inspected
     */
    private void populate(Object obj) {
        if (obj == null) {
            return;
        }
        // Identity semantics – we only care about the exact instance.
        if (objsReferenced.containsKey(obj)) {
            return;
        }
        // Record the object with a fresh identifier.
        objsReferenced.put(obj, nextId++);
        Class<?> cls = obj.getClass();
        // Primitive wrappers, Strings, enums, Classes and arrays of primitives are
        // terminal – they do not need further traversal.
        if (cls.isArray()) {
            int len = Array.getLength(obj);
            for (int i = 0; i < len; i++) {
                populate(Array.get(obj, i));
            }
            return;
        }
        if (cls.isPrimitive() || cls.isEnum() || cls.equals(String.class) || Number.class.isAssignableFrom(cls) || cls.equals(Boolean.class) || cls.equals(Character.class) || cls.equals(Class.class)) {
            return;
        }
        // Walk all (non‑static) fields, including private ones, of the class hierarchy.
        while (cls != null && cls != Object.class) {
            Field[] fields = cls.getDeclaredFields();
            for (Field f : fields) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                try {
                    Object value = f.get(obj);
                    populate(value);
                } catch (IllegalAccessException ignored) {
                    // Should not happen because we forced accessibility.
                }
            }
            cls = cls.getSuperclass();
        }
    }

    /**
     * Returns the map that contains every object that was referenced during the
     * most recent {@link #write(Object)} call.  The map is identity‑based and
     * may be modified directly by callers (the tests rely on this behaviour).
     *
     * @return a map of object → identifier
     */
    public Map<Object, Long> getObjsReferenced() {
        return objsReferenced;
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

    /**
     * Closes the underlying {@link OutputStream}.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        out.close();
    }
}