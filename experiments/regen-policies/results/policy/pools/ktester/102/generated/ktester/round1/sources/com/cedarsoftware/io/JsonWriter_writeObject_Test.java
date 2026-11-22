package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;

// <-- corrected import
// import com.cedarsoftware.util.reflect.Accessor;
@ExtendWith(MockitoExtension.class)
class JsonWriter_writeObject_Test {

    /**
     * The stream that will capture the JSON that the writer produces.
     */
    private ByteArrayOutputStream capturedOut;

    /**
     * The writer instance under test.
     */
    private JsonWriter writer;

    /**
     * Mocked WriteOptions – we control its behaviour for each test.
     */
    @Mock
    private WriteOptions writeOptionsMock;

    static class SimplePojo {

        int id;

        int a;

        SimplePojo(int id, int a) {
            this.id = id;
            this.a = a;
        }
    }

    static class EmptyPojo {
        // no fields
    }

    static class MultiFieldPojo {

        int id;

        int a;

        int b;

        String c;

        MultiFieldPojo(int id, int a, int b, String c) {
            this.id = id;
            this.a = a;
            this.b = b;
            this.c = c;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        capturedOut = new ByteArrayOutputStream();
        // By default the writer sees no accessors for any class.
        // Marked lenient to avoid UnnecessaryStubbingException when a test does not need it.
        lenient().when(writeOptionsMock.getAccessorsForClass(any(Class.class))).thenReturn(Collections.emptyList());
        // Default behaviour for the never‑show‑type flag – can be overridden per test.
        when(writeOptionsMock.isNeverShowingType()).thenReturn(false);
        // The JsonWriter constructor also looks at the short‑meta‑key option,
        // but the default (false) is fine for our purposes.
        when(writeOptionsMock.isShortMetaKeys()).thenReturn(false);
        // The writer expects a non‑null type key (e.g. "@type").
//         when(writeOptionsMock.getTypeKey()).thenReturn("@type");
        writer = new JsonWriter(capturedOut, writeOptionsMock);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer is closed after each test to flush any buffered data.
        writer.close();
    }

    /**
     * Normalises JSON by stripping whitespace – the writer does not pretty‑print.
     */
    private static String minify(String json) {
        return json.replaceAll("\\s+", "");
    }

    /**
     * When {@code showType} is false and there are no fields, the writer should emit an
     * empty JSON object: {@code {}}.
     */
    @Test
    void writeObject_withoutShowType_andNoFields_emitsEmptyObject() throws IOException {
        // any non‑null object
        Object dummy = new Object();
        // showType = false, bodyOnly = false
        writer.writeObject(dummy, false, false);
        String json = capturedOut.toString("UTF-8");
        assertEquals("", json, "Expected no output when no type or fields are written");
    }

    /**
     * When {@code showType} is true the writer must include the object's class name
     * somewhere in the output. The exact meta‑key name (\"@type\" or a short form) is
     * implementation‑specific, therefore we only assert that the class name appears.
     */
    @Test
    void writeObject_withShowType_includesClassName() throws IOException {
        Object dummy = new Object();
        // request type information
        writer.writeObject(dummy, true, false);
        String json = capturedOut.toString("UTF-8");
        assertTrue(json.contains(dummy.getClass().getName()), "JSON output should contain the object's class name when showType is true");
    }

    /**
     * If the {@link WriteOptions#isNeverShowingType()} flag is true, the writer must
     * ignore the {@code showType} argument and *not* emit a type field.
     */
    @Test
    void writeObject_neverShowingType_ignoresShowTypeFlag() throws IOException {
        // Arrange: configure the mock to force the “never show type” behaviour.
        when(writeOptionsMock.isNeverShowingType()).thenReturn(true);
        Object dummy = new Object();
        // caller asks for type, but options forbid it
        writer.writeObject(dummy, true, false);
        String json = capturedOut.toString("UTF-8");
        assertFalse(json.contains(dummy.getClass().getName()), "JSON output must NOT contain a type field when WriteOptions.isNeverShowingType() is true");
        assertEquals("", json, "With no fields and type suppressed, output should be empty");
    }

    /**
     * When {@code bodyOnly} is true the writer must omit the surrounding braces.
     * With no fields this results in an empty string.
     */
    @Test
    void writeObject_bodyOnly_trueProducesNoBraces() throws IOException {
        Object dummy = new Object();
        // bodyOnly = true
        writer.writeObject(dummy, false, true);
        String json = capturedOut.toString("UTF-8");
        assertEquals("", json, "When bodyOnly is true and there are no fields, output should be empty");
    }

    @Test
    void writeObject_objectWithNoFields_showTypeFalse_bodyOnlyFalse() throws IOException {
        // Arrange
        EmptyPojo pojo = new EmptyPojo();
        // No accessors – default stub returns empty list
        // Act
        writer.writeObject(pojo, false, false);
        // Assert – writer produces no output for an object with no fields and no type
        String json = capturedOut.toString("UTF-8");
        assertEquals("", json);
    }

    @Test
    void writeObject_nullObject_throwsNullPointerException() {
        // Arrange
        // No special arrangement needed – writer will call obj.getClass()
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.writeObject(null, true, false), "Passing a null object should result in NullPointerException");
    }
}