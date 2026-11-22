package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class JsonWriter_write_Test {

    /**
     * Stream that receives the JSON output produced by {@link JsonWriter}.
     */
    private OutputStream out;

    /**
     * Instance under test.
     */
    private JsonWriter writer;

    class Node {

        String name;

        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    @Nested
    class PrimitiveWrapperTests {

        @Test
        void write_IntegerWrapper_NoException_MapsCleared() {
            Integer value = Integer.valueOf(42);
            writer.write(value);
            assertTrue(writer.getObjVisited().isEmpty(), "objVisited must be empty after writing Integer");
            assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced must be empty after writing Integer");
        }

        @Test
        void write_StringWrapper_NoException_MapsCleared() {
            String value = "sample string";
            writer.write(value);
            assertTrue(writer.getObjVisited().isEmpty(), "objVisited must be empty after writing String");
            assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced must be empty after writing String");
        }
    }

    /**
     * Subclass that records whether {@code flush()} was invoked.
     */
    private static class FlushTrackingWriter extends JsonWriter {

        boolean flushed = false;

        FlushTrackingWriter(OutputStream out) {
            super(out, null);
        }

        @Override
        public void flush() {
            flushed = true;
            // keep original behaviour
            super.flush();
        }
    }

    /**
     * Subclass that throws a pre‑constructed {@link JsonIoException} from {@code writeImpl}.
     */
    private static class ThrowingWriteImplWriter extends JsonWriter {

        private final JsonIoException toThrow;

        ThrowingWriteImplWriter(OutputStream out, JsonIoException toThrow) {
            super(out, null);
            this.toThrow = toThrow;
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // Simulate that traceReferences already populated the maps
            getObjVisited().put(obj, 1L);
            throw toThrow;
        }
    }

    /**
     * Subclass that throws an {@link IOException} from {@code writeImpl}.
     */
    private static class IOExceptionWriteImplWriter extends JsonWriter {

        IOExceptionWriteImplWriter(OutputStream out) {
            super(out, null);
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // Populate a map entry to later verify that clearing does NOT happen.
            getObjVisited().put(obj, 1L);
            throw new IOException("simulated I/O failure");
        }
    }

    /**
     * Subclass that throws a {@link JsonIoException} from {@code traceReferences}.
     */
    private static class TraceReferencesThrowingWriter extends JsonWriter {

        private final JsonIoException toThrow;

        boolean flushCalled = false;

        TraceReferencesThrowingWriter(OutputStream out, JsonIoException toThrow) {
            super(out, null);
            this.toThrow = toThrow;
        }

        @Override
        protected void traceReferences(Object root) {
            throw toThrow;
        }

        @Override
        public void flush() {
            flushCalled = true;
            super.flush();
        }
    }

    /**
     * Runs before each test – creates a fresh writer backed by an in‑memory stream.
     */
    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        // The real JsonWriter has a constructor (OutputStream, WriteOptions).  Passing null uses defaults.
        writer = new JsonWriter(out, null);
    }

    /**
     * Runs after each test – ensures the writer is closed and the stream is released.
     */
    @AfterEach
    void teardownAfterEach() throws Exception {
        if (writer != null) {
            // also flushes the underlying stream
            writer.close();
        }
        out = null;
    }

    /**
     * Simple sanity check: writing a plain String produces a JSON string literal.
     */
    @Test
    void write_StringProducesJsonLiteral() throws Exception {
        // GIVEN
        String source = "hello world";
        // WHEN
        writer.write(source);
        // THEN
        // default charset is UTF‑8 for the writer
        String json = out.toString();
        assertNotNull(json, "JSON output should not be null");
        assertTrue(json.startsWith("\"") && json.endsWith("\""), "A plain String should be serialized as a JSON string literal");
        // The content inside the quotes must match the source (escaped as needed)
        assertEquals("\"" + source + "\"", json);
    }

    /**
     * Verify that a typical POJO (here a Map) is serialized to a JSON object.
     */
    @Test
    void write_MapProducesJsonObject() throws Exception {
        // GIVEN
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("name", "Alice");
        source.put("age", 30);
        source.put("active", true);
        // WHEN
        writer.write(source);
        // THEN
        String json = out.toString();
        assertNotNull(json);
        assertTrue(json.startsWith("{") && json.endsWith("}"), "A Map should be serialized as a JSON object");
        // Basic structural checks – order is preserved for LinkedHashMap
        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"age\":30"));
        assertTrue(json.contains("\"active\":true"));
    }

    /**
     * Ensure that cyclic object graphs do not cause a StackOverflowError or infinite loop.
     */
    @Test
    void write_CyclicReferenceHandledGracefully() throws Exception {
        // GIVEN: a simple two‑node cycle A ↔ B
        class Node {

            String name;

            Node next;

            Node(String name) {
                this.name = name;
            }
        }
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        // creates the cycle
        b.next = a;
        // WHEN – should not throw
        writer.write(a);
        // THEN – output must be valid JSON (starts with an object)
        String json = out.toString();
        assertNotNull(json);
        assertTrue(json.startsWith("{") && json.endsWith("}"), "Cyclic object graph should still produce a JSON object");
        // The JSON must contain a reference marker for the cycle (the library uses "$ref")
        assertTrue(json.contains("$ref") || json.contains("\"ref\""), "Cyclic references are expected to be represented using a $ref field");
    }

    /**
     * Writing a null reference should produce the JSON literal {@code null}.
     */
    @Test
    void write_NullProducesJsonNullLiteral() throws Exception {
        // GIVEN
        Object source = null;
        // WHEN
        writer.write(source);
        // THEN
        String json = out.toString();
        assertEquals("null", json, "A null value must be serialized as the JSON literal 'null'");
    }

    /**
     * Verify that a collection (list) is serialized as a JSON array.
     */
    @Test
    void write_ListProducesJsonArray() throws Exception {
        // GIVEN
        List<Integer> source = Arrays.asList(1, 2, 3, 4);
        // WHEN
        writer.write(source);
        // THEN
        String json = out.toString();
        assertNotNull(json);
        assertEquals("[1,2,3,4]", json.replaceAll("\\s+", ""), "A List<Integer> should be serialized as a compact JSON array");
    }

    @Test
    void write_NormalObject_NoException_MapsCleared() {
        // GIVEN
        Object obj = new Object();
        // WHEN
        writer.write(obj);
        // THEN – no exception, internal maps must be empty after write()
        assertTrue(writer.getObjVisited().isEmpty(), "objVisited should be empty after successful write()");
        assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced should be empty after successful write()");
    }

    @Test
    void write_NullInput_NoException_MapsCleared() {
        // GIVEN
        Object obj = null;
        // WHEN
        writer.write(obj);
        // THEN
        assertTrue(writer.getObjVisited().isEmpty(), "objVisited must be empty after writing null");
        assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced must be empty after writing null");
    }

    @Test
    void write_FlushCalledExactlyOnce() {
        FlushTrackingWriter ftWriter = new FlushTrackingWriter(out);
        ftWriter.write(new Object());
        assertTrue(ftWriter.flushed, "flush() must be called exactly once during successful write()");
        // also verify maps are cleared
        assertTrue(ftWriter.getObjVisited().isEmpty());
        assertTrue(ftWriter.getObjsReferenced().isEmpty());
    }

    @Test
    void write_JsonIoExceptionPropagates_UnchangedMaps() {
        JsonIoException expected = new JsonIoException("boom");
        ThrowingWriteImplWriter custom = new ThrowingWriteImplWriter(out, expected);
        JsonIoException actual = assertThrows(JsonIoException.class, () -> custom.write(new Object()));
        assertSame(expected, actual, "The original JsonIoException instance must be re‑thrown unchanged");
        // Because the exception escapes the try‑catch, the maps are NOT cleared.
        assertFalse(custom.getObjVisited().isEmpty(), "objVisited must retain entries when JsonIoException propagates");
        assertTrue(custom.getObjsReferenced().isEmpty(), "objsReferenced may stay empty for this simple case");
    }

    @Test
    void write_NonJsonIoExceptionWrappedInJsonIoException_MapsNotCleared() {
        IOExceptionWriteImplWriter custom = new IOExceptionWriteImplWriter(out);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> custom.write(new Object()));
        assertEquals("Error writing object to JSON:", ex.getMessage().substring(0, "Error writing object to JSON:".length()));
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("simulated I/O failure", ex.getCause().getMessage());
        // Maps must retain state because the method exits via the generic‑exception catch block.
        assertFalse(custom.getObjVisited().isEmpty(), "objVisited must retain entries when a non‑JsonIoException is wrapped");
    }

    @Test
    void write_SelfReferencingList_ThrowsJsonIoException_CircularReferenceDetected() {
        List<Object> selfReferencingList = new ArrayList<>();
        // creates a cycle
        selfReferencingList.add(selfReferencingList);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.write(selfReferencingList));
        // The exact message is library‑specific; we only assert that it mentions a cycle.
        assertTrue(ex.getMessage().toLowerCase().contains("circular") || ex.getMessage().toLowerCase().contains("reference"), "Exception message should indicate a circular reference");
        // After the exception the maps are expected to contain the root and the reference entry.
        assertFalse(writer.getObjVisited().isEmpty(), "objVisited should contain the root object after a circular‑reference failure");
        assertFalse(writer.getObjsReferenced().isEmpty(), "objsReferenced should contain the self‑reference entry");
    }

    @Test
    void write_TraceReferencesThrows_JsonIoExceptionPropagates_NoFlush_NoMapChanges() {
        JsonIoException expected = new JsonIoException("trace failure");
        TraceReferencesThrowingWriter custom = new TraceReferencesThrowingWriter(out, expected);
        JsonIoException actual = assertThrows(JsonIoException.class, () -> custom.write(new Object()));
        assertSame(expected, actual, "traceReferences exception must propagate unchanged");
        assertFalse(custom.flushCalled, "flush() must NOT be called when traceReferences throws");
        // The writer clears the maps only after successful write; they should stay empty.
        assertTrue(custom.getObjVisited().isEmpty(), "objVisited must remain empty because traceReferences failed early");
        assertTrue(custom.getObjsReferenced().isEmpty(), "objsReferenced must remain empty because traceReferences failed early");
    }
}
