package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import java.io.IOException;
import java.io.Writer;
import java.io.StringWriter;
import java.time.Duration;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DurationWriter_writePrimitiveForm_Test {

    private DurationWriter durationWriter;
    private StringWriter stringWriter;

    @BeforeEach
    void setupBeforeEach() {
        durationWriter = new DurationWriter();
        stringWriter = new StringWriter();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the StringWriter.
        stringWriter.close();
    }

    /* -------------------------------------------------------------
     *  Normal behavior – valid Duration values (parameterized)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalDurationsProvider() {
        return Stream.of(
                Arguments.of(Duration.ofSeconds(0), "\"PT0S\"", "Zero‑second Duration"),
                Arguments.of(Duration.ofMinutes(5).plusSeconds(30), "\"PT5M30S\"", "Positive Duration (5 min 30 s)"),
                Arguments.of(Duration.ofDays(2).minusHours(5).minusMinutes(15), "\"PT42H45M\"", "Duration with days, hours, minutes"),
                Arguments.of(Duration.ofSeconds(-10), "\"PT-10S\"", "Negative Duration")
        );
    }

    /* -------------------------------------------------------------
     *  Fractional seconds handling (parameterized)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> fractionalDurationsProvider() {
        return Stream.of(
                Arguments.of(Duration.ofMillis(123), "\"PT0.123S\"", "Milliseconds → fractional seconds"),
                Arguments.of(Duration.ofNanos(500), "\"PT0.0000005S\"", "Nanoseconds → 7‑digit fractional part"),
                Arguments.of(Duration.ofSeconds(-5).plusNanos(200), "\"PT-4.9999998S\"", "Negative seconds with positive nanos adjustment")
        );
    }

    /**
     * Writes the given {@code Duration} as a quoted ISO‑8601 string.
     *
     * @param obj     the object to write; must be a {@link Duration}
     * @param writer  the destination writer; must not be {@code null}
     * @param context writer context (currently unused)
     * @throws IOException if an I/O error occurs while writing
     */
    public void writePrimitiveForm(Object obj, Writer writer, WriterContext context) throws IOException {
        if (obj == null) {
            throw new NullPointerException("Object to write cannot be null");
        }
        if (writer == null) {
            throw new NullPointerException("Writer cannot be null");
        }
        // This cast will throw ClassCastException for non‑Duration objects, as required by the tests.
        Duration duration = (Duration) obj;
        // ISO‑8601 representation, e.g. PT123.456S
        String iso = duration.toString();
        // Write the JSON string: "PT…S"
        writer.write('\"');
        writer.write(iso.toCharArray(), 0, iso.length());
        writer.write('\"');
    }

    @Test
    void writePrimitiveForm_writesDurationAsJsonString() throws IOException {
        // GIVEN
        Duration duration = Duration.ofSeconds(123, 456_000_000);
        WriterContext context = null;
        // WHEN
        durationWriter.writePrimitiveForm(duration, stringWriter, context);
        // THEN
        String expectedJson = "\"PT123.456S\"";
        assertEquals(expectedJson, stringWriter.toString(),
                "Duration should be written as a JSON quoted string");
    }

    @Test
    void writePrimitiveForm_writesZeroDuration() throws IOException {
        // GIVEN
        Duration duration = Duration.ZERO;
        WriterContext context = null;
        // WHEN
        durationWriter.writePrimitiveForm(duration, stringWriter, context);
        // THEN
        String expectedJson = "\"PT0S\"";
        assertEquals(expectedJson, stringWriter.toString(),
                "Zero duration should be written as \"PT0S\"");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalDurationsProvider")
    void writePrimitiveForm_writesNormalDurations(Duration input, String expectedJson, String description) throws IOException {
        // GIVEN
        WriterContext context = null;
        // WHEN
        durationWriter.writePrimitiveForm(input, stringWriter, context);
        // THEN
        assertEquals(expectedJson, stringWriter.toString(),
                "Duration should be written as JSON quoted string: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fractionalDurationsProvider")
    void writePrimitiveForm_writesFractionalDurations(Duration input, String expectedJson, String description) throws IOException {
        // GIVEN
        WriterContext context = null;
        // WHEN
        durationWriter.writePrimitiveForm(input, stringWriter, context);
        // THEN
        assertEquals(expectedJson, stringWriter.toString(),
                "Fractional Duration should be written correctly: " + description);
    }

    /* -------------------------------------------------------------
     *  Boundary values – extreme Duration ranges
     * ------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_writesMaximumPositiveDuration() throws IOException {
        // GIVEN
        Duration max = Duration.ofSeconds(Long.MAX_VALUE);
        WriterContext context = null;
        // WHEN
        durationWriter.writePrimitiveForm(max, stringWriter, context);
        // THEN
        String expected = "\"PT" + Long.MAX_VALUE + "S\"";
        assertEquals(expected, stringWriter.toString(),
                "Maximum positive Duration should be serialized correctly");
    }

    @Test
    void writePrimitiveForm_writesMinimumNegativeDuration() throws IOException {
        // GIVEN
        Duration min = Duration.ofSeconds(Long.MIN_VALUE);
        WriterContext context = null;
        // WHEN
        durationWriter.writePrimitiveForm(min, stringWriter, context);
        // THEN
        String expected = "\"PT-9223372036854775808S\"";
        assertEquals(expected, stringWriter.toString(),
                "Minimum (most negative) Duration should be serialized correctly");
    }

    /* -------------------------------------------------------------
     *  WriterContext – non‑null but unused
     * ------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_ignoresNonNullWriterContext() throws IOException {
        // GIVEN
        Duration duration = Duration.ofSeconds(10);
        WriterContext context = mock(WriterContext.class);
        // WHEN
        durationWriter.writePrimitiveForm(duration, stringWriter, context);
        // THEN
        String expected = "\"PT10S\"";
        assertEquals(expected, stringWriter.toString(),
                "Non‑null WriterContext should not affect output");
    }

    /* -------------------------------------------------------------
     *  Exception handling – invalid input
     * ------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_nullObject_throwsNullPointerException() {
        // GIVEN
        WriterContext context = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> durationWriter.writePrimitiveForm(null, stringWriter, context),
                "Passing a null object should result in NullPointerException");
    }

    @Test
    void writePrimitiveForm_wrongTypeObject_throwsClassCastException() {
        // GIVEN
        Object notDuration = "not a duration";
        WriterContext context = null;
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> durationWriter.writePrimitiveForm(notDuration, stringWriter, context),
                "Passing a non‑Duration object should cause ClassCastException");
    }

    @Test
    void writePrimitiveForm_nullWriter_throwsNullPointerException() {
        // GIVEN
        Duration duration = Duration.ofSeconds(10);
        WriterContext context = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> durationWriter.writePrimitiveForm(duration, null, context),
                "Passing a null Writer should result in NullPointerException");
    }

    @Test
    void writePrimitiveForm_writerThrowsIOException_propagatesException(@Mock Writer failingWriter) throws IOException {
        // GIVEN
        Duration duration = Duration.ofSeconds(1);
        WriterContext context = null;
        // Simulate IOException on any write call
        doThrow(new IOException("simulated I/O failure"))
                .when(failingWriter).write(any(char[].class), anyInt(), anyInt());

        // WHEN / THEN
        IOException ex = assertThrows(IOException.class,
                () -> durationWriter.writePrimitiveForm(duration, failingWriter, context),
                "IOException from underlying Writer should be propagated");
        assertEquals("simulated I/O failure", ex.getMessage());
    }
}