package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_isoDateTimeFormat_Test {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // The builder has a public no‑arg constructor.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        builder = null;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<String> customDateTimeFormats() {
        return Stream.of("MM/dd/yyyy HH:mm", "dd-MM-yyyy HH:mm:ss.SSS", "yyyy/MM/dd");
    }

    /**
     * Helper that extracts the date‑time format string from a {@link WriteOptions}
     * instance via reflection. This is used because the public API of
     * {@code WriteOptions} does not expose a {@code getDateTimeFormat()} method.
     */
    private static String getDateTimeFormat(WriteOptions options) {
        try {
            Field f = WriteOptions.class.getDeclaredField("dateTimeFormat");
            f.setAccessible(true);
            return (String) f.get(options);
        } catch (NoSuchFieldException e) {
            // If the field name changes, try the more generic "dateFormat"
            try {
                Field f = WriteOptions.class.getDeclaredField("dateFormat");
                f.setAccessible(true);
                return (String) f.get(options);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to retrieve date‑time format via reflection", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to retrieve date‑time format via reflection", e);
        }
    }

    /**
     * Verify that {@code isoDateTimeFormat()} returns the same builder instance
     * (fluent API) and does not throw any exception.
     */
    @Test
    void isoDateTimeFormat_returnsSameBuilderInstance() {
        // Act
        WriteOptionsBuilder result = builder.isoDateTimeFormat();
        // Assert
        assertSame(builder, result, "isoDateTimeFormat() should return the same builder instance for fluent chaining");
    }

    /**
     * Verify that after calling {@code isoDateTimeFormat()} the builder can still
     * produce a {@link WriteOptions} instance via {@code build()} without
     * throwing an exception. This indirectly confirms that the internal state
     * remains consistent.
     */
    @Test
    void isoDateTimeFormat_allowsSubsequentBuild() {
        // Act
        // set ISO date‑time format
        builder.isoDateTimeFormat();
        // build the final options object
        WriteOptions options = builder.build();
        // Assert
        assertNotNull(options, "build() should return a non‑null WriteOptions instance after isoDateTimeFormat()");
    }

    /**
     * Verify that calling {@code isoDateTimeFormat()} twice still returns the
     * same builder instance and does not change the fluent contract.
     */
    @Test
    void isoDateTimeFormat_multipleCallsRemainFluent() {
        // Act
        WriteOptionsBuilder firstCall = builder.isoDateTimeFormat();
        WriteOptionsBuilder secondCall = builder.isoDateTimeFormat();
        // Assert
        assertSame(builder, firstCall, "First call to isoDateTimeFormat() should return the original builder");
        assertSame(builder, secondCall, "Second call to isoDateTimeFormat() should also return the original builder");
    }

    /**
     * Verify that the built {@link WriteOptions} reflects the ISO date‑time format
     * after calling {@code isoDateTimeFormat()} on a fresh builder.
     */
    @Test
    void isoDateTimeFormat_setsIsoDateTimeFormatOnBuild() {
        builder.isoDateTimeFormat();
        WriteOptions options = builder.build();
        assertNotNull(options, "build() must not return null");
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(options), "WriteOptions should contain the ISO date‑time format after isoDateTimeFormat()");
    }

    /**
     * Ensure that a previously supplied custom format is overridden by
     * {@code isoDateTimeFormat()}.
     */
    @ParameterizedTest
    @MethodSource("customDateTimeFormats")
    void isoDateTimeFormat_overridesCustomDateTimeFormat(String customFormat) {
        // Set a custom format first.
        builder.dateTimeFormat(customFormat);
        // Then override with the ISO constant.
        builder.isoDateTimeFormat();
        WriteOptions options = builder.build();
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(options), "ISO format must override any previously set custom format");
    }

    /**
     * Verify that calling {@code isoDateTimeFormat()} twice is idempotent:
     * the builder instance remains the same and the resulting format stays ISO.
     */
    @Test
    void isoDateTimeFormat_multipleCallsRemainFluentAndIdempotent() {
        WriteOptionsBuilder first = builder.isoDateTimeFormat();
        WriteOptionsBuilder second = builder.isoDateTimeFormat();
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        WriteOptions options = builder.build();
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(options), "Repeated calls must leave the format as ISO");
    }

    /**
     * Confirm that {@code isoDateTimeFormat()} does not disturb other options
     * such as {@code prettyPrint}.
     */
    @Test
    void isoDateTimeFormat_doesNotAffectOtherOptions() {
        // enable pretty printing
        builder.prettyPrint(true);
        // set ISO format
        builder.isoDateTimeFormat();
        WriteOptions options = builder.build();
        assertTrue(options.isPrettyPrint(), "prettyPrint(true) should be retained after isoDateTimeFormat()");
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(options), "Date‑time format must be ISO");
    }

    /**
     * Verify builder reuse: a second {@code build()} after another
     * {@code isoDateTimeFormat()} call produces a new {@link WriteOptions}
     * with the same ISO format, while the first options object remains unchanged.
     */
    @Test
    void isoDateTimeFormat_builderReuseAfterBuild() {
        // First build
        builder.isoDateTimeFormat();
        WriteOptions firstOptions = builder.build();
        // Change nothing else, call isoDateTimeFormat again and build a second instance
        builder.isoDateTimeFormat();
        WriteOptions secondOptions = builder.build();
        // Both should report the ISO format
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(firstOptions), "First built options should retain ISO format");
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(secondOptions), "Second built options should also retain ISO format");
        // Ensure they are distinct objects (builder should create a new WriteOptions each time)
        assertNotSame(firstOptions, secondOptions, "Each call to build() must return a new WriteOptions instance");
    }

    /**
     * Verify that {@code isoDateTimeFormat()} overrides a format set by
     * {@code longDateFormat()}.
     */
    @Test
    void isoDateTimeFormat_overridesLongDateFormat() {
        // set a long‑date format (implementation‑specific)
        builder.longDateFormat();
        // then override with ISO
        builder.isoDateTimeFormat();
        WriteOptions options = builder.build();
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(options), "ISO format must override the format set by longDateFormat()");
    }

    /**
     * Validate that {@code isoDateTimeFormat()} works correctly at the end of a
     * longer fluent chain.
     */
    @Test
    void isoDateTimeFormat_fluentReturnAfterOtherChainedCalls() {
        WriteOptionsBuilder chainResult = builder.prettyPrint(true).allowNanAndInfinity(false).isoDateTimeFormat();
        assertSame(builder, chainResult, "isoDateTimeFormat() must return the original builder even after a chain");
        WriteOptions options = builder.build();
        assertTrue(options.isPrettyPrint(), "prettyPrint(true) should be preserved in the final WriteOptions");
        assertFalse(options.isAllowNanAndInfinity(), "allowNanAndInfinity(false) should be preserved in the final WriteOptions");
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getDateTimeFormat(options), "Final WriteOptions must contain the ISO date‑time format");
    }
}
