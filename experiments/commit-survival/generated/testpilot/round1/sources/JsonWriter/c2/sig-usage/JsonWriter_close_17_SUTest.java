package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@link JsonWriter#close()} method.
 *
 * The test creates a {@link JsonWriter} instance, injects a mocked {@link Writer}
 * into its private {@code writer} field, invokes {@code close()}, and verifies that
 * the underlying writer is closed exactly once.
 */
public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange – create a mock Writer
        Writer mockWriter = Mockito.mock(Writer.class);

        // JsonWriter does not have a public no‑arg constructor, so we obtain a
        // (possibly) package‑private constructor via reflection.
        Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonWriter jsonWriter = ctor.newInstance();

        // Inject the mock writer into the private field named "writer"
        Field writerField = JsonWriter.class.getDeclaredField("writer");
        writerField.setAccessible(true);
        writerField.set(jsonWriter, mockWriter);

        // Act – close the JsonWriter
        jsonWriter.close();

        // Assert – the underlying writer should have been closed exactly once
        verify(mockWriter, times(1)).close();
    }
}
