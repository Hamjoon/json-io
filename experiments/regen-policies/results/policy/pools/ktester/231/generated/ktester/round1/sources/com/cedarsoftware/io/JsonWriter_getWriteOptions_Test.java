package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonWriter_getWriteOptions_Test {

    private OutputStream out;

    /**
     * Holds the writer created in each test; closed in {@link #teardownAfterEach()}.
     */
    private JsonWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        // Use an in‑memory stream – no external I/O.
        out = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // JsonWriter implements Closeable; close it if it was created.
        if (writer != null) {
            writer.close();
        }
        // Reset fields for safety.
        writer = null;
        out = null;
    }

    @Test
    void getWriteOptions_returnsDefaultWhenConstructorArgumentIsNull() {
        // GIVEN a JsonWriter constructed with only an OutputStream (null WriteOptions)
        writer = new JsonWriter(out);
        // WHEN we retrieve the WriteOptions
        WriteOptions options = writer.getWriteOptions();
        // THEN the options object is not null and is the default instance
        assertNotNull(options, "WriteOptions should never be null");
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        // The default instance may be a new object each call; we compare behaviour rather than identity.
        assertEquals(defaultOptions.isShortMetaKeys(), options.isShortMetaKeys(), "Default short‑meta‑keys flag should match");
        assertEquals(defaultOptions.isPrettyPrint(), options.isPrettyPrint(), "Default pretty‑print flag should match");
    }

    @Test
    void getWriteOptions_returnsProvidedInstance(@Mock WriteOptions customOptions) {
        // GIVEN a JsonWriter constructed with a custom WriteOptions instance
        writer = new JsonWriter(out, customOptions);
        // WHEN we retrieve the WriteOptions
        WriteOptions retrieved = writer.getWriteOptions();
        // THEN the retrieved instance is exactly the one supplied to the constructor
        assertSame(customOptions, retrieved, "JsonWriter should return the same WriteOptions instance that was passed in");
    }

    @Test
    void multipleCallsReturnSameInstance() {
        // GIVEN a JsonWriter created with the default constructor
        writer = new JsonWriter(out);
        WriteOptions first = writer.getWriteOptions();
        // WHEN we call the getter a second time
        WriteOptions second = writer.getWriteOptions();
        // THEN both calls return the exact same object (reference equality)
        assertSame(first, second, "Repeated calls to getWriteOptions() must return the same instance");
    }

    @Test
    void customWriteOptionsProvidedViaReflection(@Mock WriteOptions customOptions) throws Exception {
        // GIVEN a JsonWriter constructed normally
        writer = new JsonWriter(out);
        // AND we inject a custom WriteOptions instance into the private final field via reflection
        Field field = JsonWriter.class.getDeclaredField("writeOptions");
        field.setAccessible(true);
        field.set(writer, customOptions);
        // WHEN we retrieve the WriteOptions
        WriteOptions retrieved = writer.getWriteOptions();
        // THEN the getter returns the exact instance we injected
        assertSame(customOptions, retrieved, "Getter should return the WriteOptions instance that was set via reflection");
    }

    @Test
    void nullWriteOptionsWhenConstructedWithNullViaReflection() throws Exception {
        // GIVEN a JsonWriter constructed normally
        writer = new JsonWriter(out);
        // AND we deliberately set its private final field to null via reflection
        Field field = JsonWriter.class.getDeclaredField("writeOptions");
        field.setAccessible(true);
        field.set(writer, null);
        // WHEN we call the getter
        WriteOptions retrieved = writer.getWriteOptions();
        // THEN the result is null (simulating a constructor that allowed null)
        assertNull(retrieved, "Getter should return null when the underlying field is null");
    }

    @Test
    void nullInstanceThrowsNullPointerException() {
        // GIVEN a null reference
        JsonWriter nullWriter = null;
        // WHEN we invoke getWriteOptions on it, THEN a NullPointerException is thrown
        assertThrows(NullPointerException.class, () -> {
            // The following line will trigger the NPE
            nullWriter.getWriteOptions();
        }, "Calling getWriteOptions() on a null reference should throw NullPointerException");
    }
}
