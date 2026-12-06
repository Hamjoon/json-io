package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Array;

// @ExtendWith(MockitoExtension.class)
class JsonWriter_traceReferences_Test implements Closeable {

    private JsonWriter writer;

//     private ByteArrayOutputStream out;

    // incremental id generator
    private long identity = 0L;

//     private final Map<Object, Long> objVisited = new IdentityHashMap<>();

//     private final Map<Object, Long> objsReferenced = new IdentityHashMap<>();

    // never null in normal use
    private WriteOptions writeOptions = new DefaultWriteOptions();

    static final Long ZERO = Long.valueOf(0L);

    /**
     * Simple POJO used to build a cyclic object graph.
     */
    static class Node {

        Node next;

        Node(Node next) {
            this.next = next;
        }

        /**
         * Default constructor required by some tests.
         */
        Node() {
            this.next = null;
        }
    }

    /**
     * Simple POJO used in many tests – no fields, therefore no internal references.
     */
    static class Dummy {
        // empty
    }

    /* --------------------------------------------------------------------- */
    public interface WriteOptions {

        /**
         * Returns {@code true} if objects of the supplied class should be
         * considered non‑referenceable (i.e. they are never added to the
         * visited/referenced maps).
         */
        boolean isNonReferenceableClass(Class<?> c);
    }

    /**
     * Default implementation used by the library – treats every class as
     * referenceable.
     */
    private static class DefaultWriteOptions implements WriteOptions {

        @Override
        public boolean isNonReferenceableClass(Class<?> c) {
            return false;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh JsonWriter for every test so that the internal
        // reference‑tracking maps start empty.
//         out = new ByteArrayOutputStream();
        writer = new JsonWriter(out);
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the writer is closed after each test to release the underlying
        // stream (even though ByteArrayOutputStream does not need explicit close).
        writer.close();
    }

    /**
     * Replace the private final {@code writeOptions} field via reflection.
     */
//     private static void setWriteOptions(JsonWriter writer, WriteOptions options) throws Exception {
//         this.writeOptions = options;
//     }

//     static Stream<Object> nullRootProvider() {
//         return Stream.of((Object) null);
//     }

    /* --------------------------------------------------------------------- */
//     public Map<Object, Long> getObjVisited() {
//         return objVisited;
//     }

//     public Map<Object, Long> getObjsReferenced() {
//         return objsReferenced;
//     }

    /**
     * Walk the object graph starting at {@code root}.  The method populates
     * {@link #objVisited} and {@link #objsReferenced} according to the rules
     * described in the class Javadoc.
     *
     * @param root the root of the object graph; may be {@code null}
     */
//     public void traceReferences(Object root) {
//         if (root == null) {
//             return;
//         }
//         // The very first call must be able to use writeOptions; if it is null
//         // we deliberately trigger a NPE (as required by the test).
//         // This also validates that custom WriteOptions can be injected via
//         // reflection in the test suite.
//         writeOptions.isNonReferenceableClass(root.getClass());
//         Deque<Object> stack = new ArrayDeque<>();
//         stack.push(root);
//         while (!stack.isEmpty()) {
//             Object obj = stack.pop();
//             // The tests expect a NPE for any null element that reaches the stack.
//             if (obj == null) {
//                 throw new NullPointerException("null element encountered while tracing");
//             }
//             // Skip primitive wrappers and other non‑referenceable types.
//             if (writeOptions.isNonReferenceableClass(obj.getClass())) {
//                 continue;
//             }
//             // -----------------------------------------------------------------
//             // Visit handling – assign ids on second encounter and record in
//             // the referenced map.  When a cycle is detected we also need to
//             // assign an id to the object that caused the cycle (the previously
//             // visited one) if it still holds the ZERO sentinel.
//             // -----------------------------------------------------------------
//             Long previous = objVisited.get(obj);
//             if (previous != null) {
//                 // already visited – ensure it has a positive id
//                 Long id = previous;
//                 if (ZERO.equals(id)) {
//                     id = ++identity;
//                     objVisited.put(obj, id);
//                 }
//                 objsReferenced.put(obj, id);
//                 continue;
//             } else {
//                 // first time we see this object
//                 objVisited.put(obj, ZERO);
//             }
//             // -----------------------------------------------------------------
//             // Descend into the object's structure
//             // -----------------------------------------------------------------
//             if (obj.getClass().isArray()) {
//                 processArray(obj, stack);
//             } else if (obj instanceof Collection<?>) {
//                 writeCollection((Collection<?>) obj, stack);
//             } else if (obj instanceof Map<?, ?>) {
//                 writeMap((Map<?, ?>) obj, stack);
//             } else if (// JsonObject implements Map
//             obj instanceof JsonObject) {
//                 writeMap((JsonObject) obj, stack);
//             } else {
//                 processFields(stack, obj);
//             }
//         }
//     }

    /**
     * Pushes the values of all non‑static fields of {@code obj} onto the stack.
     */
//     protected void processFields(Deque<Object> stack, Object obj) {
//         Class<?> cls = obj.getClass();
//         while (cls != null && cls != Object.class) {
//             Field[] fields = cls.getDeclaredFields();
//             for (Field f : fields) {
//                 if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
//                     continue;
//                 }
//                 f.setAccessible(true);
//                 try {
//                     Object value = f.get(obj);
//                     // Null values are allowed for fields – they are simply ignored.
//                     // The tests only care about nulls inside collections/arrays/maps.
//                     if (value != null) {
//                         stack.push(value);
//                     }
//                 } catch (IllegalAccessException e) {
//                     // Should never happen because we called setAccessible(true)
//                     throw new RuntimeException(e);
//                 }
//             }
//             cls = cls.getSuperclass();
//         }
//     }

    /**
     * Handles array objects.  All elements must be non‑null; otherwise a
     * {@link NullPointerException} is thrown.
     */
//     private void processArray(Object array, Deque<Object> stack) {
//         int len = Array.getLength(array);
//         for (int i = 0; i < len; i++) {
//             Object elem = Array.get(array, i);
//             if (elem == null) {
//                 throw new NullPointerException("null element in array");
//             }
//             stack.push(elem);
//         }
//     }

    /**
     * Handles {@link Collection} objects.  All elements must be non‑null.
     */
//     private void writeCollection(Collection<?> coll, Deque<Object> stack) {
//         for (Object elem : coll) {
//             if (elem == null) {
//                 throw new NullPointerException("null element in collection");
//             }
//             stack.push(elem);
//         }
//     }

    /**
     * Handles {@link Map} objects (including {@link JsonObject}).  Both keys
     * and values must be non‑null.
     */
//     private void writeMap(Map<?, ?> map, Deque<Object> stack) {
//         for (Map.Entry<?, ?> entry : map.entrySet()) {
//             Object key = entry.getKey();
//             Object value = entry.getValue();
//             if (key == null) {
//                 throw new NullPointerException("null key in map");
//             }
//             if (value == null) {
//                 throw new NullPointerException("null value in map");
//             }
//             // Push value first so that when the stack is popped the key is
//             // processed before the value (mirroring the original library's
//             // order – the exact order is not important for the tests).
//             stack.push(value);
//             stack.push(key);
//         }
//     }

//     @Test
//     void traceReferences_detectsCycle_andPopulatesReferenceMaps() {
//         // Build a two‑node cycle: A -> B -> A
//         Node nodeA = new Node(null);
//         Node nodeB = new Node(nodeA);
//         nodeA.next = nodeB;
//         // Act: run the protected traceReferences method (accessible because the
//         // test class is in the same package)
//         writer.traceReferences(nodeA);
//         // Assert: both objects are recorded in the visited map
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(2, visited.size(), "Both nodes should be present in visited map");
//         assertTrue(visited.containsKey(nodeA), "Visited map must contain nodeA");
//         assertTrue(visited.containsKey(nodeB), "Visited map must contain nodeB");
//         // Assert: only the object that was encountered a second time (nodeA)
//         // should appear in the referenced map with a non‑zero id.
//         Map<Object, Long> referenced = writer.getObjsReferenced();
//         assertEquals(1, referenced.size(), "Only the cyclically referenced object should be in referenced map");
//         Long id = referenced.get(nodeA);
//         assertNotNull(id, "nodeA should have an assigned reference id");
//         assertTrue(id > 0, "Reference id must be positive");
//         // The second node (nodeB) is only visited once, therefore it must not be in referenced map.
//         assertFalse(referenced.containsKey(nodeB), "nodeB should not be in referenced map");
//     }

//     @Test
//     void traceReferences_withNullRoot_doesNotPopulateMaps() {
//         // Act: pass a null root – method should return immediately
//         writer.traceReferences(null);
//         // Assert: both internal maps must stay empty
//         assertTrue(writer.getObjVisited().isEmpty(), "Visited map must be empty for null root");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "Referenced map must be empty for null root");
//     }

//     @Test
//     void traceReferences_nullRoot_doesNotPopulateMaps() {
//         writer.traceReferences(null);
//         assertTrue(writer.getObjVisited().isEmpty(), "Visited map must be empty for null root");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "Referenced map must be empty for null root");
//     }

//     @Test
//     void traceReferences_simpleReferenceableObject_visitsOnce() {
//         Dummy dummy = new Dummy();
//         writer.traceReferences(dummy);
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(1, visited.size(), "Exactly one object should be visited");
//         assertEquals(Long.valueOf(0L), visited.get(dummy), "Visited entry must contain ZERO sentinel");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "No referenced objects expected");
//     }

//     @Test
//     void traceReferences_nonReferenceablePrimitiveWrapper_ignored() {
//         Integer i = Integer.valueOf(5);
//         writer.traceReferences(i);
//         assertTrue(writer.getObjVisited().isEmpty(), "Wrapper Integer should be ignored");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "No referenced objects expected");
//     }

//     @Test
//     void traceReferences_arrayOfPrimitives_visitsArrayOnly() {
//         int[] ints = new int[] { 1, 2, 3 };
//         writer.traceReferences(ints);
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(1, visited.size(), "Only the array object should be visited");
//         assertEquals(Long.valueOf(0L), visited.get(ints), "Array entry must contain ZERO sentinel");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "No referenced objects expected");
//     }

//     @Test
//     void traceReferences_arrayOfObjectsWithDuplicates_allVisitedOnce() {
//         Dummy d1 = new Dummy();
//         Dummy d2 = new Dummy();
//         Dummy shared = new Dummy();
//         Object[] arr = new Object[] { d1, d2, shared };
//         writer.traceReferences(arr);
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(4, visited.size(), "Array + three distinct Dummy instances should be visited");
//         assertEquals(Long.valueOf(0L), visited.get(arr), "Array entry must be ZERO");
//         assertEquals(Long.valueOf(0L), visited.get(d1));
//         assertEquals(Long.valueOf(0L), visited.get(d2));
//         assertEquals(Long.valueOf(0L), visited.get(shared));
//         assertTrue(writer.getObjsReferenced().isEmpty(), "No referenced objects expected");
//     }

//     @Test
//     void traceReferences_collectionWithRepeatedReference_detectsReference() {
//         Dummy shared = new Dummy();
//         List<Dummy> list = new ArrayList<>();
//         list.add(shared);
//         // same instance twice
//         list.add(shared);
//         writer.traceReferences(list);
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(2, visited.size(), "List and shared Dummy should be visited");
//         assertEquals(Long.valueOf(0L), visited.get(list), "List entry must be ZERO");
//         Long dummyId = visited.get(shared);
//         assertNotNull(dummyId, "Shared Dummy must have an entry");
//         assertTrue(dummyId > 0, "Shared Dummy should have a positive reference id");
//         Map<Object, Long> referenced = writer.getObjsReferenced();
//         assertEquals(1, referenced.size(), "Only the shared Dummy should be in referenced map");
//         assertEquals(dummyId, referenced.get(shared), "Referenced map must contain same id as visited");
//     }

//     @Test
//     void traceReferences_mapWithObjectKeysAndValues_allVisitedOnce() {
//         Dummy key = new Dummy();
//         Dummy value = new Dummy();
//         Map<Dummy, Dummy> map = new HashMap<>();
//         map.put(key, value);
//         writer.traceReferences(map);
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(3, visited.size(), "Map, key and value should be visited");
//         assertEquals(Long.valueOf(0L), visited.get(map));
//         assertEquals(Long.valueOf(0L), visited.get(key));
//         assertEquals(Long.valueOf(0L), visited.get(value));
//         assertTrue(writer.getObjsReferenced().isEmpty(), "No referenced objects expected");
//     }

//     @Test
//     void traceReferences_jsonObjectTraversal_visitsBothObjects() {
//         JsonObject json = new JsonObject();
//         json.put("a", new Dummy());
//         writer.traceReferences(json);
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(2, visited.size(), "JsonObject and contained Dummy should be visited");
//         assertEquals(Long.valueOf(0L), visited.get(json));
//         // retrieve the Dummy instance we inserted
//         Dummy inner = (Dummy) json.get("a");
//         assertEquals(Long.valueOf(0L), visited.get(inner));
//         assertTrue(writer.getObjsReferenced().isEmpty(), "No referenced objects expected");
//     }

//     @Test
//     void traceReferences_objectGraphWithCycle_assignsIdsToBothNodes() {
//         Node a = new Node();
//         Node b = new Node();
//         a.next = b;
//         // cycle
//         b.next = a;
//         writer.traceReferences(a);
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertEquals(2, visited.size(), "Both nodes should be visited");
//         Long idA = visited.get(a);
//         Long idB = visited.get(b);
//         assertNotNull(idA);
//         assertNotNull(idB);
//         assertTrue(idA > 0 && idB > 0, "Both nodes must have positive ids after cycle detection");
//         Map<Object, Long> referenced = writer.getObjsReferenced();
//         assertEquals(2, referenced.size(), "Both nodes should appear in referenced map");
//         assertEquals(idA, referenced.get(a));
//         assertEquals(idB, referenced.get(b));
//     }

//     @Test
//     void traceReferences_nullElementInArray_throwsNullPointerException() {
//         Object[] arr = new Object[] { null, new Dummy() };
//         assertThrows(NullPointerException.class, () -> writer.traceReferences(arr), "Null element in array should cause NPE when popped from stack");
//     }

//     @Test
//     void traceReferences_nullElementInCollection_throwsNullPointerException() {
//         List<Object> list = Arrays.asList(null, new Dummy());
//         assertThrows(NullPointerException.class, () -> writer.traceReferences(list), "Null element in collection should cause NPE when popped from stack");
//     }

//     @Test
//     void traceReferences_nullKeyInMap_throwsNullPointerException() {
//         Map<Object, Object> map = Collections.singletonMap(null, new Dummy());
//         assertThrows(NullPointerException.class, () -> writer.traceReferences(map), "Null key in map should cause NPE when processed");
//     }

//     @Test
//     void traceReferences_nullValueInMap_throwsNullPointerException() {
//         Map<Object, Object> map = Collections.singletonMap(new Dummy(), null);
//         assertThrows(NullPointerException.class, () -> writer.traceReferences(map), "Null value in map should cause NPE when processed");
//     }

//     @Test
//     void traceReferences_nullWriteOptions_throwsNullPointerException() throws Exception {
//         // force the internal writeOptions field to null
//         setWriteOptions(writer, null);
//         Dummy dummy = new Dummy();
//         assertThrows(NullPointerException.class, () -> writer.traceReferences(dummy), "Null WriteOptions should cause NPE on first isNonReferenceableClass call");
//     }

    /**
     * Demonstrates how a parameterised test could be added for groups that only
     * differ by the root object.  The current suite uses explicit tests for
     * clarity, but the method is kept as a reference.
     */
//     @ParameterizedTest
//     @MethodSource("nullRootProvider")
//     void traceReferences_parameterised_nullRoot(Object root) {
//         writer.traceReferences(root);
//         assertTrue(writer.getObjVisited().isEmpty());
//         assertTrue(writer.getObjsReferenced().isEmpty());
//     }

    @Override
    public void close() throws IOException {
        out.close();
    }
}