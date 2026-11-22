package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeUsingCustomWriter_Test {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    private JsonWriter writerSpy;

    /**
     * Subclass that returns {@code (writer == null)} from writeCustom.
     */
    private static class NullWriterJsonWriter extends JsonWriter {

        NullWriterJsonWriter(OutputStream out) {
            super(out);
        }

        @Override
        protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) {
            return output == null;
        }
    }

    /**
     * Subclass that records the flag passed to writeCustom and always returns true.
     */
    private static class FlagRecordingWriter extends JsonWriter {

        private Boolean recordedFlag;

        FlagRecordingWriter(OutputStream out) {
            super(out);
        }

        @Override
        protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) {
            recordedFlag = showType;
            return true;
        }

        Boolean getRecordedFlag() {
            return recordedFlag;
        }
    }

    /**
     * Subclass whose writeCustom writes a literal string to the supplied writer.
     */
    private static class SideEffectWriter extends JsonWriter {

        SideEffectWriter(OutputStream out) {
            super(out);
        }

        @Override
        protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            output.write("custom:" + o.toString());
            return true;
        }
    }

    /**
     * WriteOptions implementation whose {@code isNeverShowingType()} throws an exception.
     */
//     private static class BadWriteOptions implements WriteOptions {

        @Override
        public boolean isNeverShowingType() {
            throw new IllegalStateException("bad options");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh output stream and JsonWriter for each test
        baos = new ByteArrayOutputStream();
        writer = new JsonWriter(baos);
        // Spy the writer so we can stub the protected writeCustom method when needed
        writerSpy = spy(writer);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer (and underlying stream) are closed after each test
        writerSpy.close();
        baos.close();
    }

    /**
     * Parameter provider for the normal‑flow tests. Each entry contains:
     * <ul>
     *   <li>object to write</li>
     *   <li>showType flag supplied by the caller</li>
     *   <li>writeOptions.isNeverShowingType() value</li>
     *   <li>value that the stubbed writeCustom should return</li>
     *   <li>expected boolean result from writeUsingCustomWriter</li>
     * </ul>
     */
    private static Stream<Arguments> normalFlowProvider() {
        return Stream.of(// writeOptions.isNeverShowingType() == false, showType == true → flag true
        Arguments.of(Integer.valueOf(42), true, false, true, true), // writeOptions.isNeverShowingType() == false, showType == false → flag false
        Arguments.of("sample string", false, false, false, false), // writeOptions.isNeverShowingType() == true, showType == true → flag false
        Arguments.of(new ArrayList<>(), true, true, false, false), // writeOptions.isNeverShowingType() == true, showType == false → flag false
        Arguments.of(new HashMap<>(), false, true, false, false));
    }

    /* -------------------------------------------------------------
     *  Helper method to inject a WriteOptions instance (or null) into a JsonWriter.
     * ------------------------------------------------------------- */
    private static void setWriteOptions(JsonWriter target, WriteOptions options) throws Exception {
        Field f = JsonWriter.class.getDeclaredField("writeOptions");
        f.setAccessible(true);
        f.set(target, options);
    }

    /**
     * Verify that {@code writeUsingCustomWriter} returns the value produced by the
     * protected {@code writeCustom} method when it succeeds.
     */
    @Test
    void testWriteUsingCustomWriterReturnsTrueWhenCustomWriterHandlesObject() throws Exception {
        // Arrange – make writeCustom return true
        doReturn(true).when(writerSpy).writeCustom(any(Class.class), any(), anyBoolean(), any(Writer.class));
        // Act
        boolean result = writerSpy.writeUsingCustomWriter(new Object(), true, new OutputStreamWriter(baos, StandardCharsets.UTF_8));
        // Assert
        assertTrue(result, "writeUsingCustomWriter should return true when writeCustom returns true");
        // Verify that writeCustom was invoked exactly once with the expected arguments
        verify(writerSpy, times(1)).writeCustom(eq(Object.class), any(), eq(true), any(Writer.class));
    }

    /**
     * Verify that {@code writeUsingCustomWriter} wraps any exception thrown by
     * {@code writeCustom} into a {@link JsonIoException}.
     */
    @Test
    void testWriteUsingCustomWriterThrowsJsonIoExceptionWhenCustomWriterFails() throws Exception {
        // Arrange – make writeCustom throw an IOException
        doThrow(new IOException("boom")).when(writerSpy).writeCustom(any(Class.class), any(), anyBoolean(), any(Writer.class));
        // Act & Assert
        JsonIoException ex = assertThrows(JsonIoException.class, () -> writerSpy.writeUsingCustomWriter(new Object(), true, new OutputStreamWriter(baos, StandardCharsets.UTF_8)), "Expected JsonIoException when writeCustom throws an IOException");
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object"), "Exception message should indicate a custom‑writer failure");
        assertNotNull(ex.getCause(), "Cause of JsonIoException should be the original IOException");
        assertEquals(IOException.class, ex.getCause().getClass(), "Cause should be the IOException thrown by writeCustom");
    }

    @ParameterizedTest(name = "[{index}] o={0}, showType={1}, neverShow={2}")
    @MethodSource("normalFlowProvider")
    void testWriteUsingCustomWriterNormalFlow(Object o, boolean showType, boolean neverShow, boolean stubReturn, boolean expectedResult) throws Exception {
        // Create a spy so we can stub writeCustom
        JsonWriter spy = spy(new JsonWriter(baos));
        // Stub writeCustom to return the supplied stubReturn value
        doReturn(stubReturn).when(spy).writeCustom(eq(o.getClass()), eq(o), anyBoolean(), any(Writer.class));
        // Inject a mocked WriteOptions with the required isNeverShowingType() value
        WriteOptions mockOptions = mock(WriteOptions.class);
        when(mockOptions.isNeverShowingType()).thenReturn(neverShow);
        setWriteOptions(spy, mockOptions);
        // Execute the method under test
        boolean result = spy.writeUsingCustomWriter(o, showType, new OutputStreamWriter(baos, StandardCharsets.UTF_8));
        // Verify that the computed flag matches the expectation
        boolean expectedFlag = (!neverShow) && showType;
        verify(spy, times(1)).writeCustom(eq(o.getClass()), eq(o), eq(expectedFlag), any(Writer.class));
        // Assert the final boolean result
        assertEquals(expectedResult, result, "writeUsingCustomWriter should return the value produced by writeCustom");
    }

    /**
     * Verify that a runtime exception thrown by writeCustom is wrapped into a
     * {@link JsonIoException}.
     */
    @Test
    void testWriteUsingCustomWriterRuntimeExceptionIsWrapped() throws Exception {
        JsonWriter spy = spy(new JsonWriter(baos));
        doThrow(new IllegalStateException("illegal state")).when(spy).writeCustom(any(Class.class), any(), anyBoolean(), any(Writer.class));
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spy.writeUsingCustomWriter(new BigInteger("12345"), true, new StringWriter()), "Expected JsonIoException when writeCustom throws a RuntimeException");
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object"));
        assertNotNull(ex.getCause());
        assertEquals(IllegalStateException.class, ex.getCause().getClass());
    }

    /**
     * The method calls {@code o.getClass()} before any null‑check, therefore a
     * {@link NullPointerException} must be thrown directly (not wrapped).
     */
    @Test
    void testWriteUsingCustomWriterNullObjectThrowsNPE() {
        JsonWriter spy = spy(new JsonWriter(baos));
        assertThrows(NullPointerException.class, () -> spy.writeUsingCustomWriter(null, true, new StringWriter()), "Passing a null object should result in NullPointerException");
    }

    @Test
    void testWriteUsingCustomWriterNullWriterIsPropagated() {
        JsonWriter customWriter = new NullWriterJsonWriter(baos);
        boolean result = customWriter.writeUsingCustomWriter(Integer.valueOf(7), true, null);
        assertTrue(result, "writeCustom should receive a null writer and return true");
    }

    @Test
    void testWriteUsingCustomWriterFlagPropagation() throws Exception {
        // Case 1: WriteOptions.isNeverShowingType() == false, showType == true → flag true
        FlagRecordingWriter writer1 = new FlagRecordingWriter(baos);
        WriteOptions opts1 = mock(WriteOptions.class);
        when(opts1.isNeverShowingType()).thenReturn(false);
        setWriteOptions(writer1, opts1);
        assertTrue(writer1.writeUsingCustomWriter(new ArrayList<>(), true, new StringWriter()));
        assertTrue(writer1.getRecordedFlag(), "Flag should be true when neverShowingType is false and showType is true");
        // Case 2: WriteOptions.isNeverShowingType() == false, showType == false → flag false
        FlagRecordingWriter writer2 = new FlagRecordingWriter(baos);
        WriteOptions opts2 = mock(WriteOptions.class);
        when(opts2.isNeverShowingType()).thenReturn(false);
        setWriteOptions(writer2, opts2);
        assertTrue(writer2.writeUsingCustomWriter(new HashMap<>(), false, new StringWriter()));
        assertFalse(writer2.getRecordedFlag(), "Flag should be false when showType is false");
        // Case 3: WriteOptions.isNeverShowingType() == true, showType == true → flag false
        FlagRecordingWriter writer3 = new FlagRecordingWriter(baos);
        WriteOptions opts3 = mock(WriteOptions.class);
        when(opts3.isNeverShowingType()).thenReturn(true);
        setWriteOptions(writer3, opts3);
        assertTrue(writer3.writeUsingCustomWriter("sample", true, new StringWriter()));
        assertFalse(writer3.getRecordedFlag(), "Flag should be false when neverShowingType is true");
        // Case 4: WriteOptions.isNeverShowingType() == true, showType == false → flag false
        FlagRecordingWriter writer4 = new FlagRecordingWriter(baos);
        WriteOptions opts4 = mock(WriteOptions.class);
        when(opts4.isNeverShowingType()).thenReturn(true);
        setWriteOptions(writer4, opts4);
        assertTrue(writer4.writeUsingCustomWriter("sample", false, new StringWriter()));
        assertFalse(writer4.getRecordedFlag(), "Flag should remain false when neverShowingType is true");
    }

    @Test
    void testWriteUsingCustomWriterSideEffectOnWriter() {
        SideEffectWriter writer = new SideEffectWriter(baos);
        StringWriter sw = new StringWriter();
        boolean result = writer.writeUsingCustomWriter("payload", true, sw);
        assertTrue(result, "writeCustom returns true, so result must be true");
        assertEquals("custom:payload", sw.toString(), "Writer must contain the exact side‑effect string produced by writeCustom");
    }

    /**
     * When the internal {@code writeOptions} field is null, evaluating the flag
     * expression throws a {@link NullPointerException} which must be wrapped.
     */
    @Test
    void testWriteUsingCustomWriterWriteOptionsNullIsWrapped() throws Exception {
        JsonWriter writer = new JsonWriter(baos);
        // Force writeOptions to null via reflection
        setWriteOptions(writer, null);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.writeUsingCustomWriter(Integer.valueOf(5), true, new StringWriter()), "Expected JsonIoException when writeOptions is null");
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object"));
        assertNotNull(ex.getCause());
        assertEquals(NullPointerException.class, ex.getCause().getClass(), "Cause should be NullPointerException from accessing writeOptions");
    }

    @Test
    void testWriteUsingCustomWriterWriteOptionsMethodThrowsException() throws Exception {
        JsonWriter writer = new JsonWriter(baos);
        setWriteOptions(writer, new BadWriteOptions());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.writeUsingCustomWriter(new ArrayList<>(), false, new StringWriter()), "Expected JsonIoException when WriteOptions.isNeverShowingType() throws");
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object"));
        assertNotNull(ex.getCause());
        assertEquals(IllegalStateException.class, ex.getCause().getClass(), "Cause should be the IllegalStateException thrown by WriteOptions");
    }
}