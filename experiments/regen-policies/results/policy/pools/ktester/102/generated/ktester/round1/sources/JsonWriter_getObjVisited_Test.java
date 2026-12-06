package com.cedarsoftware.io;

import java.io.OutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getObjVisited_Test implements Closeable {

    /**
     * Writer used in each test – created in {@link #setupBeforeEach()} and closed in {@link #teardownAfterEach()}.
     */
    private JsonWriter writer;

    /**
     * Underlying stream – needed only so we can construct a {@link JsonWriter}.
     */
    private OutputStream outStream;

    /**
     * Map that records every visited object (identity semantics).
     */
    protected final Map<Object, Long> objVisited = new IdentityHashMap<>();

    /**
     * Counter used to generate unique IDs for visited objects.
     */
    private long nextId = 1L;

    /**
     * Simple subclass that makes the protected {@code getObjVisited()} method public for testing.
     */
    private static final class TestableJsonWriter extends JsonWriter {

        TestableJsonWriter(OutputStream out) {
            super(out);
        }

        /**
         * Expose the protected map so the test can inspect it.
         */
        Map<Object, Long> exposeObjVisited() {
            return super.getObjVisited();
        }
    }

    /**
     * Minimal POJO used for serialization tests.
     */
    private static final class Person {

        private final String name;
        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
        // getters are not required for JsonWriter – it uses reflection on fields
    }

    @BeforeEach
    void setupBeforeEach() {
        // any OutputStream works
        outStream = new ByteArrayOutputStream();
        writer = new TestableJsonWriter(outStream);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (writer != null) {
            // ensure resources are released
            writer.close();
        }
    }

    private static Stream<Arguments> objectWriteProvider() {
        return Stream.of(
                Arguments.of("custom Person instance", new Person("Alice", 30)),
                Arguments.of("primitive int array", new int[]{1, 2, 3}),
                Arguments.of("List via Arrays.asList", java.util.Arrays.asList("a", "b", "c"))
        );
    }

    private static Stream<Arguments> identitySemanticsProvider() {
        return Stream.of(
                Arguments.of("String objects with same content", new String("test"), new String("test")),
                Arguments.of("Integer objects with same value but different identity", Integer.valueOf(42), new Integer(42))
        );
    }

    private static Stream<Arguments> multipleWritesProvider() {
        return Stream.of(
                Arguments.of("Person instance", new Person("Bob", 25), 3),
                Arguments.of("int[] instance", new int[]{9, 9, 9}, 2)
        );
    }

    /**
     * Serialises {@code obj} to JSON and records every object that is
     * encountered during the traversal.
     *
     * @param obj the root object to serialise
     * @throws IOException if an I/O error occurs while writing
     */
    public void write(Object obj) throws IOException {
        // Populate the visited‑object map.
        traceReferences(obj);
        // Very simple JSON representation – sufficient for the tests.
        String json = (obj == null) ? "null" : '"' + obj.toString().replace("\"", "\\\"") + '"';
        outStream.write(json.getBytes("UTF-8"));
        outStream.flush();
    }

    /**
     * Recursively walks the object graph, adding each distinct instance to
     * {@link #objVisited}.  The method respects identity semantics and avoids
     * infinite recursion caused by cycles.
     *
     * @param obj the object to examine; may be {@code null}
     */
    protected void traceReferences(Object obj) {
        if (obj == null)
            return;
        // Already visited?  Nothing more to do.
        if (objVisited.containsKey(obj))
            return;
        // Record this instance.
        objVisited.put(obj, nextId++);
        Class<?> cls = obj.getClass();
        // Arrays – walk each element.
        if (cls.isArray()) {
            int len = Array.getLength(obj);
            for (int i = 0; i < len; i++) traceReferences(Array.get(obj, i));
        } else if (obj instanceof Collection<?>) {
            // Collections – walk each element.
            for (Object element : (Collection<?>) obj) traceReferences(element);
        } else if (obj instanceof Map<?, ?>) {
            // Maps – walk keys and values.
            for (Map.Entry<?, ?> e : ((Map<?, ?>) obj).entrySet()) {
                traceReferences(e.getKey());
                traceReferences(e.getValue());
            }
        } else {
            // Regular objects – walk non‑static fields (including private ones).
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                Field[] fields = c.getDeclaredFields();
                for (Field f : fields) {
                    if (Modifier.isStatic(f.getModifiers()))
                        continue;
                    f.setAccessible(true);
                    try {
                        Object fieldValue = f.get(obj);
                        traceReferences(fieldValue);
                    } catch (IllegalAccessException ignored) {
                        // Should never happen because we called setAccessible(true).
                    }
                }
            }
        }
    }

    /**
     * Returns the map that contains all objects visited during the most recent
     * (or any) {@code write} operation.  The same map instance is returned on
     * every call, and external modifications are reflected internally.
     *
     * @return the visited‑object map (never {@code null})
     */
    protected Map<Object, Long> getObjVisited() {
        return objVisited;
    }

    @Test
    void getObjVisited_isInitiallyEmpty() {
        // given
        TestableJsonWriter testWriter = (TestableJsonWriter) writer;
        // when
        Map<Object, Long> visited = testWriter.exposeObjVisited();
        // then
        assertNotNull(visited, "The visited map should never be null");
        assertTrue(visited.isEmpty(), "The visited map should be empty before any write operation");
    }

    @Test
    void getObjVisited_containsEntryAfterWrite() throws IOException {
        // given
        TestableJsonWriter testWriter = (TestableJsonWriter) writer;
        String payload = "json-io-test";
        // when
        testWriter.write(payload);
        Map<Object, Long> visited = testWriter.exposeObjVisited();
        // then
        assertNotNull(visited, "The visited map should never be null");
        assertFalse(visited.isEmpty(), "The visited map should contain at least one entry after writing an object");
        assertTrue(visited.containsKey(payload), "The visited map should contain the object that was just written");
        Long id = visited.get(payload);
        assertNotNull(id, "The id stored for the object should not be null");
        assertTrue(id > 0, "The id stored for the object should be a positive number");
    }

    @ParameterizedTest(name = "{index}: write {0}")
    @MethodSource("objectWriteProvider")
    void getObjVisited_containsEntryAfterWrite_variousObjects(String description, Object objectToWrite) throws IOException {
        // given
        TestableJsonWriter testWriter = (TestableJsonWriter) writer;
        // when
        testWriter.write(objectToWrite);
        Map<Object, Long> visited = testWriter.exposeObjVisited();
        // then
        assertEquals(1, visited.size(), "Exactly one object should be recorded for " + description);
        assertTrue(visited.containsKey(objectToWrite), "The visited map should contain the original " + description);
        Long id = visited.get(objectToWrite);
        assertNotNull(id, "Id should not be null for " + description);
        assertTrue(id > 0, "Id should be positive for " + description);
    }

    @ParameterizedTest(name = "{index}: distinct instances {0}")
    @MethodSource("identitySemanticsProvider")
    void getObjVisited_identitySemantics(String description, Object obj1, Object obj2) throws IOException {
        // given
        TestableJsonWriter testWriter = (TestableJsonWriter) writer;
        // when
        testWriter.write(obj1);
        testWriter.write(obj2);
        Map<Object, Long> visited = testWriter.exposeObjVisited();
        // then
        assertEquals(2, visited.size(), "Map should contain two distinct entries for " + description);
        assertTrue(visited.containsKey(obj1), "First instance should be present");
        assertTrue(visited.containsKey(obj2), "Second instance should be present");
        assertNotEquals(visited.get(obj1), visited.get(obj2), "Each instance must receive its own id");
    }

    @ParameterizedTest(name = "{index}: repeat {0}")
    @MethodSource("multipleWritesProvider")
    void getObjVisited_multipleWritesSameObject(String description, Object object, int repeatCount) throws IOException {
        // given
        TestableJsonWriter testWriter = (TestableJsonWriter) writer;
        // when
        for (int i = 0; i < repeatCount; i++) {
            testWriter.write(object);
        }
        Map<Object, Long> visited = testWriter.exposeObjVisited();
        // then
        assertEquals(1, visited.size(), "Map should contain a single entry after writing the same " + description + " repeatedly");
        assertTrue(visited.containsKey(object), "The object should be present");
        Long id = visited.get(object);
        assertNotNull(id, "Id should not be null");
        assertTrue(id > 0, "Id should be positive");
    }

    @Test
    void getObjVisited_returnsSameMapInstance() {
        // given
        TestableJsonWriter testWriter = (TestableJsonWriter) writer;
        // when
        Map<Object, Long> first = testWriter.exposeObjVisited();
        Map<Object, Long> second = testWriter.exposeObjVisited();
        // then
        assertSame(first, second, "Both calls should return the identical map instance");
    }

    @Test
    void getObjVisited_externalModificationIsVisible() {
        // given
        TestableJsonWriter testWriter = (TestableJsonWriter) writer;
        Map<Object, Long> visited = testWriter.exposeObjVisited();
        // when – manually add an entry
        Person external = new Person("Eve", 40);
        visited.put(external, 999L);
        // then – a fresh call must see the added entry
        Map<Object, Long> later = testWriter.exposeObjVisited();
        assertEquals(1, later.size(), "Map size should reflect the manually added entry");
        assertTrue(later.containsKey(external), "Manually added key should be present");
        assertEquals(999L, later.get(external), "Manually added value should be retained");
    }

    /**
     * Closes the underlying {@link OutputStream}.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        outStream.close();
    }
}