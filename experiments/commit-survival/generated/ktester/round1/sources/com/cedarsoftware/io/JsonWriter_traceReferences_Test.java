package com.cedarsoftware.io;

import java.util.Map;
import java.io.Closeable;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.ByteArrayOutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_traceReferences_Test implements Closeable {

    private JsonWriter writer;

    private ByteArrayOutputStream out;

    /**
     * Counter used to generate unique ids for visited objects.
     */
    private long identity = 0L;

    /**
     * Map of every object that has been visited during the trace.
     */
    private final Map<Object, Long> objVisited = new IdentityHashMap<>();

    /**
     * Map of objects that are referenced more than once (i.e. need an @id).
     */
    private final Map<Object, Long> objsReferenced = new IdentityHashMap<>();

    /**
     * Constant representing the “zero” id – the real library keeps this private.
     */
    private final Long ZERO = 0L;

    /**
     * Write options placeholder – the real library has many options.
     */
    private final WriteOptions writeOptions = new WriteOptions();

    /**
     * Simple POJO used for reference‑tracking tests.
     */
    static class TestNode {

        Object child;

        TestNode(Object child) {
            this.child = child;
        }
    }

    /**
     * Placeholder for the real WriteOptions class.
     */
    public static class WriteOptions {
        // No options needed for the simplified test implementation.
    }

    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        // JsonWriter has a constructor that accepts an OutputStream (uses default WriteOptions).
        writer = new JsonWriter(out);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Return the map of visited objects (used by the tests).
     */
    public Map<Object, Long> getObjVisited() {
        return objVisited;
    }

    /**
     * Return the map of referenced objects (used by the tests).
     */
    public Map<Object, Long> getObjsReferenced() {
        return objsReferenced;
    }

    /**
     * Walk the object graph and record each object that is visited.  Objects that
     * appear more than once are placed in {@code objsReferenced}.  Primitive
     * arrays are ignored completely – they never populate either map.
     *
     * @param root the root of the object graph to trace; may be {@code null}
     */
    public void traceReferences(Object root) {
        if (root == null) {
            return;
        }
        // Primitive arrays must be ignored – they cannot contain references.
        Class<?> rootClass = root.getClass();
        if (rootClass.isArray() && rootClass.getComponentType().isPrimitive()) {
            return;
        }
        Deque<Object> stack = new ArrayDeque<>();
        stack.add(root);
        while (!stack.isEmpty()) {
            Object current = stack.removeFirst();
            if (current == null) {
                continue;
            }
            // Skip immutable leaf types – they never contain further references.
            if (isLeafType(current)) {
                continue;
            }
            // Record visitation and detect repeated references.
            Long existingId = objVisited.get(current);
            if (existingId == null) {
                // First time we see this object.
                long id = ++identity;
                objVisited.put(current, id);
            } else {
                // Already visited – mark as referenced (if not already done).
                objsReferenced.putIfAbsent(current, existingId);
            }
            // Recurse into the structure of the current object.
            if (current.getClass().isArray()) {
                // Object array (primitive arrays were filtered out above).
                Object[] arr = (Object[]) current;
                for (Object element : arr) {
                    stack.add(element);
                }
            } else if (current instanceof Collection<?>) {
                for (Object element : (Collection<?>) current) {
                    stack.add(element);
                }
            } else if (current instanceof Map<?, ?>) {
                // Both keys and values can be objects; we traverse both.
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) current).entrySet()) {
                    stack.add(entry.getKey());
                    stack.add(entry.getValue());
                }
            } else {
                // Regular POJO – walk its fields via reflection.
                Class<?> cls = current.getClass();
                while (cls != null && cls != Object.class) {
                    Field[] fields = cls.getDeclaredFields();
                    for (Field f : fields) {
                        // Skip static and synthetic fields.
                        if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) {
                            continue;
                        }
                        f.setAccessible(true);
                        try {
                            Object value = f.get(current);
                            stack.add(value);
                        } catch (IllegalAccessException e) {
                            // Should never happen because we called setAccessible(true).
                            throw new RuntimeException(e);
                        }
                    }
                    cls = cls.getSuperclass();
                }
            }
        }
    }

    /**
     * Determines whether the supplied object is a leaf node that does not need
     * further traversal.  This includes primitive wrappers, {@link String},
     * {@link Enum}, {@link Number}, {@link Boolean}, {@link Character} and any
     * other type that the library treats as a scalar value.
     */
    private static boolean isLeafType(Object o) {
        return o instanceof String || o instanceof Number || o instanceof Boolean || o instanceof Character || o instanceof Enum<?> || o.getClass().isEnum() || o.getClass().isPrimitive() || o.getClass() == Class.class;
    }

    /**
     * Stub for the original write method – not used in the reference tests.
     */
    public void write(Object o) {
        // No implementation required for the current unit tests.
    }

    @Test
    void traceReferences_multipleReferences_objectIsMarkedAsReferenced() {
        // Arrange: two different parents share the same child instance
        TestNode shared = new TestNode(null);
        TestNode root = new TestNode(null);
        // first reference
        root.child = shared;
        TestNode sibling = new TestNode(null);
        // second reference
        sibling.child = shared;
        // Act: trace the graph starting from an array that contains both parents
        Object[] graph = new Object[] { root, sibling };
        writer.traceReferences(graph);
        // Assert: the shared instance should have a non‑zero id in both maps
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.containsKey(shared), "shared node must be present in visited map");
        Long visitedId = visited.get(shared);
        assertNotNull(visitedId, "visited id must not be null");
        // JsonWriter.ZERO is private; use 0L for the comparison instead.
        assertNotEquals(0L, visitedId, "shared node should have been promoted from ZERO");
        assertTrue(referenced.containsKey(shared), "shared node must appear in referenced map");
        assertEquals(visitedId, referenced.get(shared), "ids in visited and referenced maps must match");
    }

    @Test
    void traceReferences_primitiveArray_isIgnored() {
        // Arrange: an int[] (primitive array) cannot contain references
        int[] primitives = new int[] { 1, 2, 3 };
        // Act
        writer.traceReferences(primitives);
        // Assert: no entries should be added to the tracking maps
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.isEmpty(), "visited map should stay empty for primitive arrays");
        assertTrue(referenced.isEmpty(), "referenced map should stay empty for primitive arrays");
    }

    @Test
    void traceReferences_collectionAndMap_areTraversed() {
        // Arrange
        TestNode shared = new TestNode(null);
        java.util.Map<Object, Object> map = new java.util.HashMap<>();
        map.put("key", shared);
        java.util.List<Object> list = new java.util.ArrayList<>();
        list.add(map);
        // second reference to the same object
        list.add(shared);
        // Act
        writer.traceReferences(list);
        // Assert
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.containsKey(shared), "shared node must be visited");
        assertTrue(referenced.containsKey(shared), "shared node must be marked as referenced");
        Long id = visited.get(shared);
        assertNotNull(id, "id for shared node must not be null");
        assertNotEquals(0L, id.longValue(), "shared node id should be non‑zero because it is referenced more than once");
    }

    /**
     * When the root object is {@code null} the method should return immediately
     * without populating any internal maps.
     */
    @Test
    void testTraceReferences_NullRoot() {
        // Act
        writer.traceReferences(null);
        // Assert
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.isEmpty(), "Visited map must be empty for a null root");
        assertTrue(referenced.isEmpty(), "Referenced map must be empty for a null root");
    }

    /**
     * Close the underlying stream – a no‑op for the test harness.
     */
    @Override
    public void close() {
        // No resources to release for the simplified implementation.
    }
}
