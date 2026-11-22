package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_closeStream_Test {

    private static Stream<Arguments> toggleProvider() {
        return Stream.of(Arguments.of(false, true, true), Arguments.of(true, false, false));
    }

    @Test
    void testDefaultCloseStream_isTrue() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isCloseStream(), "The default value for closeStream should be true");
    }

    @Test
    void testCloseStream_trueKeepsTrue() {
        ReadOptions options = new ReadOptionsBuilder().closeStream(true).build();
        assertTrue(options.isCloseStream(), "closeStream(true) should result in isCloseStream() returning true");
    }

    @Test
    void testCloseStream_falseChangesToFalse() {
        ReadOptions options = new ReadOptionsBuilder().closeStream(false).build();
        assertFalse(options.isCloseStream(), "closeStream(false) should result in isCloseStream() returning false");
    }

    @Test
    void testCloseStream_returnsBuilderForFluentCalls() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertSame(builder, builder.closeStream(false), "closeStream should return the same builder instance for fluent usage");
    }

    /* -------------------------------------------------------------
     * Group: testCloseStreamDefault
     * ------------------------------------------------------------- */
    @Test
    void testCloseStreamDefault_isTrue() {
        // When a builder is created without calling closeStream(),
        // the built ReadOptions should report the default value (true).
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isCloseStream(), "The default value for closeStream should be true");
    }

    /* -------------------------------------------------------------
     * Group: testCloseStreamSetFalse
     * ------------------------------------------------------------- */
    @Test
    void testCloseStreamSetFalse_isFalse() {
        // closeStream(false) must store the flag so that the built options
        // return false.
        ReadOptions options = new ReadOptionsBuilder().closeStream(false).build();
        assertFalse(options.isCloseStream(), "closeStream(false) should result in isCloseStream() returning false");
    }

    /* -------------------------------------------------------------
     * Group: testCloseStreamFluentReturn
     * ------------------------------------------------------------- */
    @Test
    void testCloseStreamFluentReturn_sameBuilderInstance() {
        // The method must return the same builder to allow chaining.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertSame(builder, builder.closeStream(true), "closeStream should return the same builder instance for fluent usage");
    }

    /* -------------------------------------------------------------
     * Group: testCloseStreamToggle
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: set false then true => expected {1}")
    @MethodSource("toggleProvider")
    void testCloseStreamToggle(boolean firstValue, boolean secondValue, boolean expected) {
        // Apply two successive calls and verify that the last call wins.
        ReadOptions options = new ReadOptionsBuilder().closeStream(firstValue).closeStream(secondValue).build();
        assertEquals(expected, options.isCloseStream(), "After toggling closeStream, the final value should match the last call");
    }

    /* -------------------------------------------------------------
     * Group: testCloseStreamDoesNotAffectOtherOption
     * ------------------------------------------------------------- */
    @Test
    void testCloseStreamDoesNotAffectOtherOption() {
        // Changing closeStream must not interfere with other builder options.
        int customMaxDepth = 2000;
        ReadOptions options = new ReadOptionsBuilder().closeStream(false).maxDepth(customMaxDepth).build();
        assertAll("Validate independent options", () -> assertFalse(options.isCloseStream(), "closeStream should be false as set"), () -> assertEquals(customMaxDepth, options.getMaxDepth(), "maxDepth should reflect the value set via builder"));
    }
}