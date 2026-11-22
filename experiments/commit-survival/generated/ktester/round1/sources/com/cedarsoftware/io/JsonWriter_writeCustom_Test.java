import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeCustom_Test {

    /**
     * The writer under test.
     */
//     private JsonWriter writer;

    /**
     * Mocked {@link WriteOptions} to control the behaviour of the writer.
     */
    @Mock
//     private WriteOptions mockWriteOptions;

    /**
     * Destination for JSON output produced by the writer.
     */
    private ByteArrayOutputStream outputStream;

//     class JsonStringWriter extends FixedJsonWriter implements Writers.JsonStringWriter {

        JsonStringWriter() {
            super("\"jsonString\"", true);
        }
    }

//     class NoPrimJsonStringWriter extends FixedJsonWriter implements Writers.JsonStringWriter {

        NoPrimJsonStringWriter() {
            super("{\"s\":\"value\"}", false);
        }
    }

    /**
     * Simple POJO used as the object to be written.
     */
    private static class SimpleBean {

        public String value = "test";
    }

    /**
     * A custom {@link JsonWriter.JsonClassWriter} that writes a fixed JSON fragment.
     */
//     private static class FixedJsonWriter implements JsonWriter.JsonClassWriter {

        private final String jsonFragment;

        private final boolean primitiveForm;

        FixedJsonWriter(String jsonFragment, boolean primitiveForm) {
            this.jsonFragment = jsonFragment;
            this.primitiveForm = primitiveForm;
        }

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
//             output.write(jsonFragment);
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return primitiveForm;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//             output.write(jsonFragment);
//         }
    }

    /**
     * Helper subclass that lets us inject failures into protected methods.
     */
//     private static class FaultyJsonWriter extends JsonWriter {

        private final Set<String> methodsToFail;

//         FaultyJsonWriter(OutputStream out, WriteOptions opts, Set<String> methodsToFail) {
            super(out, opts);
            this.methodsToFail = methodsToFail;
        }

//         @Override
//         protected void newLine() throws IOException {
//             if (methodsToFail.contains("newLine"))
//                 throw new IOException("newLine failed");
//             super.newLine();
//         }

//         @Override
//         protected void tabIn() throws IOException {
//             if (methodsToFail.contains("tabIn"))
//                 throw new IOException("tabIn failed");
//             super.tabIn();
//         }

//         @Override
//         protected void tabOut() throws IOException {
//             if (methodsToFail.contains("tabOut"))
//                 throw new IOException("tabOut failed");
//             super.tabOut();
//         }

//         @Override
//         protected void writeId(String id) throws IOException {
//             if (methodsToFail.contains("writeId"))
//                 throw new IOException("writeId failed");
//             super.writeId(id);
//         }

//         @Override
//         protected void writeType(String name, Writer output) throws IOException {
//             if (methodsToFail.contains("writeType"))
//                 throw new IOException("writeType failed");
//             super.writeType(name, output);
//         }
    }

//     class JsonStringWriter extends FixedJsonWriter implements Writers.JsonStringWriter {

        JsonStringWriter() {
            super("\"jsonString\"", true);
        }
    }

//     class NoPrimJsonStringWriter extends FixedJsonWriter implements Writers.JsonStringWriter {

        NoPrimJsonStringWriter() {
            super("{\"s\":\"value\"}", false);
        }
    }

    /**
     * Writer that implements the {@link Writers.JsonStringWriter} marker interface
     * but does NOT report a primitive form.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh output stream and JsonWriter for each test.
        outputStream = new ByteArrayOutputStream();
//         writer = new JsonWriter(outputStream, mockWriteOptions);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure any buffered data is flushed and the stream is closed.
        writer.close();
        outputStream.close();
    }

    /**
     * Helper to invoke the protected writeCustom method via reflection.
     */
//     private boolean invokeWriteCustom(JsonWriter w, Class<?> arrayComponentClass, Object o, boolean showType, Writer out) throws Exception {
//         Method m = JsonWriter.class.getDeclaredMethod("writeCustom", Class.class, Object.class, boolean.class, Writer.class);
//         m.setAccessible(true);
//         return (boolean) m.invoke(w, arrayComponentClass, o, showType, out);
//     }

    /**
     * Verifies that when a custom writer is registered, {@code writeUsingCustomWriter}
     * returns {@code true} and the writer's JSON fragment is emitted.
     */
    @Test
    void writeCustom_WithRegisteredCustomWriter_WritesFragment() throws IOException {
        SimpleBean bean = new SimpleBean();
        FixedJsonWriter customWriter = new FixedJsonWriter("{\"value\":\"custom\"}", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(customWriter);
        // The class is considered a custom‑written class.
        when(mockWriteOptions.isNotCustomWrittenClass(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(false);
        boolean result = writer.writeUsingCustomWriter(bean, true, new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        assertTrue(result, "writeUsingCustomWriter should return true when a custom writer is present");
        String json = outputStream.toString(StandardCharsets.UTF_8);
        assertEquals("{\"value\":\"custom\"}", json.trim(), "The output should be exactly the fragment produced by the custom writer");
    }

    /**
     * Verifies that a custom writer that reports a primitive form is used correctly
     * when the object is not referenced and {@code showType} is {@code false}.
     */
    @Test
    void writeCustom_PrimitiveForm_NoWrapper() throws IOException {
        SimpleBean bean = new SimpleBean();
        FixedJsonWriter primitiveWriter = new FixedJsonWriter("\"primitive\"", true);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(primitiveWriter);
        when(mockWriteOptions.isNotCustomWrittenClass(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(false);
        boolean result = writer.writeUsingCustomWriter(bean, false, new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        assertTrue(result, "writeUsingCustomWriter should return true for primitive form");
        String json = outputStream.toString(StandardCharsets.UTF_8);
        assertEquals("\"primitive\"", json.trim(), "When primitive form is used the output must not be wrapped in braces");
    }

    /**
     * Verifies that when no custom writer is registered, the method returns {@code false}
     * and nothing is written to the output.
     */
    @Test
    void writeCustom_NoCustomWriter_ReturnsFalse() throws IOException {
        SimpleBean bean = new SimpleBean();
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(null);
        when(mockWriteOptions.isNotCustomWrittenClass(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(false);
        boolean result = writer.writeUsingCustomWriter(bean, true, new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        assertFalse(result, "writeUsingCustomWriter should return false when no custom writer is found");
        assertEquals(0, outputStream.size(), "No output should be produced when the writer is not invoked");
    }

    /**
     * Verifies that an already‑referenced object is serialized with an {@code @id}
     * field when {@code showType} is {@code true}.
     */
    @Test
    void writeCustom_AlreadyReferenced_IncludesId() throws IOException {
        SimpleBean bean = new SimpleBean();
        FixedJsonWriter customWriter = new FixedJsonWriter("{\"value\":\"custom\"}", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(customWriter);
        when(mockWriteOptions.isNotCustomWrittenClass(JsonWriter_writeCustom_Test.SimpleBean.class)).thenReturn(false);
        // Simulate that the object has already been visited.
        writer.getObjsReferenced().put(bean, 1L);
        boolean result = writer.writeUsingCustomWriter(bean, true, new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        assertTrue(result, "writeUsingCustomWriter should return true for a referenced object");
        String json = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(json.contains("@id"), "The JSON output should contain an @id field for a referenced object");
        assertTrue(json.contains("@type"), "The JSON output should contain an @type field when showType is true");
    }

    /* ---------- 1. NeverShowingType - type suppressed (no custom writer) ---------- */
    @Test
    void neverShowingType_NoCustomWriter_ReturnsFalse() throws Exception {
        when(mockWriteOptions.isNeverShowingType()).thenReturn(true);
        when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(null);
        Writer mockWriter = mock(Writer.class);
        boolean result = invokeWriteCustom(writer, null, new Object(), true, mockWriter);
        assertFalse(result, "When neverShowingType is true and no custom writer exists, method must return false");
        verifyNoInteractions(mockWriter);
    }

    /* ---------- 2. CustomWriterNull - no writer registered ---------- */
    @Test
    void customWriterNull_NoWriter_ReturnsFalse() throws Exception {
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(null);
        Writer mockWriter = mock(Writer.class);
        boolean result = invokeWriteCustom(writer, null, new Object(), false, mockWriter);
        assertFalse(result);
        verifyNoInteractions(mockWriter);
    }

    /* ---------- 3. PrimitiveFormWritten - non‑referenced, no type ---------- */
    @Test
    void primitiveForm_NotReferenced_NoType_WritesPrimitiveOnly() throws Exception {
        FixedJsonWriter primWriter = new FixedJsonWriter("\"pval\"", true);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(String.class)).thenReturn(primWriter);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, "anyString", false, out);
        assertTrue(result);
        assertEquals("\"pval\"", out.toString());
    }

    /* ---------- 4. PrimitiveFormWritten - JsonStringWriter shortcut ---------- */
//     @Test
//     void primitiveForm_JsonStringWriterShortcut_WritesPrimitive() throws Exception {
//         class JsonStringWriter extends FixedJsonWriter implements Writers.JsonStringWriter {
// 
//             JsonStringWriter() {
//                 super("\"jsonString\"", true);
//             }
//         }
//         JsonStringWriter writerImpl = new JsonStringWriter();
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(String.class)).thenReturn(writerImpl);
//         StringWriter out = new StringWriter();
//         boolean result = invokeWriteCustom(writer, null, "abc", true, out);
//         assertTrue(result);
//         assertEquals("\"jsonString\"", out.toString());
//     }

    /* ---------- 5. PrimitiveFormSkipped - referenced object ---------- */
    @Test
    void primitiveForm_SkippedWhenReferenced_WritesFullObjectWithId() throws Exception {
        FixedJsonWriter primWriter = new FixedJsonWriter("\"pval\"", true);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(String.class)).thenReturn(primWriter);
        writer.getObjsReferenced().put("refObj", 42L);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, "refObj", false, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.startsWith("{"));
        assertTrue(json.contains("@id"));
        assertFalse(json.contains("\"pval\""));
    }

    /* ---------- 6. PrimitiveFormSkipped - showType true ---------- */
    @Test
    void primitiveForm_SkippedWhenShowType_WritesFullObjectWithType() throws Exception {
        FixedJsonWriter primWriter = new FixedJsonWriter("\"pval\"", true);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(String.class)).thenReturn(primWriter);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, "abc", true, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.startsWith("{"));
        assertTrue(json.contains("@type"));
        assertFalse(json.contains("\"pval\""));
    }

    /* ---------- 7. ReferencedObject - ID handling ---------- */
    @Test
    void referencedObject_WritesIdField() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("{\"x\":1}", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Integer.class)).thenReturn(customWriter);
        writer.getObjsReferenced().put(123, 1L);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, 123, false, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.contains("@id"));
        assertTrue(json.contains("{"));
        assertTrue(json.contains("}"));
    }

    /* ---------- 8. ShowType - type field emitted ---------- */
    @Test
    void showType_EmitsTypeField() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("{\"x\":2}", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Double.class)).thenReturn(customWriter);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, 3.14, true, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.contains("@type"));
        assertTrue(json.contains("java.lang.Double"));
    }

    /* ---------- 9. CombinedReferencedAndShowType ---------- */
    @Test
    void referencedAndShowType_WritesIdThenTypeThenContent() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("{\"val\":true}", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Boolean.class)).thenReturn(customWriter);
        writer.getObjsReferenced().put(Boolean.TRUE, 7L);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, Boolean.TRUE, true, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.matches("\\{\\s*\"@id\".*,\"@type\".*\\{.*\\}\\s*\\}"), "JSON should contain @id then @type then the custom content");
    }

    /* ---------- 10. NeverShowingType overrides true flag ---------- */
    @Test
    void neverShowingType_OverridesShowType_NoTypeField() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("{\"v\":0}", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(true);
        when(mockWriteOptions.getCustomWriter(Long.class)).thenReturn(customWriter);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, 123L, true, out);
        assertTrue(result);
        String json = out.toString();
        assertFalse(json.contains("@type"), "When neverShowingType is true, @type must not be emitted");
    }

    /* ---------- 11. FullObjectNoPrimitive_NoRef_NoType ---------- */
    @Test
    void fullObjectNoPrimitive_NoRef_NoType_WritesWrappedContent() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("\"body\"", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, new Object(), false, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.startsWith("{"));
        assertTrue(json.endsWith("}"));
        assertFalse(json.contains("@id"));
        assertFalse(json.contains("@type"));
        assertTrue(json.contains("\"body\""));
    }

    /* ---------- 12. FullObjectNoPrimitive_NoRef_WithType ---------- */
    @Test
    void fullObjectNoPrimitive_NoRef_WithType_WritesTypeAndContent() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("\"body\"", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, new Object(), true, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.contains("@type"));
        assertTrue(json.contains("\"body\""));
    }

    /* ---------- 13. FullObjectNoPrimitive_Ref_NoType ---------- */
    @Test
    void fullObjectNoPrimitive_Ref_NoType_WritesIdAndContent() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("\"body\"", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
        Object obj = new Object();
        writer.getObjsReferenced().put(obj, 99L);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, obj, false, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.contains("@id"));
        assertTrue(json.contains("\"body\""));
    }

    /* ---------- 14. FullObjectNoPrimitive_Ref_WithType ---------- */
    @Test
    void fullObjectNoPrimitive_Ref_WithType_WritesIdTypeAndContent() throws Exception {
        FixedJsonWriter customWriter = new FixedJsonWriter("\"body\"", false);
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
        Object obj = new Object();
        writer.getObjsReferenced().put(obj, 55L);
        StringWriter out = new StringWriter();
        boolean result = invokeWriteCustom(writer, null, obj, true, out);
        assertTrue(result);
        String json = out.toString();
        assertTrue(json.contains("@id"));
        assertTrue(json.contains("@type"));
        assertTrue(json.contains("\"body\""));
    }

    /* ---------- 15. JsonStringWriter_NoPrimitiveForm ---------- */
//     @Test
//     void jsonStringWriter_NoPrimitiveForm_WritesFullObject() throws Exception {
//         class NoPrimJsonStringWriter extends FixedJsonWriter implements Writers.JsonStringWriter {
// 
//             NoPrimJsonStringWriter() {
//                 super("{\"s\":\"value\"}", false);
//             }
//         }
//         NoPrimJsonStringWriter writerImpl = new NoPrimJsonStringWriter();
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(String.class)).thenReturn(writerImpl);
//         StringWriter out = new StringWriter();
//         boolean result = invokeWriteCustom(writer, null, "test", false, out);
//         assertTrue(result);
//         String json = out.toString();
//         assertTrue(json.startsWith("{"));
//         assertTrue(json.contains("\"s\":\"value\""));
//     }

    /* ---------- 16. NullOutput - output writer is null ---------- */
    @Test
    void nullOutput_ThrowsNullPointerException() throws Exception {
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> invokeWriteCustom(writer, null, new Object(), false, null));
    }

    /* ---------- 17. NullObject - object to write is null ---------- */
    @Test
    void nullObject_ThrowsNullPointerException() throws Exception {
        when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
        Writer out = new StringWriter();
        assertThrows(NullPointerException.class, () -> invokeWriteCustom(writer, null, null, false, out));
    }

    /* ---------- 18. NullWriteOptions - JsonWriter constructed with null WriteOptions ---------- */
//     @Test
//     void nullWriteOptions_ThrowsNullPointerException() throws IOException {
//         JsonWriter w = new JsonWriter(outputStream, null);
//         Writer out = new StringWriter();
//         assertThrows(NullPointerException.class, () -> invokeWriteCustom(w, null, new Object(), false, out));
//     }

    /* ---------- 19. CustomWriterIOException - write() throws IOException ---------- */
//     @Test
//     void customWriterThrowsIOException_Propagates() throws Exception {
//         JsonWriter.JsonClassWriter badWriter = new JsonWriter.JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
//                 throw new IOException("boom");
//             }
// 
//             @Override
//             public boolean hasPrimitiveForm(WriterContext context) {
//                 return false;
//             }
// 
//             @Override
//             public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//                 // not used
//             }
//         };
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(badWriter);
//         Writer out = new StringWriter();
//         IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(writer, null, new Object(), false, out));
//         assertEquals("boom", ex.getMessage());
//     }

    /* ---------- 20. PrimitiveFormWriterIOException - writePrimitiveForm() throws IOException ---------- */
//     @Test
//     void primitiveFormWriterThrowsIOException_Propagates() throws Exception {
//         JsonWriter.JsonClassWriter badWriter = new JsonWriter.JsonClassWriter() {
// 
//             @Override
//             public boolean hasPrimitiveForm(WriterContext context) {
//                 return true;
//             }
// 
//             @Override
//             public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//                 throw new IOException("primitive fail");
//             }
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
//                 // not used
//             }
//         };
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(badWriter);
//         Writer out = new StringWriter();
//         IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(writer, null, new Object(), false, out));
//         assertEquals("primitive fail", ex.getMessage());
//     }

    /* ---------- 21. WriteIdIOException ---------- */
//     @Test
//     void writeIdThrowsIOException_Propagates() throws Exception {
//         FixedJsonWriter customWriter = new FixedJsonWriter("{\"x\":1}", false);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
//         Object obj = new Object();
//         writer.getObjsReferenced().put(obj, 1L);
//         JsonWriter faulty = new FaultyJsonWriter(outputStream, mockWriteOptions, Set.of("writeId"));
//         Writer out = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
//         IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(faulty, null, obj, false, out));
//         assertEquals("writeId failed", ex.getMessage());
//     }

    /* ---------- 22. WriteTypeIOException ---------- */
//     @Test
//     void writeTypeThrowsIOException_Propagates() throws Exception {
//         FixedJsonWriter customWriter = new FixedJsonWriter("{\"x\":1}", false);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
//         JsonWriter faulty = new FaultyJsonWriter(outputStream, mockWriteOptions, Set.of("writeType"));
//         Writer out = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
//         IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(faulty, null, new Object(), true, out));
//         assertEquals("writeType failed", ex.getMessage());
//     }

    /* ---------- 23. TabInIOException ---------- */
//     @Test
//     void tabInThrowsIOException_Propagates() throws Exception {
//         FixedJsonWriter customWriter = new FixedJsonWriter("{\"x\":1}", false);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
//         JsonWriter faulty = new FaultyJsonWriter(outputStream, mockWriteOptions, Set.of("tabIn"));
//         Writer out = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
//         IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(faulty, null, new Object(), false, out));
//         assertEquals("tabIn failed", ex.getMessage());
//     }

    /* ---------- 24. TabOutIOException ---------- */
//     @Test
//     void tabOutThrowsIOException_Propagates() throws Exception {
//         FixedJsonWriter customWriter = new FixedJsonWriter("{\"x\":1}", false);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
//         JsonWriter faulty = new FaultyJsonWriter(outputStream, mockWriteOptions, Set.of("tabOut"));
//         Writer out = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
//         IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(faulty, null, new Object(), false, out));
//         assertEquals("tabOut failed", ex.getMessage());
//     }

    /* ---------- 25. NewLineIOException ---------- */
//     @Test
//     void newLineThrowsIOException_Propagates() throws Exception {
//         FixedJsonWriter customWriter = new FixedJsonWriter("{\"x\":1}", false);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         when(mockWriteOptions.getCustomWriter(Object.class)).thenReturn(customWriter);
//         // Force both @id and @type to be emitted so newLine() is exercised.
//         Object obj = new Object();
//         writer.getObjsReferenced().put(obj, 2L);
//         JsonWriter faulty = new FaultyJsonWriter(outputStream, mockWriteOptions, Set.of("newLine"));
//         Writer out = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
//         IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(faulty, null, obj, true, out));
//         assertEquals("newLine failed", ex.getMessage());
//     }
}