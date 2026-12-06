import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonWriter;

@ExtendWith(MockitoExtension.class)
class JsonWriter_traceReferences_Test {

    private ByteArrayOutputStream out;

    private TestableJsonWriter writer;

    /* --------------------------------------------------------------------- */
    private static class Simple {

        int x = 42;
    }

    private static class SimplePojo {
    }

    private static class SelfRef {

        SelfRef self;
    }

    private static class Container {

        SimplePojo inner;

        Container(SimplePojo p) {
            this.inner = p;
        }
    }

    private static class Node {

        Node next;
    }

    /**
     * Subclass that makes {@code traceReferences} visible and allows us to
     * inject a mocked {@link WriteOptions} or override processing methods.
     */
    private static class TestableJsonWriter extends JsonWriter {

        TestableJsonWriter(ByteArrayOutputStream out) {
            super(out);
        }

        /**
         * Expose the protected method for the tests.
         */
        void invokeTrace(Object root) {
            super.traceReferences(root);
        }

        /**
         * Helper to replace the private {@code writeOptions} field via reflection.
         */
        void setWriteOptions(WriteOptions opts) {
            try {
                Field f = JsonWriter.class.getDeclaredField("writeOptions");
                f.setAccessible(true);
                f.set(this, opts);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Accessor for the private {@code objVisited} map.
         */
        @SuppressWarnings("unchecked")
        public Map<Object, Long> getObjVisited() {
            try {
                Field f = JsonWriter.class.getDeclaredField("objVisited");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Accessor for the private {@code objsReferenced} map.
         */
        @SuppressWarnings("unchecked")
        public Map<Object, Long> getObjsReferenced() {
            try {
                Field f = JsonWriter.class.getDeclaredField("objsReferenced");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    class ArraySpyWriter extends TestableJsonWriter {

        Object capturedArray;

        Deque<Object> capturedStack;

        ArraySpyWriter(ByteArrayOutputStream out) {
            super(out);
        }

//         @Override
//         protected void processArray(Object array, Deque<Object> stack) {
//             capturedArray = array;
//             capturedStack = new ArrayDeque<>(stack);
//         }
    }

    class JsonObjSpyWriter extends TestableJsonWriter {

        JsonObject capturedObj;

        Deque<Object> capturedStack;

        JsonObjSpyWriter(ByteArrayOutputStream out) {
            super(out);
        }

//         @Override
//         protected void processJsonObject(JsonObject jsonObj, Deque<Object> stack) {
//             capturedObj = jsonObj;
//             capturedStack = new ArrayDeque<>(stack);
//         }
    }

    class MapSpyWriter extends TestableJsonWriter {

        Map<?, ?> capturedMap;

        Deque<Object> capturedStack;

        MapSpyWriter(ByteArrayOutputStream out) {
            super(out);
        }

//         @Override
//         protected void processMap(Map<?, ?> map, Deque<Object> stack) {
//             capturedMap = map;
//             capturedStack = new ArrayDeque<>(stack);
//         }
    }

    class CollSpyWriter extends TestableJsonWriter {

        Collection<?> capturedColl;

        Deque<Object> capturedStack;

        CollSpyWriter(ByteArrayOutputStream out) {
            super(out);
        }

//         @Override
//         protected void processCollection(Collection<?> collection, Deque<Object> stack) {
//             capturedColl = collection;
//             capturedStack = new ArrayDeque<>(stack);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        writer = new TestableJsonWriter(out);
    }

    @AfterEach
    void teardownAfterEach() {
        try {
            writer.close();
        } catch (Exception ignored) {
        }
        out = null;
        writer = null;
    }

    @Test
    void traceReferences_nullRoot_doesNotPopulateMaps() {
        writer.invokeTrace(null);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.isEmpty(), "Visited map should be empty for null root");
        assertTrue(referenced.isEmpty(), "Referenced map should be empty for null root");
    }

    @Test
    void traceReferences_simpleObject_populatesVisitedWithZeroOnly() {
        SimplePojo simple = new SimplePojo();
        writer.invokeTrace(simple);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertEquals(1, visited.size(), "Exactly one entry should be recorded for the simple object");
        assertEquals(Long.valueOf(0L), visited.get(simple), "The object should be stored with ZERO (0) as its id");
        assertTrue(referenced.isEmpty(), "No objects should be in the referenced map");
    }

    @Test
    void traceReferences_cyclicGraph_marksFirstNodeAsReferenced() {
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        // creates a cycle
        b.next = a;
        writer.invokeTrace(a);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertEquals(2, visited.size(), "Both nodes should appear in the visited map");
        assertTrue(referenced.containsKey(a), "Node 'a' should be present in the referenced map");
        assertEquals(Long.valueOf(1L), referenced.get(a), "First generated reference id should be 1");
        assertFalse(referenced.containsKey(b), "Node 'b' should not be present in the referenced map");
        assertEquals(Long.valueOf(0L), visited.get(b), "Node 'b' should still have ZERO as its id");
    }

    @Test
    void traceReferences_arrayWithDuplicateReferences_detectsReference() {
        Simple shared = new Simple();
        Object[] array = new Object[] { shared, shared };
        writer.invokeTrace(array);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.containsKey(array), "Array should be present in the visited map");
        assertTrue(referenced.containsKey(shared), "The duplicated object should be in the referenced map");
        assertEquals(Long.valueOf(1L), referenced.get(shared), "Reference id for the duplicated object should be 1");
    }

    @Test
    void traceReferences_collectionWithDuplicateReferences_detectsReference() {
        Simple shared = new Simple();
        List<Object> list = new ArrayList<>();
        list.add(shared);
        // duplicate reference
        list.add(shared);
        writer.invokeTrace(list);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.containsKey(list), "Collection should be present in the visited map");
        assertTrue(referenced.containsKey(shared), "Duplicated element should be in the referenced map");
        assertEquals(Long.valueOf(1L), referenced.get(shared), "Reference id for the duplicated element should be 1");
    }

    @Test
    void traceReferences_mapWithDuplicateValues_detectsReference() {
        Simple shared = new Simple();
        Map<String, Simple> map = new HashMap<>();
        map.put("first", shared);
        // same value instance
        map.put("second", shared);
        writer.invokeTrace(map);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.containsKey(map), "Map should be present in the visited map");
        assertTrue(referenced.containsKey(shared), "Duplicated map value should be in the referenced map");
        assertEquals(Long.valueOf(1L), referenced.get(shared), "Reference id for the duplicated value should be 1");
    }

    @Test
    void traceReferences_nonReferenceableRoot_skipsTracking() {
        WriteOptions mockOpts = mock(WriteOptions.class);
        when(mockOpts.isNonReferenceableClass(String.class)).thenReturn(true);
        writer.setWriteOptions(mockOpts);
        writer.invokeTrace("simple string");
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertTrue(visited.isEmpty(), "Visited map must stay empty for non‑referenceable root");
        assertTrue(referenced.isEmpty(), "Referenced map must stay empty for non‑referenceable root");
    }

    @Test
    void traceReferences_referenceableSimpleObject_visitsOnce() {
        SimplePojo pojo = new SimplePojo();
        writer.invokeTrace(pojo);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertEquals(1, visited.size(), "Exactly one object should be visited");
        assertEquals(Long.valueOf(0L), visited.get(pojo), "The POJO should be stored with ZERO");
        assertTrue(referenced.isEmpty(), "No references should be recorded");
    }

    @Test
    void traceReferences_selfReferencingObject_detectsSelfReference() {
        SelfRef self = new SelfRef();
        // self‑reference
        self.self = self;
        writer.invokeTrace(self);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertEquals(1, visited.size(), "Only the self‑referencing object should be visited");
        assertEquals(Long.valueOf(1L), visited.get(self), "After second encounter the id should be 1");
        assertEquals(Long.valueOf(1L), referenced.get(self), "The object should also appear in referenced map");
    }

    @Test
    void traceReferences_arrayRoot_delegatesToProcessArray() {
        ArraySpyWriter spy = new ArraySpyWriter(out);
        Object[] root = new Object[] { "a", 123 };
        spy.invokeTrace(root);
        assertSame(root, spy.capturedArray, "processArray should receive the original array");
        assertEquals(2, spy.capturedStack.size(), "Stack should contain both array elements");
        assertTrue(spy.capturedStack.containsAll(Arrays.asList("a", 123)), "Stack must contain the array's contents");
    }

    @Test
    void traceReferences_jsonObjectRoot_delegatesToProcessJsonObject() {
        JsonObject mockJson = mock(JsonObject.class);
        when(mockJson.put(anyString(), any())).thenReturn(mockJson);
        JsonObjSpyWriter spy = new JsonObjSpyWriter(out);
        spy.invokeTrace(mockJson);
        assertSame(mockJson, spy.capturedObj, "processJsonObject should receive the JsonObject instance");
        assertTrue(spy.capturedStack.isEmpty(), "Stack should be empty after processing JsonObject");
    }

    @Test
    void traceReferences_mapRoot_delegatesToProcessMap() {
        MapSpyWriter spy = new MapSpyWriter(out);
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        spy.invokeTrace(map);
        assertSame(map, spy.capturedMap, "processMap should receive the original map");
        assertEquals(4, spy.capturedStack.size(), "Stack must contain both keys and values");
        assertTrue(spy.capturedStack.containsAll(Arrays.asList("one", "two", 1, 2)), "Stack should contain all map entries");
    }

    @Test
    void traceReferences_collectionRoot_delegatesToProcessCollection() {
        CollSpyWriter spy = new CollSpyWriter(out);
        List<String> list = Arrays.asList("x", "y");
        spy.invokeTrace(list);
        assertSame(list, spy.capturedColl, "processCollection should receive the original collection");
        assertEquals(2, spy.capturedStack.size(), "Stack must contain the two collection elements");
        assertTrue(spy.capturedStack.containsAll(list), "Stack must contain the collection's elements");
    }

    @Test
    void traceReferences_referenceableObjectWithFields_visitsNestedObjects() {
        SimplePojo inner = new SimplePojo();
        Container container = new Container(inner);
        writer.invokeTrace(container);
        Map<Object, Long> visited = writer.getObjVisited();
        Map<Object, Long> referenced = writer.getObjsReferenced();
        assertEquals(2, visited.size(), "Both container and inner POJO should be visited");
        assertEquals(Long.valueOf(0L), visited.get(container), "Container should have ZERO");
        assertEquals(Long.valueOf(0L), visited.get(inner), "Inner POJO should have ZERO");
        assertTrue(referenced.isEmpty(), "No object should be referenced more than once");
    }

    @Test
    void traceReferences_nullElementInArray_throwsNullPointerException() {
        Object[] arr = new Object[] { null };
        assertThrows(NullPointerException.class, () -> writer.invokeTrace(arr), "Processing an array containing null must throw NPE");
    }

    @Test
    void traceReferences_nullElementInCollection_throwsNullPointerException() {
        List<Object> list = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> writer.invokeTrace(list), "Processing a collection containing null must throw NPE");
    }

    @Test
    void traceReferences_nullValueInMap_throwsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("key", null);
        assertThrows(NullPointerException.class, () -> writer.invokeTrace(map), "Processing a map with a null value must throw NPE");
    }

    @Test
    void traceReferences_nullWriteOptions_throwsNullPointerException() {
        writer.setWriteOptions(null);
        SimplePojo pojo = new SimplePojo();
        assertThrows(NullPointerException.class, () -> writer.invokeTrace(pojo), "Calling traceReferences when writeOptions is null must throw NPE");
    }
}