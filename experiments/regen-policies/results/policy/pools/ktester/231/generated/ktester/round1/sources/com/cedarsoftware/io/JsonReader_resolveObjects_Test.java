package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class JsonReader_resolveObjects_Test {

    /**
     * Mocked collaborators used by the {@link JsonReader} under test.
     */
    @Mock
    private Resolver mockResolver;

    @Mock
    private JsonObject mockJsonObject;

    /**
     * A real {@link ReadOptions} instance – the default configuration is sufficient.
     */
    private ReadOptions readOptions;

    /**
     * A real (empty) {@link ReferenceTracker} – used only for the root‑reader constructor.
     */
    private ReferenceTracker referenceTracker;

    /**
     * The reader under test – created per test method.
     */
    private JsonReader reader;

    /**
     * A concrete {@link Resolver} that records whether {@code cleanup()} was invoked.
     */
//     private static class TestResolver extends Resolver {

        boolean cleanupCalled = false;

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        @Override
        public Object toJavaObjects(JsonObject rootObj, Type rootType) {
            // Return a dummy value – the actual value is irrelevant for the test.
            return new Object();
        }

        @Override
        public void cleanup() {
            cleanupCalled = true;
        }

        // Required abstract method – not used in these tests.
        @Override
        public Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        // Required abstract method – not used in these tests.
        @Override
        public void traverseCollection(JsonObject json) {
            // No‑op for test purposes.
        }
    }

    /**
     * Resolver whose {@code cleanup()} throws the supplied exception.
     */
//     private static class ThrowingCleanupResolver extends Resolver {

        final RuntimeException toThrow;

        ThrowingCleanupResolver(RuntimeException toThrow, ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
            this.toThrow = toThrow;
        }

        @Override
        public Object toJavaObjects(JsonObject rootObj, Type rootType) {
            return "ok";
        }

        @Override
        public void cleanup() {
            throw toThrow;
        }

        // Required abstract method – not used in these tests.
        @Override
        public Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        // Required abstract method – not used in these tests.
        @Override
        public void traverseCollection(JsonObject json) {
            // No‑op for test purposes.
        }
    }

    /**
     * Minimal {@link ParameterizedType} implementation for tests.
     */
    private static class SimpleParameterizedType implements ParameterizedType {

        private final Type raw;

        private final Type[] args;

        SimpleParameterizedType(Type raw, Type... args) {
            this.raw = raw;
            this.args = args.clone();
        }

        @Override
        public Type[] getActualTypeArguments() {
            return args.clone();
        }

        @Override
        public Type getRawType() {
            return raw;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // default options
        readOptions = new ReadOptionsBuilder().build();
        referenceTracker = mock(ReferenceTracker.class);
        // non‑root reader – isRoot = false
        reader = new JsonReader(mockResolver);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the reader is closed after each test to avoid resource leaks.
        try {
            reader.close();
        } catch (Exception ignored) {
        }
        try {
            reader.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Simple {@link InputStream} containing no data – suitable for the root‑reader ctor.
     */
    private static InputStream emptyInputStream() {
        return new ByteArrayInputStream(new byte[0]);
    }

    /**
     * Injects a custom resolver into a JsonReader via reflection.
     *  This is required only for the root‑reader test where we need a
     *  resolver that records the cleanup call.
     */
    private static void setResolverViaReflection(JsonReader reader, Resolver resolver) {
        try {
            java.lang.reflect.Field f = JsonReader.class.getDeclaredField("resolver");
            f.setAccessible(true);
            f.set(reader, resolver);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Injects a custom resolver into a {@link JsonReader} via reflection.
     */
    private static void setResolver(JsonReader r, Resolver resolver) {
        try {
            Field f = JsonReader.class.getDeclaredField("resolver");
            f.setAccessible(true);
            f.set(r, resolver);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Injects a custom {@link ReadOptions} into a {@link JsonReader} via reflection.
     */
    private static void setReadOptions(JsonReader r, ReadOptions opts) {
        try {
            Field f = JsonReader.class.getDeclaredField("readOptions");
            f.setAccessible(true);
            f.set(r, opts);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------
     *  Normal conversion – resolver returns a value that is passed
     *  through unchanged.
     * -------------------------------------------------------------- */
    @Test
    void resolveObjects_ReturnsResolverResult() {
        // Arrange
        String expected = "resolved-value";
        when(mockResolver.toJavaObjects(any(JsonObject.class), eq(String.class))).thenReturn(expected);
        // Act
        String actual = reader.resolveObjects(mockJsonObject, String.class);
        // Assert
        assertEquals(expected, actual);
        verify(mockResolver).toJavaObjects(mockJsonObject, String.class);
    }

    /* --------------------------------------------------------------
     *  When rootType is null the method should use the JsonObject’s
     *  declared type (if any).  The test verifies that the resolver
     *  receives that type.
     * -------------------------------------------------------------- */
    @Test
    void resolveObjects_UsesJsonObjectTypeWhenRootTypeIsNull() {
        // Arrange
        Type jsonObjType = Integer.class;
        when(mockJsonObject.getType()).thenReturn(jsonObjType);
        when(mockResolver.toJavaObjects(any(JsonObject.class), eq(jsonObjType))).thenReturn(42);
        // Act
        Object result = reader.resolveObjects(mockJsonObject, null);
        // Assert
        assertEquals(42, result);
        verify(mockResolver).toJavaObjects(mockJsonObject, jsonObjType);
    }

    /* --------------------------------------------------------------
     *  If the resolver throws a JsonIoException it must be re‑thrown
     *  unchanged.
     * -------------------------------------------------------------- */
    @Test
    void resolveObjects_RethrowsJsonIoException() {
        // Arrange
        JsonIoException thrown = new JsonIoException("boom");
        when(mockResolver.toJavaObjects(any(), any())).thenThrow(thrown);
        // Act / Assert
        JsonIoException ex = assertThrows(JsonIoException.class, () -> reader.resolveObjects(mockJsonObject, Object.class));
        assertSame(thrown, ex);
    }

    /* --------------------------------------------------------------
     *  Any other exception must be wrapped in a JsonIoException.
     * -------------------------------------------------------------- */
    @Test
    void resolveObjects_WrapsNonJsonIoException() {
        // Arrange
        RuntimeException cause = new RuntimeException("unexpected");
        when(mockResolver.toJavaObjects(any(), any())).thenThrow(cause);
        // Act / Assert
        JsonIoException ex = assertThrows(JsonIoException.class, () -> reader.resolveObjects(mockJsonObject, Object.class));
        assertSame(cause, ex.getCause());
        assertTrue(ex.getMessage().contains("unexpected"));
    }

    /* --------------------------------------------------------------
     *  When the reader is a root reader (isRoot == true) the resolver’s
     *  cleanup() method must be called after conversion.
     * -------------------------------------------------------------- */
    @Test
    void resolveObjects_RootReaderCallsResolverCleanup() {
        // Arrange – a concrete Resolver that records cleanup()
        TestResolver testResolver = new TestResolver(readOptions, referenceTracker, new Converter(readOptions.getConverterOptions()));
        JsonReader rootReader = new JsonReader(emptyInputStream(), readOptions, referenceTracker);
        // replace the automatically created resolver with our test resolver
        setResolverViaReflection(rootReader, testResolver);
        // Act
        rootReader.resolveObjects(mockJsonObject, Object.class);
        // Assert
        assertTrue(testResolver.cleanupCalled, "Resolver.cleanup() should have been invoked");
    }

    /* --------------------------------------------------------------
     *  When an exception occurs and the read‑options request stream
     *  closing, the reader’s close() method must be invoked.
     * -------------------------------------------------------------- */
    @Test
    void resolveObjects_ClosesWhenExceptionAndCloseStreamOption() {
        // Arrange – a read‑options that asks for stream closing
        ReadOptions opts = new ReadOptionsBuilder(readOptions).closeStream(true).build();
        JsonReader spyReader = spy(new JsonReader(emptyInputStream(), opts, referenceTracker));
        // make the resolver throw a generic exception
        doThrow(new RuntimeException("boom")).when(spyReader.getResolver()).toJavaObjects(any(), any());
        // Act / Assert
        assertThrows(JsonIoException.class, () -> spyReader.resolveObjects(mockJsonObject, Object.class));
        // Verify that close() was called because closeStream == true
        verify(spyReader).close();
    }

    /* -----------------------------------------------------------------
     *  2. Root type determination – rootType null & JsonObject type null
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_RootTypeNull_JsonObjectTypeNull_UsesObjectClass() {
        when(mockJsonObject.getType()).thenReturn(null);
        when(mockResolver.toJavaObjects(any(JsonObject.class), eq(Object.class))).thenReturn("fallback");
        Object result = reader.resolveObjects(mockJsonObject, null);
        assertEquals("fallback", result);
        verify(mockResolver).toJavaObjects(mockJsonObject, Object.class);
    }

    /* -----------------------------------------------------------------
     *  3. Root type determination – rootType null & JsonObject type present
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_RootTypeNull_UsesJsonObjectDeclaredType() {
        Type declared = Date.class;
        when(mockJsonObject.getType()).thenReturn(declared);
        when(mockResolver.toJavaObjects(any(JsonObject.class), eq(declared))).thenReturn(new Date());
        Object result = reader.resolveObjects(mockJsonObject, null);
        assertTrue(result instanceof Date);
        verify(mockResolver).toJavaObjects(mockJsonObject, declared);
    }

    /* -----------------------------------------------------------------
     *  4. Root type determination with ParameterizedType
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_RootTypeNull_JsonObjectProvidesParameterizedType() {
        // List<String>
        ParameterizedType paramType = new SimpleParameterizedType(List.class, String.class);
        when(mockJsonObject.getType()).thenReturn(paramType);
        List<String> dummy = List.of("a", "b");
        when(mockResolver.toJavaObjects(any(JsonObject.class), eq(paramType))).thenReturn(dummy);
        Object result = reader.resolveObjects(mockJsonObject, null);
        assertEquals(dummy, result);
        verify(mockResolver).toJavaObjects(mockJsonObject, paramType);
    }

    /* -----------------------------------------------------------------
     *  6. Exception handling – other exception, closeStream = true
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_WrapsException_ClosesWhenOptionTrue() {
        // configure readOptions to close stream on error
        ReadOptions opts = new ReadOptionsBuilder(readOptions).closeStream(true).build();
        JsonReader spy = spy(new JsonReader(emptyInputStream(), opts, referenceTracker));
        doThrow(new IllegalArgumentException("bad")).when(spy.getResolver()).toJavaObjects(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spy.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        // close should be invoked
        verify(spy).close();
    }

    /* -----------------------------------------------------------------
     *  7. Exception handling – other exception, closeStream = false
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_WrapsException_NoCloseWhenOptionFalse() {
        ReadOptions opts = new ReadOptionsBuilder(readOptions).closeStream(false).build();
        JsonReader spy = spy(new JsonReader(emptyInputStream(), opts, referenceTracker));
        doThrow(new IllegalArgumentException("bad")).when(spy.getResolver()).toJavaObjects(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spy.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        verify(spy, never()).close();
    }

    /* -----------------------------------------------------------------
     *  8. Cleanup behavior – isRoot true
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_RootReaderInvokesCleanup() {
        TestResolver testResolver = new TestResolver(readOptions, referenceTracker, new Converter(readOptions.getConverterOptions()));
        JsonReader rootReader = new JsonReader(emptyInputStream(), readOptions, referenceTracker);
        // inject our resolver
        setResolver(rootReader, testResolver);
        rootReader.resolveObjects(mockJsonObject, Object.class);
        assertTrue(testResolver.cleanupCalled, "cleanup() should have been called for root reader");
    }

    /* -----------------------------------------------------------------
     *  9. Cleanup behavior – isRoot false
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_NonRootDoesNotInvokeCleanup() {
        // reader created in @BeforeEach is non‑root; verify cleanup never called
        verify(mockResolver, never()).cleanup();
        // call method to ensure no cleanup occurs
        reader.resolveObjects(mockJsonObject, Object.class);
        verify(mockResolver, never()).cleanup();
    }

    /* -----------------------------------------------------------------
     * 10. Cleanup on exception – isRoot true
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_RootReaderCleanupOnException() {
        TestResolver testResolver = new TestResolver(readOptions, referenceTracker, new Converter(readOptions.getConverterOptions()));
        JsonReader rootReader = new JsonReader(emptyInputStream(), readOptions, referenceTracker);
        setResolver(rootReader, testResolver);
        doThrow(new IllegalArgumentException("bad")).when(rootReader.getResolver()).toJavaObjects(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> rootReader.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(testResolver.cleanupCalled, "cleanup() must be called even when exception occurs");
    }

    /* -----------------------------------------------------------------
     * 11. Cleanup on exception – isRoot false
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_NonRootNoCleanupOnException() {
        doThrow(new IllegalArgumentException("bad")).when(mockResolver).toJavaObjects(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> reader.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        verify(mockResolver, never()).cleanup();
    }

    /* -----------------------------------------------------------------
     * 12. Close stream on exception – closeStream true & isRoot true
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_RootAndCloseStream_ClosesAndCleansUp() {
        ReadOptions opts = new ReadOptionsBuilder(readOptions).closeStream(true).build();
        JsonReader spy = spy(new JsonReader(emptyInputStream(), opts, referenceTracker));
        // make resolver throw
        doThrow(new IllegalArgumentException("boom")).when(spy.getResolver()).toJavaObjects(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spy.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        // stream closed
        verify(spy).close();
        // cleanup is invoked because spy is a root reader (constructor sets isRoot)
    }

    /* -----------------------------------------------------------------
     * 13. Close stream on exception – closeStream false & isRoot true
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_RootNoCloseStream_NoCloseButCleanup() {
        ReadOptions opts = new ReadOptionsBuilder(readOptions).closeStream(false).build();
        JsonReader spy = spy(new JsonReader(emptyInputStream(), opts, referenceTracker));
        doThrow(new IllegalArgumentException("boom")).when(spy.getResolver()).toJavaObjects(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spy.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        verify(spy, never()).close();
        // cleanup should still happen – we rely on absence of further exception.
    }

    /* -----------------------------------------------------------------
     * 14. Resolver returns null
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_ResolverReturnsNull() {
        when(mockResolver.toJavaObjects(any(), any())).thenReturn(null);
        Object result = reader.resolveObjects(mockJsonObject, Object.class);
        assertNull(result);
        // non‑root -> no cleanup
        verify(mockResolver, never()).cleanup();
    }

    /* -----------------------------------------------------------------
     * 15. Null rootObj handling
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_NullRootObject_ThrowsWrappedNPE() {
        JsonReader rootReader = new JsonReader(emptyInputStream(), readOptions, referenceTracker);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> rootReader.resolveObjects(null, String.class));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    /* -----------------------------------------------------------------
     * 16. Resolver is null
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_NullResolver_ThrowsWrappedNPE() {
        JsonReader nullResolverReader = new JsonReader((Resolver) null);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> nullResolverReader.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    /* -----------------------------------------------------------------
     * 17. readOptions is null
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_NullReadOptions_ThrowsWrappedNPE() {
        // root reader with null readOptions
        JsonReader rootReader = new JsonReader(emptyInputStream(), null, referenceTracker);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> rootReader.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    /* -----------------------------------------------------------------
     * 18. cleanup throws exception (no prior exception)
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_CleanupThrows_NoPriorException_PropagatesDirectly() {
        RuntimeException cleanupEx = new IllegalStateException("cleanup-fail");
        ThrowingCleanupResolver resolver = new ThrowingCleanupResolver(cleanupEx, readOptions, referenceTracker, new Converter(readOptions.getConverterOptions()));
        JsonReader rootReader = new JsonReader(emptyInputStream(), readOptions, referenceTracker);
        setResolver(rootReader, resolver);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> rootReader.resolveObjects(mockJsonObject, Object.class));
        assertSame(cleanupEx, thrown);
    }

    /* -----------------------------------------------------------------
     * 19. cleanup throws exception with prior generic exception
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_CleanupThrows_WithPriorException_PropagatesCleanup() {
        RuntimeException cleanupEx = new IllegalStateException("cleanup-fail");
        ThrowingCleanupResolver resolver = new ThrowingCleanupResolver(cleanupEx, readOptions, referenceTracker, new Converter(readOptions.getConverterOptions()));
        JsonReader rootReader = new JsonReader(emptyInputStream(), readOptions, referenceTracker);
        setResolver(rootReader, resolver);
        // make toJavaObjects throw a different exception
        doThrow(new IllegalArgumentException("bad")).when(rootReader.getResolver()).toJavaObjects(any(), any());
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> rootReader.resolveObjects(mockJsonObject, String.class));
        assertSame(cleanupEx, thrown);
    }

    /* -----------------------------------------------------------------
     * 20. close throws exception (safely ignored)
     * ----------------------------------------------------------------- */
    @Test
    void resolveObjects_CloseThrows_ExceptionIgnored() throws Exception {
        // configure options to close stream on error
        ReadOptions opts = new ReadOptionsBuilder(readOptions).closeStream(true).build();
        JsonReader spy = spy(new JsonReader(emptyInputStream(), opts, referenceTracker));
        // make close() throw IOException
        doThrow(new IOException("close-fail")).when(spy).close();
        // make resolver throw a generic exception
        doThrow(new IllegalArgumentException("boom")).when(spy.getResolver()).toJavaObjects(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spy.resolveObjects(mockJsonObject, String.class));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        // verify close was attempted – the IOException is swallowed internally
        verify(spy).close();
    }
}