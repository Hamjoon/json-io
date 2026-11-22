import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeImpl_Test {

    private OutputStream out;

    private JsonWriter writer;

    @Mock
    private WriteOptions mockOptions;

    // Simple custom writer used in a few tests
    class MyWriter extends JsonWriter {

        MyWriter(OutputStream out, WriteOptions opts) {
            super(out, opts);
        }

        @Override
        public boolean writeUsingCustomWriter(Object o, boolean showType, Writer output) {
            try {
                output.write("{\"custom\":true}");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return true;
        }
    }

    /**
     * POJO used for default object serialization tests.
     * Getters are not required for serialization – JsonWriter uses reflection.
     */
    private static class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /**
     * Dummy class to trigger the custom‑writer branch.
     */
    private static class CustomWritable {
    }

    // short‑circuit
    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        // By default the mock returns the default values (false for booleans)
        writer = new JsonWriter(out, mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        writer.close();
    }

    /**
     * Provides one instance of each prohibited type.
     */
    static List<Object> securityObjectsProvider() throws Exception {
        List<Object> list = new ArrayList<>();
        // ProcessBuilder
        list.add(new ProcessBuilder());
        // Process – create a dummy process (the call may fail on some OS, so we use a mock)
        Process mockProcess = mock(Process.class);
        // Process
        list.add(mockProcess);
        // ClassLoader
        list.add(Thread.currentThread().getContextClassLoader());
        // Constructor
        Constructor<String> ctor = String.class.getDeclaredConstructor();
        list.add(ctor);
        // Method
        Method lengthMethod = String.class.getMethod("length");
        list.add(lengthMethod);
        // Field
        Field valueField = String.class.getDeclaredField("value");
        list.add(valueField);
        return list;
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_nullObject_writesLiteralNull() throws IOException {
        writer.writeImpl(null, true);
        assertEquals("null", out.toString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_securityClassWritesNull() throws IOException {
        ProcessBuilder pb = new ProcessBuilder();
        writer.writeImpl(pb, true);
        assertEquals("null", out.toString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_neverShowingType_forcesShowTypeFalse() throws IOException {
        when(mockOptions.isNeverShowingType()).thenReturn(true);
        JsonWriter spyWriter = spy(new JsonWriter(out, mockOptions));
        doNothing().when(spyWriter).writeObject(any(), anyBoolean(), anyBoolean());
        Integer value = 42;
        spyWriter.writeImpl(value, true);
        verify(spyWriter, times(1)).writeObject(eq(value), eq(false), eq(false));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_customWriterReturnsTrue_shortCircuits() throws IOException {
//         JsonWriter spyWriter = spy(new JsonWriter(out, mockOptions));
//         doReturn(true).when(spyWriter).writeUsingCustomWriter(any(), anyBoolean(), any());
//         spyWriter.writeImpl("any", true);
//         assertEquals("", out.toString());
//         verify(spyWriter, never()).writeOptionalReference(any());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_optionalReferenceTrue_shortCircuits() throws IOException {
//         JsonWriter spyWriter = spy(new JsonWriter(out, mockOptions));
//         doReturn(false).when(spyWriter).writeUsingCustomWriter(any(), anyBoolean(), any());
//         doReturn(true).when(spyWriter).writeOptionalReference(any());
//         spyWriter.writeImpl("someObject", true);
//         assertEquals("", out.toString());
//         verify(spyWriter, times(1)).writeOptionalReference(any());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_arrayObject_callsArrayBranch() throws IOException {
        JsonWriter spyWriter = spy(new JsonWriter(out, mockOptions));
        doNothing().when(spyWriter).writeObject(any(), anyBoolean(), anyBoolean());
        int[] numbers = new int[] { 1, 2, 3 };
        spyWriter.writeImpl(numbers, true);
        verify(spyWriter, never()).writeObject(any(), anyBoolean(), anyBoolean());
        String json = out.toString();
        assertTrue(json.startsWith("[") && json.endsWith("]"), "Array output should start with '[' and end with ']': " + json);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_primitiveIntArray_writesJsonArray() throws IOException {
        int[] arr = new int[] { 1, 2, 3 };
        writer.writeImpl(arr, false);
        assertEquals("[1,2,3]", out.toString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_objectStringArray_withTypeMetadata() throws IOException {
        String[] arr = new String[] { "a", "b" };
        writer.writeImpl(arr, true);
        String json = out.toString();
        assertAll(() -> assertTrue(json.contains("\"@type\""), "JSON should contain a @type field"), () -> assertTrue(json.contains("\"@items\""), "JSON should contain a @items field"), () -> assertTrue(json.contains("\"a\"") && json.contains("\"b\""), "Array items must be present"));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_enumSet_writesEnumNamesArray() throws IOException {
//         EnumSet<Day> set = EnumSet.of(Day.MONDAY, Day.FRIDAY);
//         writer.writeImpl(set, false);
//         assertEquals("[\"MONDAY\",\"FRIDAY\"]", out.toString());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_collection_writesJsonArray() throws IOException {
        List<String> list = Arrays.asList("x", "y", "z");
        writer.writeImpl(list, false);
        assertEquals("[\"x\",\"y\",\"z\"]", out.toString());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_jsonObjectArray_writesJsonArray() throws IOException {
//         JsonObject jo = JsonObject.createArray().add(1).add(2);
//         writer.writeImpl(jo, false);
//         assertEquals("[1,2]", out.toString());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_jsonObjectCollection_withTypeMetadata() throws IOException {
//         JsonObject jo = JsonObject.createCollection().add("a").add("b");
//         writer.writeImpl(jo, true);
//         String json = out.toString();
//         assertAll(() -> assertTrue(json.contains("\"@type\""), "Should contain @type metadata"), () -> assertTrue(json.contains("\"@items\""), "Should contain @items array"), () -> assertTrue(json.contains("\"a\"") && json.contains("\"b\""), "Array items must be present"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_jsonObjectMap_stringKeys_writesSimpleObject() throws IOException {
//         JsonObject jo = JsonObject.createMap().put("k1", 1).put("k2", 2);
//         writer.writeImpl(jo, false);
//         assertEquals("{\"k1\":1,\"k2\":2}", out.toString());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_jsonObjectMap_nonStringKeys_fallsBackToEntryArray() throws IOException {
//         JsonObject jo = JsonObject.createMap().put(10, "ten").put(20, "twenty");
//         writer.writeImpl(jo, false);
//         String json = out.toString();
//         assertAll(() -> assertTrue(json.startsWith("[") && json.endsWith("]"), "Result should be a JSON array"), () -> assertTrue(json.contains("\"@key\":10") && json.contains("\"@value\":\"ten\""), "First entry must be present"), () -> assertTrue(json.contains("\"@key\":20") && json.contains("\"@value\":\"twenty\""), "Second entry must be present"));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_mapWithStringKeys_writesJsonObject() throws IOException {
        Map<String, Integer> map = Map.of("a", 1, "b", 2);
        writer.writeImpl(map, false);
        assertEquals("{\"a\":1,\"b\":2}", out.toString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_mapWithNonStringKeys_writesEntryArray() throws IOException {
        Map<Integer, String> map = Map.of(1, "one", 2, "two");
        writer.writeImpl(map, false);
        String json = out.toString();
        assertAll(() -> assertTrue(json.startsWith("[") && json.endsWith("]"), "Result should be a JSON array"), () -> assertTrue(json.contains("\"@key\":1") && json.contains("\"@value\":\"one\"")), () -> assertTrue(json.contains("\"@key\":2") && json.contains("\"@value\":\"two\"")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_pojo_withTypeMetadata() throws IOException {
        Person p = new Person("John", 30);
        writer.writeImpl(p, true);
        String json = out.toString();
        assertAll(() -> assertTrue(json.contains("\"@type\""), "JSON must contain @type field"), () -> assertTrue(json.contains("\"name\":\"John\"")), () -> assertTrue(json.contains("\"age\":30")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_customWriterWritesAndStops() throws IOException {
        JsonWriter customWriter = new MyWriter(out, mockOptions);
        customWriter.writeImpl(new CustomWritable(), false);
        assertEquals("{\"custom\":true}", out.toString());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void writeImpl_optionalReference_emitsReferenceTokenOnSecondWrite() throws IOException {
//         Person shared = new Person("Alice", 25);
//         // First write – full object
//         writer.writeImpl(shared, true);
//         String first = out.toString();
//         assertTrue(first.contains("\"@type\"") && first.contains("\"name\":\"Alice\""));
//         // Reset the underlying stream for the second call
//         out = new ByteArrayOutputStream();
//         // Reuse the original reference map by delegating to the original writer
//         writer = new JsonWriter(out, mockOptions) {
// 
//             @Override
//             protected Map<Object, Long> getObjVisited() {
//                 return JsonWriter_writeImpl_Test.this.writer.getObjVisited();
//             }
//         };
//         // Second write – should be a reference
//         writer.writeImpl(shared, true);
//         String second = out.toString();
//         assertTrue(second.contains("\"@ref\""), "Second serialization should be a reference token");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void writeImpl_nullWriteOptions_throwsNullPointerException() {
        JsonWriter w = new JsonWriter(out, null);
        assertThrows(NullPointerException.class, () -> w.writeImpl(10, false));
    }
}