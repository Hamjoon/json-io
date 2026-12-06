import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonIoException;

@ExtendWith(MockitoExtension.class)
class JsonWriter_write_Test {

    private ByteArrayOutputStream out;

    private JsonWriter writer;

    // the real instance created with the stream
    private JsonWriter realWriter;

    /**
     * Simple node class used by a few tests.
     */
    class Node {

        public String id;

        public Node next;

        Node(String id) {
            this.id = id;
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Per‑test fixtures – create a fresh JsonWriter that writes to an
     *  in‑memory stream.  The writer is constructed with the default
     *  WriteOptions (null argument) which mirrors the usage shown in the
     *  library documentation.
     *  -----------------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        // create a real writer that will be spied upon
        realWriter = new JsonWriter(out);
        writer = spy(realWriter);
    }

    /**
     * -----------------------------------------------------------------
     *  Clean up after each test – close the writer (which also flushes)
     *  and the underlying stream.
     *  -----------------------------------------------------------------
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            writer.close();
        }
        if (out != null) {
            out.close();
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Test that a simple, non‑null object graph is correctly serialized.
     *  The JSON string is verified by checking for the expected key/value
     *  fragments – we avoid relying on exact ordering or whitespace.
     *  -----------------------------------------------------------------
     */
    @Test
    void write_SimpleMap_ProducesValidJson() throws IOException {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", "John");
        map.put("age", 30);
        map.put("active", true);
        writer.write(map);
        writer.flush();
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"name\":\"John\""));
        assertTrue(json.contains("\"age\":30"));
        assertTrue(json.contains("\"active\":true"));
        assertTrue(json.trim().startsWith("{"));
        assertTrue(json.trim().endsWith("}"));
    }

    /**
     * -----------------------------------------------------------------
     *  Test that writing a null reference yields the literal JSON token
     *  `null`.  This matches the contract of JsonWriter.write(Object).
     *  -----------------------------------------------------------------
     */
    @Test
    void write_NullObject_WritesJsonNull() throws IOException {
        writer.write(null);
        writer.flush();
        String json = out.toString(StandardCharsets.UTF_8.name()).trim();
        assertEquals("null", json);
    }

    /**
     * -----------------------------------------------------------------
     *  Verify that the writer can handle cyclic object graphs without
     *  entering an infinite loop.  The library represents a repeated
     *  reference with a `"ref"` field; we assert that this token appears
     *  in the output.
     *  -----------------------------------------------------------------
     */
    @Test
    void write_CyclicGraph_DoesNotLoopAndContainsRef() throws IOException {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        // creates a cycle A → B → A
        b.next = a;
        writer.write(a);
        writer.flush();
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"ref\""));
        assertTrue(json.contains("\"id\":\"A\""));
        assertTrue(json.contains("\"id\":\"B\""));
    }

    /**
     * -----------------------------------------------------------------
     *  Ensure that consecutive calls to `write` reuse the same writer
     *  instance without leaking state (the internal visited‑maps are cleared
     *  after each call).  Two distinct objects should be serialized
     *  independently.
     *  -----------------------------------------------------------------
     */
    @Test
    void write_TwoSeparateObjects_BothSerialized() throws IOException {
        Map<String, Integer> first = new LinkedHashMap<>();
        first.put("one", 1);
        Map<String, Integer> second = new LinkedHashMap<>();
        second.put("two", 2);
        writer.write(first);
        writer.write(second);
        writer.flush();
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"one\":1"));
        assertTrue(json.contains("\"two\":2"));
    }

    /* --------------------------------------------------------------------- *
     Normal execution
    ---------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("write – normal execution clears maps, calls traceReferences, writeImpl and flush exactly once")
//     void write_NormalExecution() throws Exception {
//         Object payload = new Object();
//         doNothing().when(writer).traceReferences(any());
//         doNothing().when(writer).writeImpl(any(), eq(true));
//         doNothing().when(writer).flush();
//         writer.write(payload);
//         InOrder inOrder = inOrder(writer);
//         inOrder.verify(writer).traceReferences(payload);
//         inOrder.verify(writer).writeImpl(payload, true);
//         inOrder.verify(writer).flush();
//         assertTrue(writer.getObjVisited().isEmpty(), "objVisited should be empty after successful write");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced should be empty after successful write");
//     }

    /* --------------------------------------------------------------------- *
     JsonIoException propagation from writeImpl
    ---------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("write – JsonIoException thrown by writeImpl propagates unchanged")
//     void write_JsonIoExceptionFromWriteImpl() throws Exception {
//         JsonIoException expected = new JsonIoException("boom");
//         doNothing().when(writer).traceReferences(any());
//         doThrow(expected).when(writer).writeImpl(any(), eq(true));
//         JsonIoException actual = assertThrows(JsonIoException.class, () -> writer.write(new Object()));
//         assertSame(expected, actual, "The JsonIoException thrown by writeImpl must be re‑thrown unchanged");
//     }

    /* --------------------------------------------------------------------- *
     Other exception wrapping
    ---------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("write – non‑JsonIoException from writeImpl is wrapped in JsonIoException")
//     void write_OtherExceptionWrapped() throws Exception {
//         IOException cause = new IOException("IO failure");
//         doNothing().when(writer).traceReferences(any());
//         doThrow(cause).when(writer).writeImpl(any(), eq(true));
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.write(new Object()));
//         assertEquals("Error writing object to JSON:", ex.getMessage(), "Message must match the wrapper message");
//         assertSame(cause, ex.getCause(), "Original exception must be set as the cause");
//     }

    /* --------------------------------------------------------------------- *
     Null object handling
    ---------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("write – null argument still invokes traceReferences and completes normally")
//     void write_NullArgument() throws Exception {
//         doNothing().when(writer).traceReferences(isNull());
//         doNothing().when(writer).writeImpl(isNull(), eq(true));
//         doNothing().when(writer).flush();
//         writer.write(null);
//         verify(writer).traceReferences(null);
//         verify(writer).writeImpl(null, true);
//         verify(writer).flush();
//         assertTrue(writer.getObjVisited().isEmpty(), "objVisited must be empty after handling null");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced must be empty after handling null");
//     }

    /* --------------------------------------------------------------------- *
     traceReferences throws JsonIoException
    ---------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("write – JsonIoException thrown by traceReferences propagates, no further processing")
//     void write_TraceReferencesThrowsJsonIoException() throws Exception {
//         JsonIoException expected = new JsonIoException("trace fail");
//         doThrow(expected).when(writer).traceReferences(any());
//         JsonIoException actual = assertThrows(JsonIoException.class, () -> writer.write(new Object()));
//         assertSame(expected, actual, "JsonIoException from traceReferences must propagate unchanged");
//         verify(writer, never()).writeImpl(any(), anyBoolean());
//         verify(writer, never()).flush();
//     }

    /* --------------------------------------------------------------------- *
     traceReferences throws RuntimeException
    ---------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("write – unchecked exception from traceReferences propagates unchanged")
//     void write_TraceReferencesThrowsRuntimeException() throws Exception {
//         IllegalArgumentException cause = new IllegalArgumentException("bad arg");
//         doThrow(cause).when(writer).traceReferences(any());
//         IllegalArgumentException actual = assertThrows(IllegalArgumentException.class, () -> writer.write(new Object()));
//         assertSame(cause, actual, "RuntimeException from traceReferences must propagate unchanged");
//         verify(writer, never()).writeImpl(any(), anyBoolean());
//         verify(writer, never()).flush();
//     }

    /* --------------------------------------------------------------------- *
     flush throws IOException
    ---------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("write – IOException from flush propagates, maps are not cleared")
//     void write_FlushThrowsIOException() throws Exception {
//         IOException flushCause = new IOException("flush fail");
//         // make traceReferences add a dummy entry so we can see whether clearing occurs
//         doAnswer(invocation -> {
//             writer.getObjVisited().put("dummy", 1L);
//             return null;
//         }).when(writer).traceReferences(any());
//         doNothing().when(writer).writeImpl(any(), eq(true));
//         doThrow(flushCause).when(writer).flush();
//         IOException actual = assertThrows(IOException.class, () -> writer.write(new Object()));
//         assertSame(flushCause, actual, "IOException from flush must propagate unchanged");
//         Map<Object, Long> visited = writer.getObjVisited();
//         assertTrue(visited.containsKey("dummy"), "objVisited should still contain entries when flush fails");
//     }
}