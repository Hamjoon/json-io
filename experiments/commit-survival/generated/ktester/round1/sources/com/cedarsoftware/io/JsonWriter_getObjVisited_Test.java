import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjVisited_Test {

    private ByteArrayOutputStream baos;

//     private JsonWriter writer;

    class Person {

        String name;

        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    class Node {

        String name;

        Node partner;

        Node(String name) {
            this.name = name;
        }
    }

    /* Simple POJO used by several tests */
//     class Person {

        String name;

        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

//     class Node {

        String name;

        Node partner;

        Node(String name) {
            this.name = name;
        }
    }

//     class Person {

        String name;

        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

//     class Node {

        String name;

        Node partner;

        Node(String name) {
            this.name = name;
        }
    }

    /* Simple POJO used by several tests */
    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
//         writer = new JsonWriter(baos);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the writer is closed after each test to release the underlying stream.
        writer.close();
    }

    @Test
    void testInitialObjVisitedIsEmpty() {
        Map<Object, Long> visited = writer.getObjVisited();
        assertNotNull(visited, "objVisited map should never be null");
        assertTrue(visited.isEmpty(), "objVisited map should be empty before any write");
    }

    @Test
    void testObjVisitedAfterWritingSingleObject() {
        String testString = "hello world";
        // Write a single object
        writer.write(testString);
        Map<Object, Long> visited = writer.getObjVisited();
        assertEquals(1, visited.size(), "objVisited should contain exactly one entry after writing one object");
        assertTrue(visited.containsKey(testString), "objVisited should contain the written object as a key");
        Long id = visited.get(testString);
        assertNotNull(id, "The stored id for the object should not be null");
        assertTrue(id >= 0, "The stored id should be a non‑negative number");
    }

    @Test
    void testObjVisitedTracksIdentityNotEquality() {
        // Two distinct String instances with the same content
        String a = new String("duplicate");
        String b = new String("duplicate");
        // Write both objects
        writer.write(a);
        writer.write(b);
        Map<Object, Long> visited = writer.getObjVisited();
        assertEquals(2, visited.size(), "objVisited should treat distinct instances as separate keys");
        assertTrue(visited.containsKey(a), "First instance should be present");
        assertTrue(visited.containsKey(b), "Second instance should be present");
        assertNotEquals(visited.get(a), visited.get(b), "Each instance should receive a unique id");
    }

    @Test
    @DisplayName("Basic functionality – inserting a sample object directly")
    void testGetObjVisitedDirectInsertion() {
        Map<Object, Long> visited = writer.getObjVisited();
        // Insert a sample object manually
        Object sample = new Object();
        visited.put(sample, 1L);
        // The same map instance must reflect the entry
        assertEquals(1, visited.size(), "Map should contain exactly one entry after manual insertion");
        assertTrue(visited.containsKey(sample), "Inserted key must be present");
        assertEquals(1L, visited.get(sample), "Inserted value must be retained");
    }

    @Test
    @DisplayName("Basic functionality – IdentityHashMap treats equal but distinct keys separately")
    void testIdentityHashMapWithEqualValues() {
        Map<Object, Long> visited = writer.getObjVisited();
        Integer key1 = new Integer(5);
        // same value, different instance
        Integer key2 = new Integer(5);
        visited.put(key1, 1L);
        visited.put(key2, 2L);
        assertEquals(2, visited.size(), "Both distinct Integer instances should be stored");
        assertTrue(visited.containsKey(key1));
        assertTrue(visited.containsKey(key2));
        assertNotEquals(visited.get(key1), visited.get(key2), "Values must be different for distinct keys");
    }

    @Test
    @DisplayName("Null key handling – IdentityHashMap permits null")
    void testNullKeyHandling() {
        Map<Object, Long> visited = writer.getObjVisited();
        visited.put(null, 1L);
        assertEquals(1, visited.size(), "Map should contain one entry after inserting null key");
        assertTrue(visited.containsKey(null), "Null key must be present");
        assertEquals(1L, visited.get(null), "Value for null key must be correct");
    }

    @Test
    @DisplayName("Map identity across multiple calls – same instance returned")
    void testMapIdentityAcrossCalls() {
        Map<Object, Long> firstCall = writer.getObjVisited();
        Map<Object, Long> secondCall = writer.getObjVisited();
        assertSame(firstCall, secondCall, "Both calls must return the exact same map instance");
    }

    @Test
    @DisplayName("After serialization of a simple POJO – map contains the root object")
    void testVisitedAfterSimpleObjectSerialization() {
        // Simple POJO
        class Person {

            String name;

            int age;

            Person(String name, int age) {
                this.name = name;
                this.age = age;
            }
        }
        Person p = new Person("Alice", 30);
        writer.write(p);
        Map<Object, Long> visited = writer.getObjVisited();
        // The root object must be present with an ID >= 1
        assertTrue(visited.containsKey(p), "Visited map must contain the serialized POJO");
        Long id = visited.get(p);
        assertNotNull(id, "ID for the POJO must not be null");
        assertTrue(id >= 1, "ID should be a positive number");
    }

    @Test
    @DisplayName("After serialization of a cyclic graph – both objects are recorded")
    void testVisitedAfterCyclicGraphSerialization() {
        // Simple cyclic pair
        class Node {

            String name;

            Node partner;

            Node(String name) {
                this.name = name;
            }
        }
        Node a = new Node("A");
        Node b = new Node("B");
        a.partner = b;
        // creates a cycle
        b.partner = a;
        writer.write(a);
        Map<Object, Long> visited = writer.getObjVisited();
        assertTrue(visited.containsKey(a), "Root node should be recorded");
        assertTrue(visited.containsKey(b), "Partner node should be recorded");
        assertNotEquals(visited.get(a), visited.get(b), "Each distinct object must receive a unique ID");
    }

    @Test
    @DisplayName("Removal via the returned map reflects internal state")
    void testRemovalReflectsInternalState() {
        Map<Object, Long> visited = writer.getObjVisited();
        Object obj = new Object();
        visited.put(obj, 1L);
        assertTrue(visited.containsKey(obj), "Object must be present before removal");
        // Remove through the map reference
        visited.remove(obj);
        assertFalse(visited.containsKey(obj), "Object must be absent after removal");
        // Verify that a fresh call sees the same state
        Map<Object, Long> secondReference = writer.getObjVisited();
        assertFalse(secondReference.containsKey(obj), "Subsequent call must reflect removal");
    }

    @Test
    @DisplayName("Duplicate object write does not create a new entry")
    void testDuplicateWriteDoesNotCreateNewEntry() {
        String payload = "duplicate payload";
        writer.write(payload);
        int sizeAfterFirstWrite = writer.getObjVisited().size();
        writer.write(payload);
        int sizeAfterSecondWrite = writer.getObjVisited().size();
        assertEquals(1, sizeAfterFirstWrite, "First write should result in a single entry");
        assertEquals(sizeAfterFirstWrite, sizeAfterSecondWrite, "Writing the same instance again must not increase map size");
    }
}