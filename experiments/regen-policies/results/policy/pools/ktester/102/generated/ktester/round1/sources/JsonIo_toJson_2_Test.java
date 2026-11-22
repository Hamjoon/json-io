package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.*;
import java.util.stream.Stream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJson_2_Test {

    /**
     * Per‑test clean‑up – ensures that any static mocks are released.
     */
    @AfterEach
    void teardownAfterEach() {
        // Reset Mockito's static mocking (if any) to avoid cross‑test interference.
        Mockito.framework().clearInlineMocks();
    }

    private static Stream<Arguments> closeStreamProvider() {
        return Stream.of(Arguments.of(true, "close called"), Arguments.of(false, "close not called"));
    }

    /**
     * Verify that a {@code null} OutputStream triggers the expected exception.
     */
    @Test
    void toJson_nullOutputStream_throwsException() {
        WriteOptions opts = mock(WriteOptions.class);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> JsonIo.toJson(null, new Object(), opts));
        assertTrue(ex.getMessage().contains("OutputStream cannot be null"));
    }

    /**
     * When {@code writeOptions} is {@code null} the method must fall back to the default options.
     */
    @Test
    void toJson_nullWriteOptions_usesDefault() {
        try (MockedStatic<WriteOptionsBuilder> staticBuilder = mockStatic(WriteOptionsBuilder.class)) {
            WriteOptions defaultOpts = mock(WriteOptions.class);
            when(defaultOpts.isCloseStream()).thenReturn(false);
            staticBuilder.when(WriteOptionsBuilder::getDefaultWriteOptions).thenReturn(defaultOpts);
            // Capture constructor arguments
            List<Object[]> ctorArgs = new ArrayList<>();
            try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
                ctorArgs.add(context.arguments().toArray());
                // writer.write(...) will be called – we let it succeed.
                doNothing().when(mock).write(any());
            })) {
                OutputStream out = new ByteArrayOutputStream();
                JsonIo.toJson(out, Map.of("name", "John", "age", 30), null);
                // Exactly one JsonWriter must have been instantiated.
                assertEquals(1, mockedWriter.constructed().size(), "JsonWriter should be instantiated once");
                // Verify the constructor arguments: the second argument must be the default options.
                assertEquals(2, ctorArgs.get(0).length, "JsonWriter constructor receives two arguments");
                assertSame(defaultOpts, ctorArgs.get(0)[1], "The default WriteOptions instance must be passed to the writer");
            }
        }
    }

    /**
     * When {@code isCloseStream()} is true the writer (and thus the stream) must be closed.
     */
    @Test
    void toJson_closeStreamOption_closesWriter() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(true);
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            // writer.write(...) should be called – we simply let it succeed.
            doNothing().when(mock).write(any());
            // writer.close() should be called – we let it succeed.
            doNothing().when(mock).close();
        })) {
            OutputStream out = new ByteArrayOutputStream();
            JsonIo.toJson(out, "payload", opts);
            // Verify that a JsonWriter was created.
            assertEquals(1, mockedWriter.constructed().size(), "Exactly one JsonWriter should be constructed");
            JsonWriter writerMock = mockedWriter.constructed().get(0);
            // Verify that write() was invoked with the supplied source object.
            verify(writerMock, times(1)).write("payload");
            // Verify that close() was invoked because the option requests it.
            verify(writerMock, times(1)).close();
        }
    }

    /**
     * When {@code isCloseStream()} is false the writer must not close the stream.
     */
    @Test
    void toJson_doNotCloseStreamOption_leavesWriterOpen() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(false);
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            doNothing().when(mock).write(any());
            // close() should *not* be called – we leave the default behaviour.
        })) {
            OutputStream out = new ByteArrayOutputStream();
            JsonIo.toJson(out, 12345, opts);
            assertEquals(1, mockedWriter.constructed().size(), "Exactly one JsonWriter should be constructed");
            JsonWriter writerMock = mockedWriter.constructed().get(0);
            verify(writerMock, times(1)).write(12345);
            // close() must never be called.
            verify(writerMock, never()).close();
        }
    }

    /**
     * If the underlying JsonWriter throws an exception, it must be wrapped in JsonIoException.
     */
    @Test
    void toJson_writerThrows_exceptionWrappedInJsonIoException() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(false);
        RuntimeException cause = new RuntimeException("boom");
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            doThrow(cause).when(mock).write(any());
        })) {
            OutputStream out = new ByteArrayOutputStream();
            JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(out, "any", opts));
            assertSame(cause, ex.getCause(), "The original exception should be set as the cause of JsonIoException");
            assertTrue(ex.getMessage().contains("Unable to convert object"), "Exception message should contain the expected prefix");
        }
    }

    @Test
    void toJson_nullSource_defaultOptions_writesLiteralNull() {
        try (MockedStatic<WriteOptionsBuilder> staticBuilder = mockStatic(WriteOptionsBuilder.class)) {
            WriteOptions defaultOpts = mock(WriteOptions.class);
            when(defaultOpts.isCloseStream()).thenReturn(false);
            staticBuilder.when(WriteOptionsBuilder::getDefaultWriteOptions).thenReturn(defaultOpts);
            try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
                // Simulate real writer behaviour: write the JSON literal "null"
                OutputStream out = (OutputStream) context.arguments().get(0);
                doAnswer(invocation -> {
                    out.write("null".getBytes(StandardCharsets.UTF_8));
                    return null;
                }).when(mock).write(isNull());
            })) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                // writeOptions null → default
                JsonIo.toJson(out, null, null);
                assertEquals("null", out.toString(StandardCharsets.UTF_8));
                // Verify writer was not closed (default closeStream = false)
                JsonWriter writerMock = mockedWriter.constructed().get(0);
                verify(writerMock, never()).close();
            }
        }
    }

    @Test
    void toJson_nullSource_closeStreamTrue_writesLiteralNullAndCloses() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(true);
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            OutputStream out = (OutputStream) context.arguments().get(0);
            doAnswer(invocation -> {
                out.write("null".getBytes(StandardCharsets.UTF_8));
                return null;
            }).when(mock).write(isNull());
            doNothing().when(mock).close();
        })) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonIo.toJson(out, null, opts);
            assertEquals("null", out.toString(StandardCharsets.UTF_8));
            JsonWriter writerMock = mockedWriter.constructed().get(0);
            verify(writerMock, times(1)).close();
        }
    }

    @Test
    void toJson_outputStreamThrowsIOException_wrappedInJsonIoException() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(false);
        // OutputStream that throws on any write
        OutputStream badOut = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("boom");
            }
        };
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            // writer.write delegates to the underlying stream, which will throw
            doCallRealMethod().when(mock).write(any());
        })) {
            JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(badOut, "test", opts));
            assertTrue(ex.getCause() instanceof IOException);
            assertEquals("boom", ex.getCause().getMessage());
        }
    }

    @Test
    void toJson_prettyPrintOption_passedToWriter() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(false);
        // assuming such getter exists
        when(opts.isPrettyPrint()).thenReturn(true);
        // Capture constructor arguments
        List<Object[]> ctorArgs = new ArrayList<>();
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            ctorArgs.add(context.arguments().toArray());
            doNothing().when(mock).write(any());
        })) {
            OutputStream out = new ByteArrayOutputStream();
            Map<String, Object> source = Map.of("name", "Alice", "age", 25, "address", Map.of("city", "Wonderland", "zip", "12345"));
            JsonIo.toJson(out, source, opts);
            // Verify the WriteOptions instance passed to the constructor is the same mock.
            assertSame(opts, ctorArgs.get(0)[1], "Pretty‑print flag must travel inside the WriteOptions");
        }
    }

    @Test
    void toJson_useSingleQuotesOption_passedToWriter() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(false);
        // No need to stub a non‑existent method; we only verify the instance is passed through.
        List<Object[]> ctorArgs = new ArrayList<>();
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            ctorArgs.add(context.arguments().toArray());
            doNothing().when(mock).write(any());
        })) {
            OutputStream out = new ByteArrayOutputStream();
            JsonIo.toJson(out, "sample", opts);
            // Verify that the WriteOptions mock is the second constructor argument.
            assertSame(opts, ctorArgs.get(0)[1], "Custom flag useSingleQuotes must be present in WriteOptions");
        }
    }

    @Test
    void toJson_closeStreamTrue_writerCloseCalledExactlyOnce() {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(true);
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> {
            doNothing().when(mock).write(any());
            // close() may be called by the method; we count invocations.
            doNothing().when(mock).close();
        })) {
            OutputStream out = new ByteArrayOutputStream();
            JsonIo.toJson(out, List.of("a", "b"), opts);
            JsonWriter writerMock = mockedWriter.constructed().get(0);
            // exactly once
            verify(writerMock, times(1)).close();
        }
    }

    @ParameterizedTest(name = "closeStream={0} → {1}")
    @MethodSource("closeStreamProvider")
    void toJson_parameterizedCloseStream(boolean closeStream, String expectation) {
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isCloseStream()).thenReturn(closeStream);
        try (MockedConstruction<JsonWriter> mockedWriter = mockConstruction(JsonWriter.class, (mock, context) -> doNothing().when(mock).write(any()))) {
            OutputStream out = new ByteArrayOutputStream();
            JsonIo.toJson(out, "payload", opts);
            JsonWriter writerMock = mockedWriter.constructed().get(0);
            verify(writerMock, times(1)).write("payload");
            if (closeStream) {
                verify(writerMock, times(1)).close();
            } else {
                verify(writerMock, never()).close();
            }
        }
    }
}
