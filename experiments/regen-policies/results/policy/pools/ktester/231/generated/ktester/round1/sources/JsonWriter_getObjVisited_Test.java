package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjVisited_Test {

    private ByteArrayOutputStream baos;

    private TestableJsonWriter writer;

    /**
     * Simple subclass that makes the protected {@code getObjVisited()} method public for testing.
     */
    private static class TestableJsonWriter extends JsonWriter {

        TestableJsonWriter(ByteArrayOutputStream out) {
            super(out);
        }

        /**
         * Exposes the protected map so the test can inspect it.
         */
        public Map<Object, Long> getObjVisitedPublic() {
            return super.getObjVisited();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        writer = new TestableJsonWriter(baos);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer is closed after each test to release the underlying stream.
        writer.close();
    }

    @Test
    void testInitialObjVisitedIsEmpty() {
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        assertNotNull(visited, "The visited map should never be null");
        assertTrue(visited.isEmpty(), "The visited map should be empty before any write operation");
    }

    @Test
    void testObjVisitedAfterWrite() {
        Object sample = new Object();
        // Write a simple object; JsonWriter will record it in the visited map.
        writer.write(sample);
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        assertNotNull(visited, "Visited map must be non‑null after write");
        assertFalse(visited.isEmpty(), "Visited map should contain entries after writing an object");
        assertTrue(visited.containsKey(sample), "Visited map should contain the written object as a key");
        Long id = visited.get(sample);
        assertNotNull(id, "The identifier stored for the object should not be null");
        assertTrue(id > 0, "The identifier should be a positive number");
    }

    @Test
    void testGetObjVisitedReturnsSameInstanceOnSuccessiveCalls() {
        Map<Object, Long> first = writer.getObjVisitedPublic();
        Map<Object, Long> second = writer.getObjVisitedPublic();
        assertSame(first, second, "Successive calls must return the identical Map instance");
    }

    @Test
    void testObjVisitedAfterWriteObject() {
        Object sample = new Object();
        // Write a simple object; JsonWriter will record it in the visited map.
        writer.write(sample);
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        assertNotNull(visited, "Visited map must be non‑null after write");
        assertFalse(visited.isEmpty(), "Visited map should contain entries after writing an object");
        assertTrue(visited.containsKey(sample), "Visited map should contain the written object as a key");
        Long id = visited.get(sample);
        assertNotNull(id, "The identifier stored for the object should not be null");
        assertTrue(id > 0, "The identifier should be a positive number");
    }

    @Test
    void testObjVisitedAfterWriteString() {
        // ensure a distinct instance
        String text = new String("test");
        writer.write(text);
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        assertTrue(visited.containsKey(text), "String instance should be tracked in objVisited");
        Long id = visited.get(text);
        assertNotNull(id, "String entry must have a non‑null identifier");
        assertTrue(id > 0, "Identifier for String should be positive");
    }

    @Test
    void testIdentitySemanticsWithTwoDistinctIntegers() {
        Integer i1 = new Integer(5);
        // distinct object with same value
        Integer i2 = new Integer(5);
        writer.write(i1);
        writer.write(i2);
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        assertEquals(2, visited.size(), "Both distinct Integer objects should be recorded separately");
        assertTrue(visited.containsKey(i1), "First Integer instance must be present");
        assertTrue(visited.containsKey(i2), "Second Integer instance must be present");
        assertNotEquals(visited.get(i1), visited.get(i2), "Each entry should have its own identifier");
    }

    @Test
    void testLookupWithEqualButNonIdenticalKeyReturnsNull() {
        Integer original = new Integer(5);
        writer.write(original);
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        // A new Integer with the same value is *equal* but not *identical*.
        Integer equalButDifferent = new Integer(5);
        assertNull(visited.get(equalButDifferent), "IdentityHashMap should not return a value for a key that is equal but not the same instance");
    }

    @Test
    void testExternalClearEmptiesInternalMap() {
        Object obj = new Object();
        writer.write(obj);
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        assertFalse(visited.isEmpty(), "Map should contain an entry before clear");
        // external modification
        visited.clear();
        Map<Object, Long> visitedAfterClear = writer.getObjVisitedPublic();
        assertTrue(visitedAfterClear.isEmpty(), "Clearing the returned map must empty the internal map");
    }

    @Test
    void testExternalAddEntryIsReflectedInternally() {
        Map<Object, Long> visited = writer.getObjVisitedPublic();
        Object externalKey = new Object();
        // external modification
        visited.put(externalKey, 999L);
        Map<Object, Long> visitedAgain = writer.getObjVisitedPublic();
        assertTrue(visitedAgain.containsKey(externalKey), "Externally added key must be present");
        assertEquals(999L, visitedAgain.get(externalKey), "Externally added value must be retained");
    }

    @Test
    void testFlushDoesNotAlterObjVisited() throws IOException {
        Object obj = new Object();
        writer.write(obj);
        Map<Object, Long> beforeFlush = writer.getObjVisitedPublic();
        int sizeBefore = beforeFlush.size();
        // flush should be a no‑op for the map
        writer.flush();
        Map<Object, Long> afterFlush = writer.getObjVisitedPublic();
        assertEquals(sizeBefore, afterFlush.size(), "Flush must not change the number of entries");
        assertSame(beforeFlush, afterFlush, "Flush must not replace the internal map instance");
    }

    @Test
    void testCloseDoesNotClearObjVisited() throws IOException {
        Object obj = new Object();
        writer.write(obj);
        Map<Object, Long> beforeClose = writer.getObjVisitedPublic();
        int sizeBefore = beforeClose.size();
        // close should not clear the map
        writer.close();
        Map<Object, Long> afterClose = writer.getObjVisitedPublic();
        assertEquals(sizeBefore, afterClose.size(), "Close must not remove entries from the map");
        assertSame(beforeClose, afterClose, "Close must retain the same map instance");
    }

    @Test
    void testGetObjVisitedNeverReturnsNull() {
        assertNotNull(writer.getObjVisitedPublic(), "getObjVisited() must never return null");
    }
}
