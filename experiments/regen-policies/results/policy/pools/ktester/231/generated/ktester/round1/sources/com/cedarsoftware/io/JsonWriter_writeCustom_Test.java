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
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeCustom_Test {

    /**
     * The writer under test – a thin subclass that only exposes the protected method.
     */
    private TestJsonWriter writer;

    /**
     * Destination for the JSON text produced by the writer.
     */
    private ByteArrayOutputStream baos;

    /**
     * Mocked {@link WriteOptions} used to control the behaviour of the writer.
     */
    @Mock
//     private WriteOptions mockOptions;

    class RefWriter extends TestJsonWriter {

//         RefWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        protected boolean writeOptionalReference(Object obj) {
            return true;
        }
    }

    /**
     * Helper subclass that makes the protected {@code writeCustom} method visible.
     */
//     private static class TestJsonWriter extends JsonWriter {

//         TestJsonWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        /**
         * Delegates to the protected method we want to test.
         */
//         boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
//             return writeCustom(clazz, o, showType, output);
//         }

        /**
         * Hook points used by a few tests to force exceptional behaviour.
         */
//         @Override
//         protected boolean writeOptionalReference(Object obj) {
//             return super.writeOptionalReference(obj);
//         }

//         @Override
//         protected void writeId(String id) {
//             super.writeId(id);
//         }

//         @Override
//         protected void writeType(String name, Writer output) {
//             super.writeType(name, output);
//         }
    }

    /**
     * Variant that throws an {@link IOException} from {@code writeOptionalReference}.
     */
    private static class IOExceptionOptionalRefWriter extends TestJsonWriter {

//         IOExceptionOptionalRefWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        protected boolean writeOptionalReference(Object obj) {
            // IOException is a checked exception, but the overridden method in JsonWriter
            // declares it, so we can throw it here.
            throw new RuntimeException(new IOException("forced by test"));
        }
    }

    /**
     * Variant that throws an {@link IOException} from {@code writeId}.
     */
    private static class IOExceptionWriteIdWriter extends TestJsonWriter {

//         IOExceptionWriteIdWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        protected void writeId(String id) {
            throw new RuntimeException(new IOException("forced by test"));
        }
    }

    /**
     * Variant that throws an {@link IOException} from {@code writeType}.
     */
    private static class IOExceptionWriteTypeWriter extends TestJsonWriter {

//         IOExceptionWriteTypeWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        protected void writeType(String name, Writer output) {
            throw new RuntimeException(new IOException("forced by test"));
        }
    }

    /**
     * Simple {@link Writer} that always throws {@link IOException}.
     */
    private static class FaultyWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("faulty");
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("faulty");
        }

        @Override
        public void close() throws IOException {
            /* no‑op */
        }
    }

    /**
     * Simple POJO used in many tests.
     */
    private static final class MyClass {
    }

//     class RefWriter extends TestJsonWriter {

        RefWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        protected boolean writeOptionalReference(Object obj) {
            return true;
        }
    }

    /**
     * Helper writer that pretends the object has already been referenced.
     */
    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Fresh output buffer for each test.
        baos = new ByteArrayOutputStream();
        writer = new TestJsonWriter(baos, mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer is closed after each test.
//         writer.close();
    }

    /**
     * Utility to inject a value into a private field via reflection.
     */
    private static void setPrivateField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Utility to pre‑populate the {@code objsReferenced} map.
     */
//     private static void addReference(JsonWriter writer, Object obj, long id) {
//         @SuppressWarnings("unchecked")
//         Map<Object, Long> map = (Map<Object, Long>) getPrivateField(writer, "objsReferenced");
//         map.put(obj, id);
//     }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void writeCustom_returnsFalseWhenNoCustomWriter() throws IOException {
        // GIVEN – a class that has no custom writer registered.
        when(mockOptions.isNeverShowingType()).thenReturn(false);
        when(mockOptions.getCustomWriter(any())).thenReturn(null);
        Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
        String payload = "plain string";
        // WHEN
        boolean result = writer.callWriteCustom(String.class, payload, true, out);
        out.flush();
        // THEN
        assertFalse(result, "writeCustom should return false when no custom writer is found");
        assertEquals(0, baos.size(), "No output should be produced");
    }

//     @Test
//     void writeCustom_usesPrimitiveFormWhenWriterDeclaresIt() throws IOException {
//         // GIVEN – a custom writer that reports having a primitive form.
//         JsonClassWriter primitiveWriter = new JsonClassWriter() {
// 
//             @Override
//             public boolean hasPrimitiveForm(WriterContext context) {
//                 return true;
//             }
// 
//             @Override
//             public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
//                 output.write("123");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "MyClass";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(primitiveWriter);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         MyClass instance = new MyClass();
//         // WHEN
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, out);
//         out.flush();
//         // THEN
//         assertTrue(result, "writeCustom should return true for a primitive‑form writer");
//         assertEquals("123", baos.toString(StandardCharsets.UTF_8), "Primitive form should be written without surrounding braces");
//     }

//     @Test
//     void writeCustom_writesFullObjectWhenNoPrimitiveForm() throws IOException {
//         // GIVEN – a custom writer that does NOT have a primitive form.
//         JsonClassWriter objectWriter = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 // Write a simple field – the surrounding braces and @type are added by writeCustom.
//                 output.write("\"value\":42");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "MyClass";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(objectWriter);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         MyClass instance = new MyClass();
//         // WHEN
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, out);
//         out.flush();
//         // THEN
//         assertTrue(result, "writeCustom should return true for a regular custom writer");
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"), "Output must be a JSON object surrounded by braces");
//         assertTrue(json.contains("\"@type\":\"MyClass\""), "When showType==true the @type meta‑key must be present");
//         assertTrue(json.contains("\"value\":42"), "Custom writer content must be present inside the object");
//     }

//     @Test
//     void neverShowingTypeOverridesShowTypeFlag() throws IOException {
//         JsonClassWriter objectWriter = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 output.write("\"val\":1");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "NeverShow";
//             }
//         };
//         // forces showType = false
//         when(mockOptions.isNeverShowingType()).thenReturn(true);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(objectWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         // caller asks for type, but options override it
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, new MyClass(), true, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertFalse(json.contains("\"@type\""), "type should be omitted because options forbid it");
//         writer.close();
//     }

//     @Test
//     void writeCustom_returnsTrueWhenOptionalReferenceAlreadyWritten() throws IOException {
//         // Subclass that forces writeOptionalReference to return true.
//         class RefWriter extends TestJsonWriter {
// 
//             RefWriter(OutputStream out, WriteOptions options) {
//                 super(out, options);
//             }
// 
//             @Override
//             protected boolean writeOptionalReference(Object obj) {
//                 return true;
//             }
//         }
//         RefWriter writer = new RefWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, new MyClass(), false, out);
//         out.flush();
//         assertTrue(result);
//         assertEquals(0, baos.size(), "No JSON should be emitted when reference shortcut is taken");
//         writer.close();
//     }

//     @Test
//     void primitiveFormWithJsonStringWriterIsAlwaysUsed() throws Exception {
//         // Attempt to load the internal JsonStringWriter class.
//         Class<?> jsonStringWriterClass = Class.forName("com.cedarsoftware.io.Writers$JsonStringWriter");
//         JsonClassWriter jsonStringWriter = (JsonClassWriter) jsonStringWriterClass.getDeclaredConstructor().newInstance();
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(String.class)).thenReturn(jsonStringWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(String.class, "custom", true, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         // The exact payload depends on JsonStringWriter implementation; we only assert
//         // that the output does NOT start with '{' which would indicate a full object.
//         assertFalse(json.startsWith("{"), "JsonStringWriter should emit primitive JSON without braces");
//         writer.close();
//     }

//     @Test
//     void objectWithReferenceAndTypeWritesIdAndTypeAndBody() throws IOException {
//         JsonClassWriter objectWriter = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 output.write("\"field\":\"value\"");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "RefAndType";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(objectWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         MyClass instance = new MyClass();
//         // simulate that the object has already been visited
//         addReference(writer, instance, 42L);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertTrue(json.contains("\"@id\""));
//         assertTrue(json.contains("\"@type\":\"RefAndType\""));
//         assertTrue(json.contains("\"field\":\"value\""));
//         writer.close();
//     }

//     @Test
//     void objectWithoutReferenceButWithTypeWritesOnlyTypeAndBody() throws IOException {
//         JsonClassWriter objectWriter = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 output.write("\"x\":9");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "OnlyType";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(objectWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, new MyClass(), true, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertFalse(json.contains("\"@id\""));
//         assertTrue(json.contains("\"@type\":\"OnlyType\""));
//         assertTrue(json.contains("\"x\":9"));
//         writer.close();
//     }

//     @Test
//     void objectWithoutReferenceAndWithoutTypeWritesOnlyBody() throws IOException {
//         JsonClassWriter objectWriter = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 output.write("\"a\":true");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "NoMeta";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(objectWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, new MyClass(), false, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertFalse(json.contains("\"@id\""));
//         assertFalse(json.contains("\"@type\""));
//         assertTrue(json.contains("\"a\":true"));
//         writer.close();
//     }

//     @Test
//     void referencedObjectWithoutTypeAndPrimitiveWriter() throws IOException {
//         JsonClassWriter primitiveWriter = new JsonClassWriter() {
// 
//             @Override
//             public boolean hasPrimitiveForm(WriterContext ctx) {
//                 return true;
//             }
// 
//             @Override
//             public void writePrimitiveForm(Object o, Writer output, WriterContext ctx) throws IOException {
//                 output.write("99");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "PrimRefNoType";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(primitiveWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         MyClass instance = new MyClass();
//         // mark as referenced
//         addReference(writer, instance, 7L);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertTrue(json.contains("\"@id\""));
//         assertFalse(json.contains("\"@type\""));
//         assertTrue(json.contains("99"));
//         writer.close();
//     }

//     @Test
//     void referencedObjectWithTypeAndPrimitiveWriter() throws IOException {
//         JsonClassWriter primitiveWriter = new JsonClassWriter() {
// 
//             @Override
//             public boolean hasPrimitiveForm(WriterContext ctx) {
//                 return true;
//             }
// 
//             @Override
//             public void writePrimitiveForm(Object o, Writer output, WriterContext ctx) throws IOException {
//                 output.write("777");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "PrimRefWithType";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(primitiveWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         MyClass instance = new MyClass();
//         addReference(writer, instance, 88L);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, true, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertTrue(json.contains("\"@id\""));
//         assertTrue(json.contains("\"@type\":\"PrimRefWithType\""));
//         assertTrue(json.contains("777"));
//         writer.close();
//     }

//     @Test
//     void nonReferencedObjectWithTypeAndPrimitiveWriter() throws IOException {
//         JsonClassWriter primitiveWriter = new JsonClassWriter() {
// 
//             @Override
//             public boolean hasPrimitiveForm(WriterContext ctx) {
//                 return true;
//             }
// 
//             @Override
//             public void writePrimitiveForm(Object o, Writer output, WriterContext ctx) throws IOException {
//                 output.write("555");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "PrimNoRefWithType";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(primitiveWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, new MyClass(), true, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertFalse(json.contains("\"@id\""));
//         assertTrue(json.contains("\"@type\":\"PrimNoRefWithType\""));
//         assertTrue(json.contains("555"));
//         writer.close();
//     }

//     @Test
//     void referencedObjectWithoutTypeAndNonPrimitiveWriter() throws IOException {
//         JsonClassWriter objectWriter = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 output.write("\"data\":\"xyz\"");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "ObjRefNoType";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(objectWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         MyClass instance = new MyClass();
//         addReference(writer, instance, 33L);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, instance, false, out);
//         out.flush();
//         assertTrue(result);
//         String json = baos.toString(StandardCharsets.UTF_8);
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//         assertTrue(json.contains("\"@id\""));
//         assertFalse(json.contains("\"@type\""));
//         assertTrue(json.contains("\"data\":\"xyz\""));
//         writer.close();
//     }

//     @Test
//     void nullObjectNotEligibleForCustomWriting() throws IOException {
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         // isCustomWrittenClass will return false for null, so we don't need a custom writer
//         when(mockOptions.getCustomWriter(any())).thenReturn(null);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         boolean result = writer.callWriteCustom(JsonWriter_writeCustom_Test.MyClass.class, null, true, out);
//         out.flush();
//         assertFalse(result);
//         assertEquals(0, baos.size());
//         writer.close();
//     }

    @Test
    void nullOutputWriterThrowsNullPointerException() {
        TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
        assertThrows(NullPointerException.class, () -> writer.callWriteCustom(MyClass.class, new MyClass(), true, null));
    }

//     @Test
//     void writerThrowsIOExceptionIsPropagated() {
//         JsonClassWriter objectWriter = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 output.write("\"should not matter\"");
//             }
// 
//             @Override
//             public String getTypeName(Object o) {
//                 return "Any";
//             }
//         };
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(objectWriter);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         FaultyWriter faulty = new FaultyWriter();
//         assertThrows(IOException.class, () -> writer.callWriteCustom(MyClass.class, new MyClass(), false, faulty));
//     }

    @Test
    void nullWriteOptionsCausesNullPointerException() throws Exception {
        TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
        // inject null into the private field
        setPrivateField(writer, "writeOptions", null);
        Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
        assertThrows(NullPointerException.class, () -> writer.callWriteCustom(MyClass.class, new MyClass(), true, out));
    }

//     @Test
//     void missingCustomWriterLeadsToNPE() {
//         // Simulate that isCustomWrittenClass returns true (by stubbing a method that
//         // we assume exists on WriteOptions). The subsequent null writer causes NPE.
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         // The real JsonWriter checks its own isCustomWrittenClass method which in turn
//         // asks the WriteOptions; we make the mock return true for any class.
//         try {
//             Method isCustomWrittenClass = WriteOptions.class.getMethod("isCustomWrittenClass", Class.class, Object.class);
//             when(isCustomWrittenClass.invoke(mockOptions, any(Class.class), any())).thenReturn(true);
//         } catch (NoSuchMethodException ignored) {
//             /* if the method does not exist we rely on default behaviour */
//         }
//         // writer missing -> NPE later
//         when(mockOptions.getCustomWriter(any())).thenReturn(null);
//         TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         assertThrows(NullPointerException.class, () -> writer.callWriteCustom(MyClass.class, new MyClass(), false, out));
//     }

    @Test
    void writeOptionalReferenceThrowsIOExceptionIsPropagated() {
        IOExceptionOptionalRefWriter writer = new IOExceptionOptionalRefWriter(baos, mockOptions);
        Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
        // The overridden method throws a RuntimeException wrapping the IOException,
        // which JsonWriter will unwrap and re‑throw as IOException.
        assertThrows(IOException.class, () -> writer.callWriteCustom(MyClass.class, new MyClass(), false, out));
    }

//     @Test
//     void writeIdThrowsIOExceptionIsPropagated() throws Exception {
//         // Pre‑populate reference map so that writeId is reached.
//         IOExceptionWriteIdWriter writer = new IOExceptionWriteIdWriter(baos, mockOptions);
//         MyClass instance = new MyClass();
//         addReference(writer, instance, 1L);
//         when(mockOptions.isNeverShowingType()).thenReturn(false);
//         JsonClassWriter dummy = new JsonClassWriter() {
// 
//             @Override
//             public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
//                 output.write("\"dummy\":0");
//             }
//         };
//         when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(dummy);
//         Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
//         assertThrows(IOException.class, () -> writer.callWriteCustom(MyClass.class, instance, false, out));
//     }

    @Test
    void writeTypeThrowsIOExceptionIsPropagated() throws Exception {
        // No reference, but showType = true forces writeType().
        IOExceptionWriteTypeWriter writer = new IOExceptionWriteTypeWriter(baos, mockOptions);
        when(mockOptions.isNeverShowingType()).thenReturn(false);
        JsonClassWriter dummy = new JsonClassWriter() {

            @Override
            public void write(Object o, boolean showType, Writer output, WriterContext ctx) throws IOException {
                output.write("\"x\":1");
            }
        };
        when(mockOptions.getCustomWriter(JsonWriter_writeCustom_Test.MyClass.class)).thenReturn(dummy);
        Writer out = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> writer.callWriteCustom(MyClass.class, new MyClass(), true, out));
    }
}