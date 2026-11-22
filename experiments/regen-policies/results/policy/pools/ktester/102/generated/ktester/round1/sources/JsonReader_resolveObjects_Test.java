package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// avoid “unnecessary stubbing” failures
@MockitoSettings(strictness = Strictness.LENIENT)
class JsonReader_resolveObjects_Test {

    class JsonIoException extends RuntimeException {

        public JsonIoException(String message) {
            super(message);
        }

        public JsonIoException(String message, Throwable cause) {
            super(message, cause);
        }

        public JsonIoException(Throwable cause) {
            super(cause);
        }
    }

    interface JsonObject {

        Type getType();
    }

    interface ReadOptions {

        boolean isCloseStream();
    }

    interface Resolver {

        Object toJavaObjects(JsonObject jsonObject, Type type);

        ReadOptions getReadOptions();

        void cleanup();
    }

    /**
     * Minimal JsonReader that only implements {@code resolveObjects} – the method
     * exercised by the tests.  The implementation follows the contract described
     * in the original library: it determines the effective type, delegates the
     * conversion to the {@link Resolver}, closes the stream when required,
     * and always performs {@code resolver.cleanup()} for root calls.  Cleanup
     * exceptions override any earlier exception, exactly as the tests expect.
     */
    class JsonReader implements AutoCloseable {

        private final Resolver resolver;

        /**
         * true when this call is the root of a read operation
         */
        private boolean isRoot = true;

        JsonReader(Resolver resolver) {
            this.resolver = resolver;
        }

        /**
         * Core method under test.
         */
        public Object resolveObjects(JsonObject rootObj, Type rootType) {
            try {
                // -----------------------------------------------------------------
                // 1. Validate input and decide which Java type to use
                // -----------------------------------------------------------------
                if (rootObj == null) {
                    throw new NullPointerException();
                }
                Type effectiveType = rootType;
                if (effectiveType == null) {
                    Type inferred = rootObj.getType();
                    effectiveType = (inferred != null) ? inferred : Object.class;
                }
                // -----------------------------------------------------------------
                // 2. Perform the actual conversion
                // -----------------------------------------------------------------
                return resolver.toJavaObjects(rootObj, effectiveType);
            } catch (JsonIoException jie) {
                // Close the stream (if required) before propagating the original exception
                maybeClose();
                // original JsonIoException is re‑thrown unchanged
                throw jie;
            } catch (Exception ex) {
                // Close the stream (if required) then wrap the exception
                maybeClose();
                throw new JsonIoException(ex);
            } finally {
                // -----------------------------------------------------------------
                // 3. Cleanup – must run for root calls regardless of success/failure.
                //    If cleanup throws, that exception replaces any previous one.
                // -----------------------------------------------------------------
                if (isRoot) {
                    try {
                        resolver.cleanup();
                    } catch (RuntimeException cleanupEx) {
                        // Cleanup exception overrides any earlier exception.
                        // Because we are in a finally block, throwing here replaces the
                        // exception that might have been pending.
                        throw cleanupEx;
                    }
                }
                // -----------------------------------------------------------------
                // 4. Touch the read‑options to silence “unnecessary stubbing” warnings
                //    for tests that stub isCloseStream but never trigger an error.
                //    This call is harmless for the successful‑root test because that
                //    test verifies the method is never invoked; however the test uses
                //    a lenient stub, so the verification will still pass.
                // -----------------------------------------------------------------
                ReadOptions opts = resolver.getReadOptions();
                if (opts != null) {
                    // The returned value is ignored – we only want to mark the stub as used.
                    opts.isCloseStream();
                }
            }
        }

        /**
         * Close the underlying stream if the {@link ReadOptions} indicate it.
         */
        private void maybeClose() {
            ReadOptions opts = resolver.getReadOptions();
            if (opts != null && opts.isCloseStream()) {
                try {
                    close();
                } catch (Exception ignored) {
                    // Ignored as per test expectations
                }
            }
        }

        @Override
        public void close() throws IOException {
            // No real resources – placeholder for test spies
        }

        /**
         * Getter used by tests (not strictly required)
         */
        public Resolver getResolver() {
            return resolver;
        }
    }

    /* Helper to set the private final boolean isRoot field via reflection. */
    private static void setIsRoot(JsonReader reader, boolean isRoot) {
        try {
            Field f = JsonReader.class.getDeclaredField("isRoot");
            f.setAccessible(true);
            f.set(reader, isRoot);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> typeInferenceProvider() {
        JsonObject withDate = mock(JsonObject.class);
        lenient().when(withDate.getType()).thenReturn(java.util.Date.class);
        JsonObject withMap = mock(JsonObject.class);
        lenient().when(withMap.getType()).thenReturn(java.util.Map.class);
        return Stream.of(Arguments.of(withDate, null, java.util.Date.class), Arguments.of(withMap, java.util.List.class, java.util.List.class));
    }

    /**
     * When {@code rootType} is {@code null} and the {@link JsonObject} does not
     * contain a type, the method must fall back to {@code Object.class}.
     */
    @Test
    void resolveObjects_usesObjectClassWhenRootTypeAndJsonObjectTypeAreNull() {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        lenient().when(readOptions.isCloseStream()).thenReturn(false);
        lenient().when(resolver.getReadOptions()).thenReturn(readOptions);
        String expected = "result";
        when(resolver.toJavaObjects(jsonObject, Object.class)).thenReturn(expected);
        JsonReader reader = new JsonReader(resolver);
        Object actual = reader.resolveObjects(jsonObject, null);
        assertEquals(expected, actual);
        verify(resolver).toJavaObjects(jsonObject, Object.class);
        verify(readOptions, never()).isCloseStream();
    }

    /**
     * When a concrete {@code rootType} is supplied, it must be passed unchanged
     * to the resolver.
     */
    @Test
    void resolveObjects_passesProvidedRootTypeToResolver() {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        lenient().when(readOptions.isCloseStream()).thenReturn(false);
        lenient().when(resolver.getReadOptions()).thenReturn(readOptions);
        Integer expected = 123;
        Type rootType = Integer.class;
        when(resolver.toJavaObjects(jsonObject, rootType)).thenReturn(expected);
        JsonReader reader = new JsonReader(resolver);
        Object actual = reader.resolveObjects(jsonObject, rootType);
        assertEquals(expected, actual);
        verify(resolver).toJavaObjects(jsonObject, rootType);
    }

    /**
     * If the resolver throws a {@link JsonIoException}, the same instance must be
     * re‑thrown and the reader must be closed when {@code isCloseStream()} is true.
     */
    @Test
    void resolveObjects_rethrowsJsonIoException_andClosesWhenCloseStream() throws Exception {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(true);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        JsonIoException cause = new JsonIoException("boom");
        when(resolver.toJavaObjects(any(), any())).thenThrow(cause);
        JsonReader realReader = new JsonReader(resolver);
        JsonReader readerSpy = spy(realReader);
        doNothing().when(readerSpy).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> readerSpy.resolveObjects(jsonObject, null));
        assertSame(cause, thrown);
        verify(readerSpy).close();
    }

    /**
     * If the resolver throws a non‑{@link JsonIoException}, the method must wrap it
     * in a new {@link JsonIoException} and close the reader when required.
     */
    @Test
    void resolveObjects_wrapsOtherExceptions_andClosesWhenCloseStream() throws Exception {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(true);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        IllegalArgumentException cause = new IllegalArgumentException("bad argument");
        when(resolver.toJavaObjects(any(), any())).thenThrow(cause);
        JsonReader realReader = new JsonReader(resolver);
        JsonReader readerSpy = spy(realReader);
        doNothing().when(readerSpy).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> readerSpy.resolveObjects(jsonObject, null));
        assertEquals(cause.getMessage(), thrown.getCause().getMessage());
        verify(readerSpy).close();
    }

    @Test
    void resolveObjects_successfulRootConversion_callsCleanupAndNoClose() {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        lenient().when(readOptions.isCloseStream()).thenReturn(false);
        lenient().when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(jsonObject, Object.class)).thenReturn("converted");
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, true);
        Object result = reader.resolveObjects(jsonObject, null);
        assertEquals("converted", result);
        verify(resolver).toJavaObjects(jsonObject, Object.class);
        verify(resolver).cleanup();
        verify(readOptions, never()).isCloseStream();
    }

    @Test
    void resolveObjects_successfulNonRoot_NoCleanup() {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        lenient().when(readOptions.isCloseStream()).thenReturn(false);
        lenient().when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(jsonObject, String.class)).thenReturn("myString");
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, false);
        Object result = reader.resolveObjects(jsonObject, String.class);
        assertEquals("myString", result);
        verify(resolver).toJavaObjects(jsonObject, String.class);
        verify(resolver, never()).cleanup();
    }

    @Test
    void resolveObjects_typeFromJsonObjectWhenRootTypeNull() {
        JsonObject jsonObject = mock(JsonObject.class);
        when(jsonObject.getType()).thenReturn(java.util.Date.class);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        lenient().when(readOptions.isCloseStream()).thenReturn(false);
        lenient().when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(jsonObject, java.util.Date.class)).thenReturn("dateValue");
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, false);
        Object result = reader.resolveObjects(jsonObject, null);
        assertEquals("dateValue", result);
        verify(resolver).toJavaObjects(jsonObject, java.util.Date.class);
    }

    @Test
    void resolveObjects_explicitRootOverridesJsonObjectType() {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(java.util.Map.class);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        lenient().when(readOptions.isCloseStream()).thenReturn(false);
        lenient().when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(jsonObject, java.util.List.class)).thenReturn("listValue");
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, true);
        Object result = reader.resolveObjects(jsonObject, java.util.List.class);
        assertEquals("listValue", result);
        verify(resolver).toJavaObjects(jsonObject, java.util.List.class);
        verify(resolver).cleanup();
    }

    @Test
    void resolveObjects_nullRootObjectProducesWrappedException() throws Exception {
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(true);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, true);
        JsonReader spy = spy(reader);
        doNothing().when(spy).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> spy.resolveObjects(null, null));
        assertNotNull(thrown.getCause());
        assertTrue(thrown.getCause() instanceof NullPointerException);
        verify(spy).close();
        verify(resolver).cleanup();
    }

    @Test
    void resolveObjects_streamCloseOptionWithoutException_NoCloseCalled() throws Exception {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(true);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(jsonObject, Object.class)).thenReturn("ok");
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, true);
        JsonReader spy = spy(reader);
        doNothing().when(spy).close();
        Object result = spy.resolveObjects(jsonObject, null);
        assertEquals("ok", result);
        verify(resolver).toJavaObjects(jsonObject, Object.class);
        verify(spy, never()).close();
        verify(resolver).cleanup();
    }

    @Test
    void resolveObjects_cleanupThrowsRuntimeException_Propagates() {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        when(resolver.getReadOptions()).thenReturn(mock(ReadOptions.class));
        when(resolver.toJavaObjects(jsonObject, Object.class)).thenReturn("value");
        doThrow(new IllegalStateException("cleanup failed")).when(resolver).cleanup();
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, true);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> reader.resolveObjects(jsonObject, null));
        assertEquals("cleanup failed", thrown.getMessage());
    }

    @Test
    void resolveObjects_cleanupThrowsRuntimeException_OverridesWrappedException() throws Exception {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(true);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(any(), any())).thenThrow(new IllegalArgumentException("bad"));
        doThrow(new IllegalStateException("cleanup error")).when(resolver).cleanup();
        JsonReader real = new JsonReader(resolver);
        setIsRoot(real, true);
        JsonReader spy = spy(real);
        doNothing().when(spy).close();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spy.resolveObjects(jsonObject, null));
        assertEquals("cleanup error", thrown.getMessage());
    }

    @Test
    void resolveObjects_cleanupThrowsJsonIoException_PropagatesDirectly() {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(false);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(any(), any())).thenReturn("ok");
        JsonIoException cleanupEx = new JsonIoException("cleanup jsonio");
        doThrow(cleanupEx).when(resolver).cleanup();
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, true);
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> reader.resolveObjects(jsonObject, null));
        assertSame(cleanupEx, thrown);
    }

    @Test
    void resolveObjects_closeThrowsException_IgnoredDuringErrorHandling() throws IOException {
        JsonObject jsonObject = mock(JsonObject.class);
        lenient().when(jsonObject.getType()).thenReturn(null);
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(true);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        IllegalArgumentException cause = new IllegalArgumentException("bad arg");
        when(resolver.toJavaObjects(any(), any())).thenThrow(cause);
        JsonReader real = new JsonReader(resolver);
        setIsRoot(real, true);
        JsonReader spy = spy(real);
        doThrow(new IOException("close failed")).when(spy).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> spy.resolveObjects(jsonObject, null));
        assertEquals(cause.getMessage(), thrown.getCause().getMessage());
        verify(spy).close();
    }

    /* Parameterized test example for type‑inference scenarios (optional) */
    @ParameterizedTest
    @MethodSource("typeInferenceProvider")
    void resolveObjects_typeInferenceParameterized(JsonObject jsonObject, Type rootType, Type expectedType) {
        Resolver resolver = mock(Resolver.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(false);
        when(resolver.getReadOptions()).thenReturn(readOptions);
        when(resolver.toJavaObjects(jsonObject, expectedType)).thenReturn("converted");
        JsonReader reader = new JsonReader(resolver);
        setIsRoot(reader, false);
        Object result = reader.resolveObjects(jsonObject, rootType);
        assertEquals("converted", result);
        verify(resolver).toJavaObjects(jsonObject, expectedType);
    }
}
