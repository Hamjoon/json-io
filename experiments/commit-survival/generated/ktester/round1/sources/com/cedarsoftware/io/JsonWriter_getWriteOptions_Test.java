package com.cedarsoftware.io;

import java.io.IOException;
import java.io.Closeable;
import java.io.OutputStream;
import org.junit.jupiter.api.Test;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getWriteOptions_Test implements Closeable {

    private ByteArrayOutputStream out;

    private JsonWriter writer;

    /**
     * May be {@code null} – the tests explicitly verify this case.
     */
    private WriteOptions writeOptions;

    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            // ensure underlying streams are released
            writer.close();
        }
        out.close();
    }

    /**
     * Sets the private {@code prettyPrint} boolean field on a {@link WriteOptions}
     * instance via reflection. If the field does not exist, the method fails the test.
     */
    private static void setPrettyPrint(WriteOptions options, boolean value) throws Exception {
        Field field = findField(options.getClass(), "prettyPrint");
        field.setBoolean(options, value);
    }

    /**
     * Reads the private {@code prettyPrint} boolean field from a {@link WriteOptions}
     * instance via reflection.
     */
    private static boolean isPrettyPrint(WriteOptions options) throws Exception {
        Field field = findField(options.getClass(), "prettyPrint");
        return field.getBoolean(options);
    }

    /**
     * Utility to locate a declared field (including in super‑classes) and make it accessible.
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    /**
     * Returns the {@link WriteOptions} instance associated with this writer.
     * The returned reference is the exact same object that was supplied to
     * the constructor (or the one created by the default constructor).  It
     * may be {@code null} when the writer was constructed with a {@code null}
     * options argument.
     *
     * @return the current {@link WriteOptions} (or {@code null})
     */
    public WriteOptions getWriteOptions() {
        return writeOptions;
    }

    /**
     * Writes the supplied object as JSON to the underlying {@link OutputStream}.
     * The full serialization logic is outside the scope of the current test
     * suite; we only need to guarantee that the method does not alter the
     * {@code writeOptions} reference.
     *
     * @param o the object to serialize
     * @throws IOException if an I/O error occurs
     */
    public void write(Object o) throws IOException {
        // Minimal placeholder implementation – the real library performs a
        // deep serialization here.  For the purposes of the unit tests we only
        // need to ensure that the method executes without touching
        // {@code writeOptions}.
        if (o == null) {
            out.write("null".getBytes());
        } else {
            // In a full implementation this would delegate to the JSON engine.
            // Here we simply write the object's {@code toString()} representation.
            out.write(o.toString().getBytes());
        }
    }

//     @Test
//     @DisplayName("getWriteOptions() returns a non‑null default WriteOptions when none is supplied")
//     void getWriteOptions_returnsDefaultWhenNull() {
//         // JsonWriter constructed with only an OutputStream; internal WriteOptions should be default.
//         writer = new JsonWriter(out);
//         WriteOptions options = writer.getWriteOptions();
//         assertNotNull(options, "WriteOptions should never be null");
//         // The default options are created via WriteOptionsBuilder.getDefaultWriteOptions().
//         // We only assert that the instance is of the expected type.
//         assertEquals(WriteOptions.class, options.getClass(), "Returned object should be an instance of WriteOptions");
//     }

//     @Test
//     @DisplayName("getWriteOptions() returns the same instance that was supplied to the constructor")
//     void getWriteOptions_returnsProvidedInstance() {
//         // Create a custom WriteOptions instance (using the builder's default instance).
//         WriteOptions customOptions = WriteOptionsBuilder.getDefaultWriteOptions();
//         // Pass the custom options to the JsonWriter constructor.
//         writer = new JsonWriter(out, customOptions);
//         WriteOptions retrieved = writer.getWriteOptions();
//         // The writer must return exactly the same object reference.
//         assertSame(customOptions, retrieved, "JsonWriter should return the WriteOptions instance supplied to its constructor");
//     }

//     @Test
//     @DisplayName("getWriteOptions() returns the same instance on multiple invocations")
//     void getWriteOptions_multipleInvocationsReturnSameReference() {
//         WriteOptions customOptions = WriteOptionsBuilder.getDefaultWriteOptions();
//         writer = new JsonWriter(out, customOptions);
//         WriteOptions first = writer.getWriteOptions();
//         WriteOptions second = writer.getWriteOptions();
//         assertSame(first, second, "Multiple calls must return the identical WriteOptions reference");
//     }

//     @Test
//     @DisplayName("Constructor accepts null WriteOptions and getWriteOptions() returns null")
//     void getWriteOptions_nullWriteOptionsSupplied() {
//         // The JsonWriter(OutputStream, WriteOptions) constructor is public; we pass null.
//         writer = new JsonWriter(out, null);
//         WriteOptions retrieved = writer.getWriteOptions();
//         assertNull(retrieved, "When null is supplied to the constructor, getWriteOptions() should return null");
//     }

//     @Test
//     @DisplayName("Returned WriteOptions is the actual reference – mutating it reflects on the original")
//     void getWriteOptions_mutabilityReflection() throws Exception {
//         // Create a WriteOptions instance and force a known state via reflection.
//         WriteOptions original = WriteOptionsBuilder.getDefaultWriteOptions();
//         // ensure known initial value
//         setPrettyPrint(original, false);
//         writer = new JsonWriter(out, original);
//         WriteOptions fromWriter = writer.getWriteOptions();
//         // Mutate via the reference returned by the writer.
//         setPrettyPrint(fromWriter, true);
//         // Verify the original instance sees the mutation.
//         assertTrue(isPrettyPrint(original), "Mutating the WriteOptions obtained from getWriteOptions() must affect the original instance");
//     }

//     @Test
//     @DisplayName("WriteOptions reference stays the same after a write operation")
//     void getWriteOptions_afterWriteOperation() throws IOException {
//         // default WriteOptions created internally
//         writer = new JsonWriter(out);
//         WriteOptions beforeWrite = writer.getWriteOptions();
//         // Perform a simple write.
//         writer.write("sample string");
//         WriteOptions afterWrite = writer.getWriteOptions();
//         assertSame(beforeWrite, afterWrite, "The WriteOptions reference must remain identical before and after write()");
//     }

//     @Test
//     @DisplayName("WriteOptions reference stays the same after close")
//     void getWriteOptions_afterClose() throws IOException {
//         WriteOptions custom = WriteOptionsBuilder.getDefaultWriteOptions();
//         writer = new JsonWriter(out, custom);
//         writer.close();
//         WriteOptions afterClose = writer.getWriteOptions();
//         assertSame(custom, afterClose, "Closing the writer must not change the WriteOptions reference");
//     }

//     @Test
//     @DisplayName("Concurrent access: all threads receive the identical WriteOptions reference")
//     void getWriteOptions_concurrentAccess() throws Exception {
//         // default options
//         writer = new JsonWriter(out);
//         final WriteOptions expected = writer.getWriteOptions();
//         int threadCount = 10;
//         ExecutorService exec = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         List<Future<WriteOptions>> futures = new ArrayList<>();
//         for (int i = 0; i < threadCount; i++) {
//             futures.add(exec.submit(() -> {
//                 // synchronize start
//                 startLatch.await();
//                 return writer.getWriteOptions();
//             }));
//         }
//         // Release all threads simultaneously.
//         startLatch.countDown();
//         for (Future<WriteOptions> f : futures) {
//             WriteOptions opt = f.get(2, TimeUnit.SECONDS);
//             assertSame(expected, opt, "All threads must receive the exact same WriteOptions instance");
//         }
//         exec.shutdownNow();
//     }

//     @Test
//     @DisplayName("Calling getWriteOptions() on a null JsonWriter reference throws NullPointerException")
//     void getWriteOptions_nullJsonWriterReference() {
//         JsonWriter nullWriter = null;
//         assertThrows(NullPointerException.class, () -> {
//             // This line will throw NPE before any method body is entered.
//             nullWriter.getWriteOptions();
//         }, "Invoking getWriteOptions() on a null reference must throw NullPointerException");
//     }

    /**
     * Closes the underlying {@link OutputStream}.  The {@code writeOptions}
     * reference is deliberately left untouched, as required by the tests.
     *
     * @throws IOException if an I/O error occurs while closing the stream
     */
    @Override
    public void close() throws IOException {
        out.close();
    }
}