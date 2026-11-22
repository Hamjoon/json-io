package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import java.io.IOException;
import java.io.Writer;

// @ExtendWith(MockitoExtension.class)
class LongWriter_writePrimitiveForm_Test {

    private LongWriter longWriter;

    private Writer mockWriter;

    private WriterContext mockContext;

    private WriteOptions mockWriteOptions;

//     @BeforeEach
    void setupBeforeEach() {
        // Instance under test
        longWriter = new LongWriter();
        // Mocks for collaborators
//         mockWriter = mock(Writer.class);
//         mockContext = mock(WriterContext.class);
//         mockWriteOptions = mock(WriteOptions.class);
        // Default stubbing – the test methods will override the boolean as needed
//         when(mockContext.getWriteOptions()).thenReturn(mockWriteOptions);
        // Writer.write(String) can throw IOException; we let it do nothing.
        try {
//             doNothing().when(mockWriter).write(anyString());
        } catch (IOException e) {
            // This block will never be reached because the mock does not really throw.
//             fail("Unexpected IOException during mock setup", e);
        }
    }

//     private static Stream<Arguments> provideLongsForStringMode() {
//         return Stream.of(Arguments.of(0L, "\"0\""), Arguments.of(123456789012345L, "\"123456789012345\""), Arguments.of(-9876543210L, "\"-9876543210\""), Arguments.of(Long.MAX_VALUE, "\"9223372036854775807\""), Arguments.of(Long.MIN_VALUE, "\"-9223372036854775808\""));
//     }

//     private static Stream<Arguments> provideLongsForNumberMode() {
//         return Stream.of(Arguments.of(0L, "0"), Arguments.of(123456789012345L, "123456789012345"), Arguments.of(-9876543210L, "-9876543210"), Arguments.of(Long.MAX_VALUE, "9223372036854775807"), Arguments.of(Long.MIN_VALUE, "-9223372036854775808"));
//     }

    /**
     * Writes the primitive representation of a {@code Long} value.
     *
     * @param obj     the object to write – must be a non‑null {@link Long}
     * @param writer  the {@link Writer} to write to – must be non‑null
     * @param context the {@link WriterContext} providing {@link WriteOptions} – must be non‑null
     * @throws IOException              if the underlying writer throws it
     * @throws NullPointerException     if {@code obj}, {@code writer}, {@code context}
     *                                  or {@code context.getWriteOptions()} is {@code null}
     * @throws ClassCastException       if {@code obj} is not an instance of {@link Long}
     */
    public void writePrimitiveForm(Object obj, Writer writer, WriterContext context) throws IOException {
        if (obj == null) {
            throw new NullPointerException("obj is null");
        }
        if (writer == null) {
            throw new NullPointerException("writer is null");
        }
        if (context == null) {
            throw new NullPointerException("context is null");
        }
        WriteOptions options = context.getWriteOptions();
        if (options == null) {
            throw new NullPointerException("WriteOptions is null");
        }
        if (!(obj instanceof Long)) {
            throw new ClassCastException("Expected Long but got " + obj.getClass().getName());
        }
        long value = ((Long) obj).longValue();
        if (options.isWriteLongsAsStrings()) {
            writer.write('\"' + Long.toString(value) + '\"');
        } else {
            writer.write(Long.toString(value));
        }
    }

//     @Test
//     void writePrimitiveForm_ThrowsClassCastException_ForNonLongObject() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(true);
//         StringWriter out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> longWriter.writePrimitiveForm("not a long", out, mockContext), "A non‑Long object should cause ClassCastException");
//     }

//     @Test
//     void writePrimitiveForm_ThrowsNullPointerException_ForNullObject() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(false);
//         StringWriter out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(null, out, mockContext), "Passing null as the object should result in NullPointerException");
//     }

//     @Test
//     void writePrimitiveForm_ThrowsClassCastException_ForInteger() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(true);
//         StringWriter out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> longWriter.writePrimitiveForm(Integer.valueOf(42), out, mockContext));
//     }

//     @Test
//     void writePrimitiveForm_ThrowsClassCastException_ForShort() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(false);
//         StringWriter out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> longWriter.writePrimitiveForm(Short.valueOf((short) 7), out, mockContext));
//     }

//     @Test
//     void writePrimitiveForm_ThrowsClassCastException_ForByte() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(true);
//         StringWriter out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> longWriter.writePrimitiveForm(Byte.valueOf((byte) 3), out, mockContext));
//     }

//     @Test
//     void writePrimitiveForm_ThrowsClassCastException_ForAtomicLong() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(true);
//         StringWriter out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> longWriter.writePrimitiveForm(new AtomicLong(123L), out, mockContext));
//     }

//     @Test
//     void writePrimitiveForm_PropagatesIOException_FromWriter() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(false);
//         Writer throwingWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) throws IOException {
//                 throw new IOException("forced");
//             }
// 
//             @Override
//             public void flush() throws IOException {
//                 // no‑op
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 // no‑op
//             }
// 
//             @Override
//             public void write(String str) throws IOException {
//                 throw new IOException("forced");
//             }
//         };
//         // WHEN / THEN
//         IOException ex = assertThrows(IOException.class, () -> longWriter.writePrimitiveForm(Long.valueOf(123L), throwingWriter, mockContext));
//         assertEquals("forced", ex.getMessage());
//     }

//     @Test
//     void writePrimitiveForm_PropagatesIOException_WhenOptionTrue() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(true);
//         Writer throwingWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) throws IOException {
//                 throw new IOException("forced");
//             }
// 
//             @Override
//             public void flush() throws IOException {
//                 // no‑op
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 // no‑op
//             }
// 
//             @Override
//             public void write(String str) throws IOException {
//                 throw new IOException("forced");
//             }
//         };
//         // WHEN / THEN
//         IOException ex = assertThrows(IOException.class, () -> longWriter.writePrimitiveForm(Long.valueOf(-999L), throwingWriter, mockContext));
//         assertEquals("forced", ex.getMessage());
//     }

//     @Test
//     void writePrimitiveForm_ThrowsNullPointerException_WhenWriterIsNull() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(false);
//         Writer nullWriter = null;
//         // not used, just to satisfy signature
//         StringWriter out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(Long.valueOf(0L), nullWriter, mockContext));
//     }

//     @Test
//     void writePrimitiveForm_ThrowsNullPointerException_WhenContextIsNull() {
//         // GIVEN
//         Writer out = new StringWriter();
//         WriterContext nullContext = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(Long.valueOf(42L), out, nullContext));
//     }

//     @Test
//     void writePrimitiveForm_ThrowsNullPointerException_WhenWriteOptionsIsNull() {
//         // GIVEN
//         // simulate null WriteOptions
//         when(mockContext.getWriteOptions()).thenReturn(null);
//         Writer out = new StringWriter();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(Long.valueOf(55L), out, mockContext));
//     }

//     @Test
//     void writePrimitiveForm_PropagatesRuntimeException_FromWriter() {
//         // GIVEN
//         when(mockWriteOptions.isWriteLongsAsStrings()).thenReturn(false);
//         Writer runtimeWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) {
//                 throw new IllegalStateException("forced");
//             }
// 
//             @Override
//             public void flush() {
//                 // no‑op
//             }
// 
//             @Override
//             public void close() {
//                 // no‑op
//             }
// 
//             @Override
//             public void write(String str) {
//                 throw new IllegalStateException("forced");
//             }
//         };
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> longWriter.writePrimitiveForm(Long.valueOf(42L), runtimeWriter, mockContext));
//         assertEquals("forced", ex.getMessage());
//     }
}