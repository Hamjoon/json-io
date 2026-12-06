package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_traceReferences_Test {

    private JsonWriter writer;

    private ByteArrayOutputStream out;

    /**
     * Simple POJO used for reference‑tracking tests.
     */
    static class TestNode {

        Object child;

        TestNode(Object child) {
            this.child = child;
        }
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
}
