package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeEnumSetOldWay_Test {

    /**
     * Provides combinations of two successive calls to {@code writeEnumSetOldWay}
     * together with the expected final flag value.
     */
    private static Stream<Arguments> toggleScenarios() {
        return Stream.of(// true -> false  => final false
        Arguments.of(true, false, false, "Calling writeEnumSetOldWay(true) then writeEnumSetOldWay(false) should result in false"), // false -> true  => final true
        Arguments.of(false, true, true, "Calling writeEnumSetOldWay(false) then writeEnumSetOldWay(true) should result in true"));
    }

    @Test
    void defaultEnumSetWrittenOldWayIsTrue() {
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(opts.isEnumSetWrittenOldWay(), "The default value for enumSetWrittenOldWay should be true");
    }

    @Test
    void writeEnumSetOldWayCanBeSetToFalse() {
        WriteOptions opts = new WriteOptionsBuilder().writeEnumSetOldWay(false).build();
        assertFalse(opts.isEnumSetWrittenOldWay(), "writeEnumSetOldWay(false) should set enumSetWrittenOldWay to false");
    }

    @Test
    void writeEnumSetOldWayCanBeSetToTrueExplicitly() {
        WriteOptions opts = new WriteOptionsBuilder().writeEnumSetOldWay(true).build();
        assertTrue(opts.isEnumSetWrittenOldWay(), "writeEnumSetOldWay(true) should set enumSetWrittenOldWay to true");
    }

    @Test
    void writeEnumSetOldWayReturnsSameBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.writeEnumSetOldWay(false);
        assertSame(builder, returned, "writeEnumSetOldWay should return the same WriteOptionsBuilder instance for chaining");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("toggleScenarios")
    void writeEnumSetOldWayMultipleCallsOverwritePrevious(boolean first, boolean second, boolean expected, String description) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First call – verify fluent return
        WriteOptionsBuilder afterFirst = builder.writeEnumSetOldWay(first);
        assertSame(builder, afterFirst, "First call should return the same builder instance");
        // Second call – also verify fluent return
        WriteOptionsBuilder afterSecond = builder.writeEnumSetOldWay(second);
        assertSame(builder, afterSecond, "Second call should return the same builder instance");
        // Build and verify final flag value
        WriteOptions opts = builder.build();
        assertEquals(expected, opts.isEnumSetWrittenOldWay(), "After two calls the flag should reflect the last supplied value");
    }

    @Test
    void writeEnumSetOldWayFluentChainingWithOtherOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Chain writeEnumSetOldWay(false) with prettyPrint(true)
        WriteOptionsBuilder afterEnum = builder.writeEnumSetOldWay(false);
        assertSame(builder, afterEnum, "writeEnumSetOldWay should return the same builder for chaining");
        WriteOptionsBuilder afterPretty = builder.prettyPrint(true);
        assertSame(builder, afterPretty, "prettyPrint should also return the same builder for chaining");
        // Build and verify both options
        WriteOptions opts = builder.build();
        assertFalse(opts.isEnumSetWrittenOldWay(), "EnumSet flag should be false after chaining");
        assertTrue(opts.isPrettyPrint(), "prettyPrint flag should be true after chaining");
    }

    @Test
    void defaultRemainsTrueWhenOtherOptionsAreUsed() {
        WriteOptions opts = new WriteOptionsBuilder().prettyPrint(// unrelated option
        true).// unrelated option
        longDateFormat().build();
        assertTrue(opts.isEnumSetWrittenOldWay(), "Default enumSetWrittenOldWay should remain true when other options are set");
    }
}