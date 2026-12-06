package com.cedarsoftware.io;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.lang.reflect.Field;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import java.util.stream.Stream;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
@ExtendWith(MockitoExtension.class)
class JsonWriter_writeObject_Test {

    /**
     * Stream that receives the JSON output produced by the writer under test.
     */
    private ByteArrayOutputStream baos;

    /**
     * The writer that is exercised in each test.
     */
    private JsonWriter writer;

    /**
     * Mocked {@link WriteOptions} used for the tests that need custom behaviour.
     */
    @Mock
    private WriteOptions mockOptions;

    /**
     * Normalise JSON strings for comparison – removes trailing spaces and uses LF line‑breaks.
     */
    private static String normalise(String s) {
        return s.replace("\r\n", "\n").trim();
    }

    /**
     * Data for the “never‑show‑type” group.
     */
    private static Stream<Arguments> neverShowTypeCases() {
        SimplePojo pojo = new SimplePojo("abc");
        String expected = "{\n  \"value\":\"abc\"\n}";
        return Stream.of(Arguments.of(pojo, true, false, expected));
    }

    /**
     * Data for the “show type when allowed” group.
     */
    private static Stream<Arguments> showTypeAllowedCases() {
        SimplePojo pojo = new SimplePojo("abc");
        String expected = "{\n  \"$type\":\"SimplePojo\",\n  \"value\":\"abc\"\n}";
        return Stream.of(Arguments.of(pojo, true, false, expected));
    }

    /**
     * Data for the “referenced object without type” group.
     */
    private static Stream<Arguments> referencedWithoutTypeCases() {
        SimplePojo pojo = new SimplePojo("abc");
        String expected = "{\n  \"$id\":\"1\",\n  \"value\":\"abc\"\n}";
        return Stream.of(Arguments.of(pojo, false, false, expected));
    }

    /**
     * Data for the “referenced object with type” group.
     */
    private static Stream<Arguments> referencedWithTypeCases() {
        SimplePojo pojo = new SimplePojo("abc");
        String expected = "{\n  \"$id\":\"1\",\n  \"$type\":\"SimplePojo\",\n  \"value\":\"abc\"\n}";
        return Stream.of(Arguments.of(pojo, true, false, expected));
    }

    /**
     * Data for the “body‑only output, no type, not referenced” group.
     */
    private static Stream<Arguments> bodyOnlyFreshCases() {
        SimplePojo pojo = new SimplePojo("abc");
        String expected = "\"value\":\"abc\"";
        return Stream.of(Arguments.of(pojo, false, true, expected));
    }

    /**
     * Data for the “body‑only output for a previously referenced object” group.
     */
    private static Stream<Arguments> bodyOnlyReferencedCases() {
        SimplePojo pojo = new SimplePojo("abc");
        String expected = "\"value\":\"abc\"";
        return Stream.of(Arguments.of(pojo, false, true, expected));
    }

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            writer.close();
        }
        baos.close();
    }

    /**
     * Simple POJO with a single field named {@code value}.
     */
    static class SimplePojo {
        public String value;

        // No‑arg constructor required by several tests
        SimplePojo() {
            this.value = null;
        }

        SimplePojo(String value) {
            this.value = value;
        }
    }

    /**
     * Empty POJO – no fields at all.
     */
    static class EmptyPojo {
        // deliberately empty
    }

    @Test
    void writeObject_includesTypeWhenShowTypeIsTrue() throws IOException {
        writer = new JsonWriter(baos, null);
        SimplePojo pojo = new SimplePojo();
        writer.writeObject(pojo, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        Assertions.assertTrue(json.startsWith("{"));
        Assertions.assertTrue(json.endsWith("}"));
        Assertions.assertTrue(json.contains(pojo.getClass().getName()),
                "JSON should contain the fully‑qualified class name when showType is true");
    }

//     @Test
//     void writeObject_respectsNeverShowingTypeOption() throws IOException {
//         // Mock that returns true for never‑show‑type but delegates other calls to the real implementation.
//         WriteOptions options = Mockito.mock(WriteOptions.class, Mockito.CALLS_REAL_METHODS);
//         when(options.isNeverShowingType()).thenReturn(true);
//         when(options.getAccessorsForClass(any())).thenReturn(Collections.emptyList());
//         writer = new JsonWriter(baos, options);
//         SimplePojo pojo = new SimplePojo("bob");
//         writer.writeObject(pojo, true, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         Assertions.assertTrue(json.startsWith("{"));
//         Assertions.assertTrue(json.endsWith("}"));
//         Assertions.assertFalse(json.contains(pojo.getClass().getName()),
//                 "JSON must NOT contain the class name when WriteOptions.isNeverShowingType() is true");
//     }

    @Test
    void writeObject_bodyOnlyOmitsBracesAndType() throws IOException {
        writer = new JsonWriter(baos, null);
        SimplePojo pojo = new SimplePojo();
        writer.writeObject(pojo, true, true);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        Assertions.assertFalse(json.startsWith("{"));
        Assertions.assertFalse(json.endsWith("}"));
        Assertions.assertTrue(json.contains("\"value\""));
        Assertions.assertFalse(json.contains(pojo.getClass().getName()));
    }

    @Test
    void writeObject_writesReferenceIdWhenObjectAlreadySeen() throws IOException {
        writer = new JsonWriter(baos, null);
        SimplePojo pojo = new SimplePojo();
        writer.writeObject(pojo, false, false);
        writer.flush();
        baos.reset();
        writer.writeObject(pojo, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        Assertions.assertTrue(json.contains("$id") || json.contains("$ref"),
                "When an object is written a second time the JSON must contain a reference identifier");
    }

//     @ParameterizedTest(name = "Never‑show‑type true → no $type, no $id")
//     @MethodSource("neverShowTypeCases")
//     void neverShowType_ignoresShowTypeFlag(SimplePojo pojo, boolean showType, boolean bodyOnly, String expected) throws IOException {
//         WriteOptions options = Mockito.mock(WriteOptions.class, Mockito.CALLS_REAL_METHODS);
//         when(options.isNeverShowingType()).thenReturn(true);
//         writer = new JsonWriter(baos, options);
//         writer.writeObject(pojo, showType, bodyOnly);
//         writer.flush();
//         String actual = normalise(baos.toString(StandardCharsets.UTF_8.name()));
//         Assertions.assertEquals(normalise(expected), actual);
//     }

    @ParameterizedTest(name = "Show type allowed → $type emitted")
    @MethodSource("showTypeAllowedCases")
    void showTypeAllowed_emitsTypeField(SimplePojo pojo, boolean showType, boolean bodyOnly, String expected) throws IOException {
        writer = new JsonWriter(baos, null);
        writer.writeObject(pojo, showType, bodyOnly);
        writer.flush();
        String actual = normalise(baos.toString(StandardCharsets.UTF_8.name()));
        Assertions.assertEquals(normalise(expected), actual);
    }

    @ParameterizedTest(name = "Referenced object without type → $id only")
    @MethodSource("referencedWithoutTypeCases")
    void referencedObject_withoutType_writesIdOnly(SimplePojo pojo, boolean showType, boolean bodyOnly, String expected) throws IOException {
        writer = new JsonWriter(baos, null);
        writer.writeObject(pojo, false, false);
        writer.flush();
        baos.reset();
        writer.writeObject(pojo, showType, bodyOnly);
        writer.flush();
        String actual = normalise(baos.toString(StandardCharsets.UTF_8.name()));
        Assertions.assertEquals(normalise(expected), actual);
    }

    @ParameterizedTest(name = "Referenced object with type → $id and $type")
    @MethodSource("referencedWithTypeCases")
    void referencedObject_withType_writesIdAndType(SimplePojo pojo, boolean showType, boolean bodyOnly, String expected) throws IOException {
        writer = new JsonWriter(baos, null);
        writer.writeObject(pojo, false, false);
        writer.flush();
        baos.reset();
        writer.writeObject(pojo, showType, bodyOnly);
        writer.flush();
        String actual = normalise(baos.toString(StandardCharsets.UTF_8.name()));
        Assertions.assertEquals(normalise(expected), actual);
    }

    @ParameterizedTest(name = "Body‑only fresh object → only fields")
    @MethodSource("bodyOnlyFreshCases")
    void bodyOnlyFreshObject_writesOnlyFields(SimplePojo pojo, boolean showType, boolean bodyOnly, String expected) throws IOException {
        writer = new JsonWriter(baos, null);
        writer.writeObject(pojo, showType, bodyOnly);
        writer.flush();
        String actual = normalise(baos.toString(StandardCharsets.UTF_8.name()));
        Assertions.assertEquals(normalise(expected), actual);
    }

    @ParameterizedTest(name = "Body‑only on previously referenced object → only fields")
    @MethodSource("bodyOnlyReferencedCases")
    void bodyOnlyOnReferencedObject_writesOnlyFields(SimplePojo pojo, boolean showType, boolean bodyOnly, String expected) throws IOException {
        writer = new JsonWriter(baos, null);
        writer.writeObject(pojo, false, false);
        writer.flush();
        baos.reset();
        writer.writeObject(pojo, showType, bodyOnly);
        writer.flush();
        String actual = normalise(baos.toString(StandardCharsets.UTF_8.name()));
        Assertions.assertEquals(normalise(expected), actual);
    }

    @Test
    void writeObject_nullObject_throwsNullPointerException() {
        writer = new JsonWriter(baos, null);
        Assertions.assertThrows(NullPointerException.class,
                () -> writer.writeObject(null, true, false));
    }

    @Test
    void writeObject_nullWriteOptions_throwsNullPointerException() {
        writer = new JsonWriter(baos, null);
        try {
            java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("writeOptions");
            f.setAccessible(true);
            f.set(writer, null);
        } catch (Exception e) {
            Assertions.fail("Reflection failed while null‑ing writeOptions", e);
        }
        SimplePojo pojo = new SimplePojo("abc");
        Assertions.assertThrows(NullPointerException.class,
                () -> writer.writeObject(pojo, false, false));
    }

    @Test
    void writeObject_emptyPojo_withShowType() throws IOException {
        writer = new JsonWriter(baos, null);
        EmptyPojo empty = new EmptyPojo();
        writer.writeObject(empty, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        Assertions.assertTrue(json.contains("$type"));
        Assertions.assertTrue(json.contains("EmptyPojo"));
    }

    @Test
    void writeObject_emptyPojo_withoutShowType() throws IOException {
        writer = new JsonWriter(baos, null);
        EmptyPojo empty = new EmptyPojo();
        writer.writeObject(empty, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        String trimmed = json.replaceAll("\\s", "");
        Assertions.assertEquals("{}", trimmed,
                "Empty POJO with no type should produce an empty JSON object");
    }
}