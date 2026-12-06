import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeCustom_Test {

    /**
     * Stream that receives the JSON written by {@link JsonWriter}.
     */
    private ByteArrayOutputStream baos;

    /**
     * Writer that forwards to {@code baos}.
     */
    private Writer writer;

    /**
     * Mocked {@link WriteOptions} used to control the behaviour of {@link JsonWriter}.
     */
    @Mock
//     private WriteOptions mockOptions;

    /**
     * Instance under test.
     */
//     private JsonWriter jsonWriter;

    class SubClass extends MyClass {
    }

    /**
     * A minimal custom writer that writes a fixed JSON fragment.
     */
//     private static final class MyCustomWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
//             // write a simple field; the surrounding braces are added by writeCustom()
//             output.write("\"myField\":\"myValue\"");
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return false;
//         }

//         @Override
//         public String getTypeName(Object o) {
//             // use a short, predictable type name for assertions
//             return "MyClass";
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//             // not used because hasPrimitiveForm returns false
//         }
    }

    /**
     * Simple POJO used in many tests.
     */
    private static class MyClass {

        final String value = "test";
    }

    /**
     * Writer that has a primitive form (e.g. numbers).
     */
//     private static final class PrimitiveWriter implements JsonWriter.JsonClassWriter {

        private final String primitive;

        PrimitiveWriter(String primitive) {
            this.primitive = primitive;
        }

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
//             // not used for the primitive shortcut path
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return true;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//             output.write('\"' + primitive + '\"');
//         }

//         @Override
//         public String getTypeName(Object o) {
//             return "PrimitiveCustom";
//         }
    }

    /**
     * Writer that throws an {@link IOException} when its {@code write} method is called.
     */
//     private static final class FailingWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
//             throw new IOException("forced IO failure");
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return false;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//             // not used
//         }

//         @Override
//         public String getTypeName(Object o) {
//             return null;
//         }
    }

    /**
     * Writer that throws a {@link RuntimeException} from {@code write}.
     */
//     private static final class RuntimeFailingWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) {
//             throw new RuntimeException("forced runtime failure");
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return false;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) {
//             // not used
//         }

//         @Override
//         public String getTypeName(Object o) {
//             return null;
//         }
    }

    /**
     * Writer that throws a {@link RuntimeException} from {@code writePrimitiveForm}.
     */
//     private static final class RuntimeFailingPrimitiveWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) {
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return true;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) {
//             throw new RuntimeException("primitive failure");
//         }

//         @Override
//         public String getTypeName(Object o) {
//             return null;
//         }
    }

    /**
     * Writer that throws a {@link RuntimeException} from {@code getTypeName}.
     */
//     private static final class TypeNameFailingWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) {
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return false;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) {
//             // not used
//         }

//         @Override
//         public String getTypeName(Object o) {
//             throw new RuntimeException("type name failure");
//         }
    }

    /**
     * Writer that mimics the special JsonStringWriter shortcut (primitive form + JsonStringWriter instance).
     */
//     private static final class JsonStringWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) {
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return true;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//             // not used in these tests
//         }

//         @Override
//         public String getTypeName(Object o) {
//             return null;
//         }
    }

    /**
     * Writer that simply writes a reference token – used to test the early‑return path of writeOptionalReference.
     */
//     private static final class ReferenceOnlyWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) {
//         }

//         @Override
//         public boolean hasPrimitiveForm(WriterContext context) {
//             return false;
//         }

//         @Override
//         public void writePrimitiveForm(Object o, Writer output, WriterContext context) {
//             // not used
//         }

//         @Override
//         public String getTypeName(Object o) {
//             return null;
//         }
    }

    /**
     * Simple Writer implementation that throws IOException on any write operation.
     */
    private static final class ThrowingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced");
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("forced");
        }

        @Override
        public void close() throws IOException {
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        baos = new ByteArrayOutputStream();
        writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         jsonWriter = new JsonWriter(baos, mockOptions);
        // Default stubbing – can be overridden in individual tests.
        when(mockOptions.isNeverShowingType()).thenReturn(false);
        when(mockOptions.getCustomWriter(any())).thenReturn(null);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        writer.close();
        baos.close();
    }

    /**
     * Helper that invokes the protected {@code writeCustom} method via reflection.
     */
//     private boolean invokeWriteCustom(Class<?> clazz, Object obj, boolean showType, Writer out) throws Exception {
//         Method m = JsonWriter.class.getDeclaredMethod("writeCustom", Class.class, Object.class, boolean.class, Writer.class);
//         m.setAccessible(true);
//         return (boolean) m.invoke(jsonWriter, clazz, obj, showType, out);
//     }

    @Test
    void writeCustom_returnsFalseWhenNoCustomWriter() throws Exception {
        MyClass instance = new MyClass();
        boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
        assertFalse(result, "writeCustom should return false when the class is not custom‑written");
        assertEquals(0, baos.size(), "No JSON should have been written");
    }

    @Test
    void writeCustom_writesObjectWithTypeAndCustomContent() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
        MyClass instance = new MyClass();
        boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
        writer.flush();
        assertTrue(result, "writeCustom should return true when a custom writer handles the object");
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        assertTrue(json.startsWith("{"));
        assertTrue(json.endsWith("}"));
        assertTrue(json.contains("\"@type\":\"MyClass\"") || json.contains("\"type\":\"MyClass\""));
        assertTrue(json.contains("\"myField\":\"myValue\""));
    }

//     @Test
//     void writeCustom_usesReferenceWhenObjectAlreadySeen() throws Exception {
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
//         MyClass instance = new MyClass();
//         var refsField = JsonWriter.class.getDeclaredField("objsReferenced");
//         refsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Long> refs = (Map<Object, Long>) refsField.get(jsonWriter);
//         refs.put(instance, 1L);
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
//         writer.flush();
//         assertTrue(result, "writeCustom should still return true for a referenced object");
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertTrue(json.contains("\"$id\":1") || json.contains("\"$i\":1"));
//         assertTrue(json.contains("\"@type\":\"MyClass\"") || json.contains("\"type\":\"MyClass\""));
//         assertTrue(json.contains("\"myField\":\"myValue\""));
//     }

    @Test
    void writeCustom_respectsNeverShowingTypeOption() throws Exception {
        when(mockOptions.isNeverShowingType()).thenReturn(true);
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
        MyClass instance = new MyClass();
        boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
        writer.flush();
        assertTrue(result);
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        assertFalse(json.contains("@type"));
        assertTrue(json.contains("\"myField\":\"myValue\""));
    }

//     @Test
//     void writeCustom_usesOptionalReferenceShortcut() throws Exception {
//         MyClass instance = new MyClass();
//         var refsField = JsonWriter.class.getDeclaredField("objsReferenced");
//         refsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Long> refs = (Map<Object, Long>) refsField.get(jsonWriter);
//         refs.put(instance, 42L);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new ReferenceOnlyWriter());
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, writer);
//         writer.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertTrue(json.contains("\"$ref\":42") || json.contains("\"$r\":42") || json.contains("\"$id\":42") || json.contains("\"$i\":42"));
//     }

    @Test
    void writeCustom_primitiveForm_notReferenced_noType() throws Exception {
        PrimitiveWriter primWriter = new PrimitiveWriter("42");
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(primWriter);
        MyClass instance = new MyClass();
        boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, writer);
        writer.flush();
        assertTrue(result);
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        assertEquals("\"42\"", json);
    }

//     @Test
//     void writeCustom_primitiveForm_JsonStringWriterShortcut() throws Exception {
//         JsonWriter.JsonClassWriter jsonStringWriter = mock(JsonWriter.JsonClassWriter.class);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(jsonStringWriter);
//         when(jsonStringWriter.hasPrimitiveForm(any())).thenReturn(true);
//         doAnswer(invocation -> {
//             Writer out = invocation.getArgument(1);
//             out.write("\"stringValue\"");
//             return null;
//         }).when(jsonStringWriter).writePrimitiveForm(any(), any(), any());
//         MyClass instance = new MyClass();
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
//         writer.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertEquals("\"stringValue\"", json);
//     }

//     @Test
//     void writeCustom_primitiveForm_referencedObject_skipsPrimitiveShortcut() throws Exception {
//         PrimitiveWriter primWriter = new PrimitiveWriter("99");
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(primWriter);
//         MyClass instance = new MyClass();
//         var refsField = JsonWriter.class.getDeclaredField("objsReferenced");
//         refsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Long> refs = (Map<Object, Long>) refsField.get(jsonWriter);
//         refs.put(instance, 7L);
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, writer);
//         writer.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertTrue(json.startsWith("{"));
//         assertTrue(json.contains("\"$id\":7") || json.contains("\"$i\":7"));
//     }

//     @Test
//     void writeCustom_referencedObject_withType() throws Exception {
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
//         MyClass instance = new MyClass();
//         var refsField = JsonWriter.class.getDeclaredField("objsReferenced");
//         refsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Long> refs = (Map<Object, Long>) refsField.get(jsonWriter);
//         refs.put(instance, 3L);
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
//         writer.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertTrue(json.contains("\"$id\":3") || json.contains("\"$i\":3"));
//         assertTrue(json.contains("\"@type\":\"MyClass\"") || json.contains("\"type\":\"MyClass\""));
//         assertTrue(json.contains("\"myField\":\"myValue\""));
//     }

//     @Test
//     void writeCustom_referencedObject_withoutType_neverShowType() throws Exception {
//         when(mockOptions.isNeverShowingType()).thenReturn(true);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
//         MyClass instance = new MyClass();
//         var refsField = JsonWriter.class.getDeclaredField("objsReferenced");
//         refsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Long> refs = (Map<Object, Long>) refsField.get(jsonWriter);
//         refs.put(instance, 8L);
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
//         writer.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertTrue(json.contains("\"$id\":8") || json.contains("\"$i\":8"));
//         assertFalse(json.contains("@type"));
//         assertTrue(json.contains("\"myField\":\"myValue\""));
//     }

    @Test
    void writeCustom_nonReferencedObject_withType() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
        MyClass instance = new MyClass();
        boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
        writer.flush();
        assertTrue(result);
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        assertTrue(json.contains("\"@type\":\"MyClass\"") || json.contains("\"type\":\"MyClass\""));
        assertTrue(json.contains("\"myField\":\"myValue\""));
        assertFalse(json.contains("$id"));
    }

    @Test
    void writeCustom_nonReferencedObject_withoutType() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
        MyClass instance = new MyClass();
        boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, writer);
        writer.flush();
        assertTrue(result);
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        assertFalse(json.contains("@type"));
        assertTrue(json.contains("\"myField\":\"myValue\""));
        assertTrue(json.startsWith("{") && json.endsWith("}"));
    }

//     @Test
//     void writeCustom_referencedObject_withoutType_showTypeFalse() throws Exception {
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
//         MyClass instance = new MyClass();
//         var refsField = JsonWriter.class.getDeclaredField("objsReferenced");
//         refsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Long> refs = (Map<Object, Long>) refsField.get(jsonWriter);
//         refs.put(instance, 55L);
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, writer);
//         writer.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertTrue(json.contains("\"$id\":55") || json.contains("\"$i\":55"));
//         assertFalse(json.contains("@type"));
//         assertTrue(json.contains("\"myField\":\"myValue\""));
//     }

    @Test
    void writeCustom_primitiveForm_notReferenced_withType_forcesFullObject() throws Exception {
        PrimitiveWriter primWriter = new PrimitiveWriter("123");
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(primWriter);
        MyClass instance = new MyClass();
        boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
        writer.flush();
        assertTrue(result);
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        assertTrue(json.startsWith("{"));
        assertTrue(json.contains("\"@type\":\"MyClass\"") || json.contains("\"type\":\"MyClass\""));
    }

    @Test
    void writeCustom_nullObject_returnsFalseAndWritesNothing() throws Exception {
        boolean result = invokeWriteCustom(Object.class, null, true, writer);
        assertFalse(result);
        assertEquals(0, baos.size());
    }

    @Test
    void writeCustom_ioExceptionFromCustomWriterPropagates() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new FailingWriter());
        MyClass instance = new MyClass();
        IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(MyClass.class, instance, false, writer));
        assertEquals("forced IO failure", ex.getMessage());
    }

    @Test
    void writeCustom_ioExceptionFromOutputWriterPropagates() throws Exception {
        Writer throwing = new ThrowingWriter();
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new MyCustomWriter());
        MyClass instance = new MyClass();
        IOException ex = assertThrows(IOException.class, () -> invokeWriteCustom(MyClass.class, instance, true, throwing));
        assertEquals("forced", ex.getMessage());
    }

//     @Test
//     void writeCustom_nullWriteOptionsCausesNPE() {
//         JsonWriter writerWithNullOptions = new JsonWriter(baos, null);
//         assertThrows(NullPointerException.class, () -> {
//             Method m = JsonWriter.class.getDeclaredMethod("writeCustom", Class.class, Object.class, boolean.class, Writer.class);
//             m.setAccessible(true);
//             m.invoke(writerWithNullOptions, MyClass.class, new MyClass(), true, writer);
//         });
//     }

    @Test
    void writeCustom_nullOutputWriterCausesNPE() {
        assertThrows(NullPointerException.class, () -> invokeWriteCustom(MyClass.class, new MyClass(), true, null));
    }

    @Test
    void writeCustom_missingCustomWriterCausesNPE() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> invokeWriteCustom(MyClass.class, new MyClass(), false, writer));
    }

    @Test
    void writeCustom_uncheckedExceptionFromCustomWriterPropagates() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new RuntimeFailingWriter());
        MyClass instance = new MyClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> invokeWriteCustom(MyClass.class, instance, true, writer));
        assertEquals("forced runtime failure", ex.getMessage());
    }

    @Test
    void writeCustom_uncheckedExceptionFromWritePrimitiveFormPropagates() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new RuntimeFailingPrimitiveWriter());
        MyClass instance = new MyClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> invokeWriteCustom(MyClass.class, instance, false, writer));
        assertEquals("primitive failure", ex.getMessage());
    }

    @Test
    void writeCustom_uncheckedExceptionFromGetTypeNamePropagates() throws Exception {
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(new TypeNameFailingWriter());
        MyClass instance = new MyClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> invokeWriteCustom(MyClass.class, instance, true, writer));
        assertEquals("type name failure", ex.getMessage());
    }

//     @Test
//     void writeCustom_subclassWriterInvokedWhenSuperclassPassed() throws Exception {
//         JsonWriter.JsonClassWriter subWriter = mock(JsonWriter.JsonClassWriter.class);
//         when(mockOptions.getCustomWriter(SubClass.class)).thenReturn(subWriter);
//         when(subWriter.hasPrimitiveForm(any())).thenReturn(false);
//         when(subWriter.getTypeName(any())).thenReturn("SubClass");
//         doAnswer(inv -> {
//             Writer out = inv.getArgument(2);
//             out.write("\"subField\":\"subValue\"");
//             return null;
//         }).when(subWriter).write(any(), anyBoolean(), any(), any());
//         SubClass instance = new SubClass();
//         boolean result = invokeWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, writer);
//         writer.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         assertTrue(json.contains("\"@type\":\"SubClass\"") || json.contains("\"type\":\"SubClass\""));
//         assertTrue(json.contains("\"subField\":\"subValue\""));
//     }
}