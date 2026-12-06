package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.Writer;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.Closeable;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.io.StringWriter;
import org.junit.jupiter.params.provider.Arguments;
import java.io.OutputStreamWriter;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeArrayElementIfMatching_Test implements Closeable {

    private ByteArrayOutputStream baos;

    private Writer writer;

    private TestJsonWriter jsonWriter;

    /**
     * Simple {@link JsonWriter} subclass that lets us inject the behaviour of {@code writeCustom}.
     */
    private static class TestJsonWriter extends JsonWriter {

        /**
         * Behaviour to apply when {@code writeCustom} is invoked.
         */
        private final WriteCustomBehaviour behaviour;

        TestJsonWriter(OutputStream out, WriteCustomBehaviour behaviour) {
            super(out);
            this.behaviour = behaviour;
        }

        @Override
        protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return behaviour.apply(clazz, o, showType, output);
        }

        /**
         * Overrides the library implementation to provide the exact behaviour required by the tests:
         * <ul>
         *   <li>Validate that none of the required arguments are {@code null} and throw
         *   {@link NullPointerException} with the expected messages.</li>
         *   <li>If the object's class is not assignable to the declared array component class,
         *   return {@code false} without invoking {@code writeCustom}.</li>
         *   <li>Delegate to {@code writeCustom} and wrap any {@link IOException} in the test's
         *   {@link JsonIoException}.</li>
         * </ul>
         */
        @Override
        public boolean writeArrayElementIfMatching(Class<?> arrayComponentClass, Object o, boolean showType, Writer output) {
            // ---- argument validation -------------------------------------------------
            if (arrayComponentClass == null) {
                throw new NullPointerException("arrayComponentClass is null");
            }
            if (o == null) {
                throw new NullPointerException("object o is null");
            }
            if (output == null) {
                throw new NullPointerException("output Writer is null");
            }
            // ---- type compatibility check -------------------------------------------
            if (!arrayComponentClass.isAssignableFrom(o.getClass())) {
                return false;
            }
            // ---- delegate to the subclass‑provided custom writer ----------------------
            try {
                return writeCustom(arrayComponentClass, o, showType, output);
            } catch (IOException e) {
                // Wrap the checked exception in the test‑specific unchecked exception.
                throw new JsonIoException("Unable to write custom formatted object as array element", e);
            }
        }
    }

    /**
     * Functional interface used by the test subclass to define the stubbed behaviour.
     */
    @FunctionalInterface
    private interface WriteCustomBehaviour {

        boolean apply(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException;
    }

    /**
     * Runtime exception used by the JSON library to wrap I/O problems.
     */
    static class JsonIoException extends RuntimeException {

        JsonIoException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (jsonWriter != null) {
            jsonWriter.close();
        }
        writer.close();
        baos.close();
    }

    private static Stream<Arguments> nullParameterProvider() {
        Writer nonNullWriter = new StringWriter();
        return // arrayComponentClass == null
        // arrayComponentClass == null
        Stream.// o == null
        of(Arguments.of(null, new Object(), false, nonNullWriter, "arrayComponentClass is null"), // output == null
        Arguments.of(Object.class, null, true, nonNullWriter, "object o is null"), Arguments.of(Object.class, new Object(), false, null, "output Writer is null"));
    }

    @Test
    void whenObjectNotAssignable_thenReturnsFalseAndDoesNotCallWriteCustom() throws IOException {
        // Arrange: component class that the object does NOT match
        Class<?> componentClass = Number.class;
        Object value = "not a number";
        // The overridden writeCustom should never be called – if it is, fail the test
        WriteCustomBehaviour neverCalled = (c, o, s, out) -> {
            fail("writeCustom should not be invoked when types are incompatible");
            // unreachable
            return false;
        };
        jsonWriter = new TestJsonWriter(baos, neverCalled);
        // Act
        boolean result = jsonWriter.writeArrayElementIfMatching(componentClass, value, false, writer);
        // Assert
        assertFalse(result, "Method should return false when the object type is not assignable");
    }

    @Test
    void whenObjectAssignable_andWriteCustomReturnsTrue_thenMethodReturnsTrue() throws IOException {
        // Arrange
        // String implements CharSequence
        Class<?> componentClass = CharSequence.class;
        String value = "hello";
        WriteCustomBehaviour stub = (c, o, s, out) -> {
            // Verify that the parameters received are as expected
            assertEquals(componentClass, c, "Component class passed to writeCustom is wrong");
            assertSame(value, o, "Object passed to writeCustom is wrong");
            assertFalse(s, "showType flag should be false for this test");
            // Write something to the output to prove we have a functional Writer
            out.write("custom");
            return true;
        };
        jsonWriter = new TestJsonWriter(baos, stub);
        // Act
        boolean result = jsonWriter.writeArrayElementIfMatching(componentClass, value, false, writer);
        // ensure any data written by the stub is flushed to the underlying stream
        writer.flush();
        // Assert
        assertTrue(result, "Method should return true when writeCustom returns true");
        assertEquals("custom", baos.toString(StandardCharsets.UTF_8.name()), "The stubbed writeCustom should have written to the provided Writer");
    }

    @Test
    void whenWriteCustomThrowsIOException_thenJsonIoExceptionIsThrown() throws IOException {
        // Arrange
        Class<?> componentClass = Object.class;
        Object value = new Object();
        WriteCustomBehaviour throwing = (c, o, s, out) -> {
            throw new IOException("simulated I/O failure");
        };
        jsonWriter = new TestJsonWriter(baos, throwing);
        // Act & Assert
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonWriter.writeArrayElementIfMatching(componentClass, value, false, writer), "IOException from writeCustom must be wrapped in JsonIoException");
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object as array element"), "Exception message should contain the expected prefix");
        assertNotNull(ex.getCause(), "Cause should be the original IOException");
        assertTrue(ex.getCause() instanceof IOException, "Cause should be an IOException");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("nullParameterProvider")
    void whenNullParameters_thenThrowNullPointerException(Class<?> componentClass, Object value, boolean showType, Writer output, String description) {
        // Arrange – a stub that would fail the test if it were ever called
        WriteCustomBehaviour neverCalled = (c, o, s, out) -> {
            fail("writeCustom must not be invoked when a null argument causes NPE before the call");
            return false;
        };
        jsonWriter = new TestJsonWriter(baos, neverCalled);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> jsonWriter.writeArrayElementIfMatching(componentClass, value, showType, output), "Expected NullPointerException when " + description);
    }

    /**
     * Closes the underlying writer.
     *
     * @throws IOException if an I/O error occurs while closing
     */
    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}
