package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;
import java.util.stream.IntStream;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getWriteOptions_Test {

    private OutputStream outputStream;

    private JsonWriter writer;

    /**
     * Simple POJO used for serialization in identityAfterOperations test.
     */
    static class SimplePojo {

        public int id = 42;

        public String name = "test";
    }

    /**
     * Subclass of WriteOptions that adds a marker field.
     * WriteOptions is an interface, so we implement it and provide the required
     * methods.  This class also stores the short‑meta‑key and pretty‑print flags
     * so that the tests can manipulate them.
     */
//     static class MyWriteOptions implements WriteOptions {

        // marker field – not used by JsonWriter but proves subclass identity
        private final String marker = "myWriteOptions";

        private boolean shortMetaKeys;

        private boolean prettyPrint;

        public String getMarker() {
            return marker;
        }

        /* ------------------- WriteOptions interface implementation ------------------- */
        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

//         @Override
//         public WriteOptions shortMetaKeys(boolean shortMetaKeys) {
//             this.shortMetaKeys = shortMetaKeys;
//             return this;
//         }

        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

//         @Override
//         public WriteOptions prettyPrint(boolean prettyPrint) {
//             this.prettyPrint = prettyPrint;
//             return this;
//         }

        @Override
        public Set<String> getExcludedFields(Class<?> clazz) {
            return null;
        }

        @Override
        public Set<String> getIncludedFields(Class<?> clazz) {
            return null;
        }

        /* ------------------- Convenience methods used by the tests ------------------- */
        /**
         * Convenience method mirroring older API (setShortMetaKeys) used in the test suite.
         * Delegates to {@link #shortMetaKeys(boolean)}.
         */
        public MyWriteOptions setShortMetaKeys(boolean shortMetaKeys) {
            shortMetaKeys(shortMetaKeys);
            return this;
        }

        /**
         * Convenience method mirroring older API (setPrettyPrint) used in the test suite.
         * Delegates to {@link #prettyPrint(boolean)}.
         */
        public MyWriteOptions setPrettyPrint(boolean prettyPrint) {
            prettyPrint(prettyPrint);
            return this;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ByteArrayOutputStream for each test to avoid cross‑test interference.
        outputStream = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the writer if it was created; close is idempotent.
        if (writer != null) {
            writer.close();
        }
        // Close the underlying stream as well.
        if (outputStream != null) {
            outputStream.close();
        }
    }

    /**
     * Verify that a {@code JsonWriter} created with a {@code null} {@code WriteOptions}
     * returns the default {@code WriteOptions} instance.
     */
    @Test
    void getWriteOptions_returnsDefaultWhenNullProvided() {
        // GIVEN: a JsonWriter constructed with a null WriteOptions
        writer = new JsonWriter(outputStream, null);
        // WHEN: the write options are retrieved
        WriteOptions actual = writer.getWriteOptions();
        // THEN: the returned options must be the same as the library default
        WriteOptions expected = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(actual, "WriteOptions should never be null");
        assertSame(expected.getClass(), actual.getClass(), "Returned WriteOptions should be of the same implementation class as the default");
        // The default instance is a new object each call, so we compare behaviour rather than identity.
        // At a minimum, the short‑meta‑key flag must match.
        assertEquals(expected.isShortMetaKeys(), actual.isShortMetaKeys(), "Default short‑meta‑key flag should be preserved");
    }

    /**
     * Verify that a {@code JsonWriter} constructed with a custom {@code WriteOptions}
     * returns that exact instance via {@code getWriteOptions()}.
     */
    @Test
    void getWriteOptions_returnsSuppliedInstance() {
        // GIVEN: a custom WriteOptions instance with a non‑default configuration
        MyWriteOptions custom = new MyWriteOptions().setShortMetaKeys(true).setPrettyPrint(true);
        writer = new JsonWriter(outputStream, custom);
        // WHEN: the write options are retrieved
        WriteOptions actual = writer.getWriteOptions();
        // THEN: the same instance that was supplied should be returned
        assertSame(custom, actual, "JsonWriter should return the exact WriteOptions instance supplied to its constructor");
    }

    /* --------------------------------------------------------------
     *  2. Null field via reflection – simulate a broken construction.
     * -------------------------------------------------------------- */
    @Test
    void getWriteOptions_returnsNullWhenFieldForcedToNull() throws Exception {
        // GIVEN a normally constructed writer
        writer = new JsonWriter(outputStream, new WriteOptionsBuilder().build());
        // Force the private final field 'writeOptions' to null
        Field f = JsonWriter.class.getDeclaredField("writeOptions");
        f.setAccessible(true);
        // Remove final modifier (works on most JVMs for test purposes)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(writer, null);
        // WHEN the getter is invoked
        WriteOptions result = writer.getWriteOptions();
        // THEN it should simply return null (no exception)
        assertNull(result, "When the internal writeOptions field is null, the getter should return null");
    }

    /* --------------------------------------------------------------
     *  3. Identity after write/flush – the getter must stay consistent.
     * -------------------------------------------------------------- */
    @Test
    void getWriteOptions_identityAfterOperations() throws Exception {
        MyWriteOptions opts = new MyWriteOptions().setPrettyPrint(true);
        writer = new JsonWriter(outputStream, opts);
        // Simple POJO to serialize
        SimplePojo pojo = new SimplePojo();
        // Perform some writer operations
        writer.write(pojo);
        writer.flush();
        // The getter must still return the original instance
        assertSame(opts, writer.getWriteOptions(), "WriteOptions instance must remain identical after write() and flush()");
    }

    /* --------------------------------------------------------------
     *  4. Thread‑safety – concurrent calls return the same reference.
     * -------------------------------------------------------------- */
    @Test
    void getWriteOptions_threadSafety_twoThreads() throws Exception {
        WriteOptions opts = new WriteOptionsBuilder().build();
        writer = new JsonWriter(outputStream, opts);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        try {
            Callable<WriteOptions> task = writer::getWriteOptions;
            Future<WriteOptions> f1 = exec.submit(task);
            Future<WriteOptions> f2 = exec.submit(task);
            WriteOptions r1 = f1.get();
            WriteOptions r2 = f2.get();
            assertSame(r1, r2, "Concurrent calls must return the identical WriteOptions instance");
        } finally {
            exec.shutdownNow();
        }
    }

    @Test
    void getWriteOptions_threadSafety_stress() {
        WriteOptions opts = new WriteOptionsBuilder().build();
        writer = new JsonWriter(outputStream, opts);
        // 100 parallel invocations – we only care that no exception is thrown
        IntStream.range(0, 100).parallel().forEach(i -> assertNotNull(writer.getWriteOptions(), "getWriteOptions should never return null during concurrent stress test"));
    }

    /* --------------------------------------------------------------
     *  5. Subclass instance – ensure subclass identity is preserved.
     * -------------------------------------------------------------- */
    @Test
    void getWriteOptions_subclassInstance() {
        MyWriteOptions myOpts = new MyWriteOptions();
        writer = new JsonWriter(outputStream, myOpts);
        WriteOptions retrieved = writer.getWriteOptions();
        assertSame(myOpts, retrieved, "The exact subclass instance must be returned");
        assertTrue(retrieved instanceof MyWriteOptions, "Returned instance should be of type MyWriteOptions");
    }

    /* --------------------------------------------------------------
     *  6. Proxy (mock) instance – the getter must return the proxy object.
     * -------------------------------------------------------------- */
    @Test
    void getWriteOptions_proxyInstance() {
        // Create a Mockito mock (cglib proxy) that behaves like a WriteOptions
        WriteOptions delegate = new WriteOptionsBuilder().build();
        WriteOptions proxy = mock(WriteOptions.class, withSettings().spiedInstance(delegate));
        writer = new JsonWriter(outputStream, proxy);
        WriteOptions result = writer.getWriteOptions();
        // Verify identity
        assertSame(proxy, result, "JsonWriter must return the exact proxy instance supplied");
        // Verify that a method call on the returned proxy works (delegated to real object)
        when(proxy.isShortMetaKeys()).thenReturn(true);
        assertTrue(result.isShortMetaKeys(), "Method call on proxy should reflect mocked behaviour");
    }

    /* --------------------------------------------------------------
     *  7. Updated via reflection – getter reflects the new field value.
     * -------------------------------------------------------------- */
    @Test
    void getWriteOptions_updatedViaReflection() throws Exception {
        MyWriteOptions original = new MyWriteOptions().setPrettyPrint(false);
        writer = new JsonWriter(outputStream, original);
        // New instance to inject
        MyWriteOptions replacement = new MyWriteOptions().setPrettyPrint(true);
        // Replace the private final field using reflection
        Field f = JsonWriter.class.getDeclaredField("writeOptions");
        f.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(writer, replacement);
        // Getter should now return the new object
        WriteOptions after = writer.getWriteOptions();
        assertSame(replacement, after, "After reflective replacement, getWriteOptions must return the newly injected instance");
    }
}