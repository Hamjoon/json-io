package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjsReferenced_Test {

    private ByteArrayOutputStream out;

    private JsonWriter writer;

    /**
     * Simple POJO used to create a cyclic reference graph.
     */
    private static class Node {

        String name;

        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    /**
     * Simple POJO used for the "simple POJO" test case.
     */
    private static class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        // JsonWriter tracks references by default; no special options are required for these tests.
        writer = new JsonWriter(out);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Verify that a newly created JsonWriter has an empty reference map.
     */
    @Test
    void testInitialObjsReferencedIsEmpty() {
        Map<Object, Long> refs = writer.getObjsReferenced();
        assertNotNull(refs, "Reference map should never be null");
        assertTrue(refs.isEmpty(), "Reference map should be empty before any write operation");
    }

    /**
     * Verify that after writing a cyclic object graph the reference map contains
     * entries for each distinct object that was visited.
     */
    @Test
    void testObjsReferencedAfterWritingCyclicGraph() {
        // Build a simple cyclic graph: a -> b -> a
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a;
        // Perform the write – this will populate the internal reference map.
        writer.write(a);
        writer.flush();
        Map<Object, Long> refs = writer.getObjsReferenced();
        // The map should contain both nodes (the writer assigns IDs to each distinct object)
        assertEquals(2, refs.size(), "Reference map should contain exactly two entries for the two nodes");
        assertTrue(refs.containsKey(a), "Reference map should contain the first node");
        assertTrue(refs.containsKey(b), "Reference map should contain the second node");
        // The IDs should be positive and distinct
        Long idA = refs.get(a);
        Long idB = refs.get(b);
        assertNotNull(idA, "ID for node A should not be null");
        assertNotNull(idB, "ID for node B should not be null");
        assertTrue(idA > 0, "ID for node A should be positive");
        assertTrue(idB > 0, "ID for node B should be positive");
        assertNotEquals(idA, idB, "IDs for distinct objects should differ");
    }

    /**
     * Verify that after writing a simple POJO the reference map contains exactly one entry:
     * the POJO instance itself, mapped to a generated positive identifier.
     */
    @Test
    void testObjsReferencedAfterWritingSimplePojo() throws Exception {
        // Arrange: a simple POJO with a couple of fields.
        Person person = new Person("John", 30);
        // Act: serialise the POJO. The write operation populates the internal reference map.
        writer.write(person);
        writer.flush();
        // Assert: the map should contain a single entry for the Person instance.
        Map<Object, Long> refs = writer.getObjsReferenced();
        assertEquals(1, refs.size(), "Reference map should contain exactly one entry after writing a single POJO");
        assertTrue(refs.containsKey(person), "Reference map must contain the Person instance as a key");
        Long id = refs.get(person);
        assertNotNull(id, "Identifier for the Person instance must not be null");
        assertTrue(id > 0, "Identifier should be a positive number");
    }
}
