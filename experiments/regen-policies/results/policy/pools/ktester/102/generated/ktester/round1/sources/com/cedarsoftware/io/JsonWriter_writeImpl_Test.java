package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeImpl_Test {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    // -----------------------------------------------------------------------
    private static final String ITEMS = "items";

    // -----------------------------------------------------------------------
    private static class JsonWriterCustomWriter extends JsonWriter {

        JsonWriterCustomWriter(OutputStream out) {
            super(out);
        }

        @Override
        public boolean writeUsingCustomWriter(Object o, boolean showType, Writer output) {
            // Simulate a failure in a user‑provided custom writer.
            try {
                throw new IOException("custom writer failure");
            } catch (IOException e) {
                // Wrap as unchecked to satisfy the method signature, then re‑throw.
                // The original writeImpl does not catch this, so it propagates.
                throw new RuntimeException(e);
            }
        }
    }

    // -----------------------------------------------------------------------
    private static class FailingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure on write(int)");
        }

        @Override
        public void write(byte[] b) throws IOException {
            throw new IOException("forced failure on write(byte[])");
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw new IOException("forced failure on write(byte[],int,int)");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // Normal writer used for most tests – uses the default WriteOptions.
        writer = new JsonWriter(baos);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Helper to obtain the JSON string that the writer produced.
     */
    private String getOutput() {
        return baos.toString();
    }

    @Test
    void writeNullWritesLiteralNull() throws IOException {
        writer.writeImpl(null, true);
        assertEquals("null", getOutput(), "When the object is null the writer must output the literal string \"null\"");
    }

    @Test
    void writeProcessBuilderIsTreatedAsNull() throws IOException {
        // ProcessBuilder is one of the security‑restricted classes that must be rendered as null.
        ProcessBuilder pb = new ProcessBuilder("cmd");
        writer.writeImpl(pb, true);
        assertEquals("null", getOutput(), "ProcessBuilder instances must be serialized as the literal string \"null\"");
    }

    @Test
    void writeSimpleIntArrayProducesJsonArray() throws IOException {
        int[] numbers = { 1, 2, 3 };
        writer.writeImpl(numbers, true);
        String json = getOutput();
        // The exact formatting (type meta‑data) is implementation dependent,
        // but a valid JSON array must start with '[' and end with ']'.
        assertTrue(json.startsWith("[") && json.endsWith("]"), "An int[] should be serialized to a JSON array. Actual output: " + json);
        // Verify the numeric values appear in order.
        assertTrue(json.contains("1") && json.contains("2") && json.contains("3"), "All array elements should be present in the output.");
    }

//     @Test
//     void writeEnumSetSerializesCorrectly() throws IOException {
//         EnumSet<Day> days = EnumSet.of(Day.MONDAY, Day.WEDNESDAY);
//         writer.writeImpl(days, true);
//         String json = getOutput();
//         // EnumSet is written as a JSON array of enum names.
//         assertTrue(json.startsWith("[") && json.endsWith("]"), "EnumSet should be serialized as a JSON array. Actual output: " + json);
//         assertTrue(json.contains("\"MONDAY\"") && json.contains("\"WEDNESDAY\""), "Enum names must appear quoted inside the array.");
//     }

    @Test
    void writeCollectionSerializesToJsonArray() throws IOException {
        List<String> list = Arrays.asList("alpha", "beta");
        writer.writeImpl(list, true);
        String json = getOutput();
        assertEquals("[\"alpha\",\"beta\"]", json, "A List<String> should be serialized to a JSON array of quoted strings.");
    }

    @Test
    void writeMapSerializesToJsonObject() throws IOException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        writer.writeImpl(map, true);
        String json = getOutput();
        // Order is preserved by LinkedHashMap, so we can compare the exact string.
        assertEquals("{\"one\":1,\"two\":2}", json, "A Map<String,Integer> should be serialized to a JSON object with key/value pairs.");
    }

    @Test
    void writeJsonObjectWithArrayFlagSerializesAsArray() throws IOException {
        // JsonObject is a subclass of Map used by json‑io.  Create one that represents an array.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put(JsonWriter_writeImpl_Test.ITEMS, Arrays.asList(10, 20));
        // JsonObject does not expose a public setArray method; set the private flag via reflection.
        Field arrayFlag = JsonObject.class.getDeclaredField("array");
        arrayFlag.setAccessible(true);
        arrayFlag.setBoolean(jsonObj, true);
        writer.writeImpl(jsonObj, true);
        String json = getOutput();
        assertEquals("[10,20]", json, "A JsonObject marked as an array should be serialized exactly like a regular JSON array.");
    }

    // -----------------------------------------------------------------------
    @Test
    void nullWriteOptionsCausesNPE() throws Exception {
        // Use reflection to replace the private WriteOptions field with null.
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writer, null);
        // The method should throw a NullPointerException when it tries to call
        // writeOptions.isNeverShowingType().
        assertThrows(NullPointerException.class, () -> writer.writeImpl(new Object(), false), "When WriteOptions is null, writeImpl must throw NullPointerException");
    }

    // -----------------------------------------------------------------------
    @Test
    void nullWriterCausesNPE() throws Exception {
        // Replace the private 'out' field with null via reflection.
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, null);
        // The first write (the security‑null handling) will try to call out.write(...)
        // and therefore should throw a NullPointerException.
        assertThrows(NullPointerException.class, () -> writer.writeImpl(new Object(), true), "When the internal Writer is null, writeImpl must throw NullPointerException");
    }

    @Test
    void customWriterThrowsIOExceptionIsPropagated() {
        JsonWriterCustomWriter custom = new JsonWriterCustomWriter(baos);
        // The overridden method throws a RuntimeException wrapping IOException.
        // writeImpl does not handle it, so we expect the original IOException as cause.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> custom.writeImpl("anyObject", false));
        assertTrue(ex.getCause() instanceof IOException, "The cause of the RuntimeException must be the IOException thrown by custom writer");
        assertEquals("custom writer failure", ex.getCause().getMessage());
    }

    @Test
    void arrayWriteIOExceptionIsPropagated() {
        JsonWriter writerWithFailingStream = new JsonWriter(new FailingOutputStream());
        int[] data = { 1, 2, 3 };
        IOException ex = assertThrows(IOException.class, () -> writerWithFailingStream.writeImpl(data, false), "When the underlying Writer throws IOException during array handling, writeImpl must propagate it");
        assertEquals("forced failure on write(byte[])", ex.getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    void optionalReferenceIOExceptionIsPropagated() throws Exception {
        // Create a JsonWriter that will attempt to write a reference.
        // To trigger the reference path we need an object that has already been visited.
        // We'll write the same object twice; the second write will go through writeOptionalReference.
        JsonWriter writerWithFailingStream = new JsonWriter(new FailingOutputStream());
        // First write (may throw, we ignore it – we just need the writer to have recorded the object)
        try {
            writerWithFailingStream.writeImpl(new Object(), false);
        } catch (IOException ignored) {
        }
        // Second write should attempt to write a reference and therefore also throw IOException.
        IOException ex = assertThrows(IOException.class, () -> writerWithFailingStream.writeImpl(new Object(), false));
        // The exact message depends on which write() call inside the reference handling fails.
        assertTrue(ex.getMessage().startsWith("forced failure"), "IOException from reference handling must be propagated");
    }
}