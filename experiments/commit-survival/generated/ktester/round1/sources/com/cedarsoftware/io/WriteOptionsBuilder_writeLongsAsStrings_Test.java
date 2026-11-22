package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeLongsAsStrings_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Method source supplying the two override scenarios required by the JSON test cases.
     */
    private static Stream<Arguments> provideFlagSequences() {
        return Stream.of(// true then false  => final false
        Arguments.of(new boolean[] { true, false }, false), // false then true  => final true
        Arguments.of(new boolean[] { false, true }, true));
    }

    @Test
    void defaultWriteLongsAsStrings_isFalse() {
        WriteOptions options = builder.build();
        assertFalse(options.isWriteLongsAsStrings(), "By default, writeLongsAsStrings should be false");
    }

    @Test
    void writeLongsAsStrings_true_setsOptionAndIsFluent() {
        // Verify fluent return
        WriteOptionsBuilder returned = builder.writeLongsAsStrings(true);
        assertSame(builder, returned, "writeLongsAsStrings should return the same builder instance");
        // Verify the option is applied after build
        WriteOptions options = builder.build();
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings(true) should enable the option");
    }

    @Test
    void writeLongsAsStrings_false_overridesPreviousSetting() {
        // enable first
        builder.writeLongsAsStrings(true);
        // then disable
        builder.writeLongsAsStrings(false);
        WriteOptions options = builder.build();
        assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings(false) should disable the option even after it was enabled");
    }

    /**
     * Parameterized test for override order: true → false and false → true.
     */
    @ParameterizedTest(name = "{index}: sequence {0} => expected {1}")
    @MethodSource("provideFlagSequences")
    void writeLongsAsStrings_overrideOrder(boolean[] sequence, boolean expected) {
        for (boolean flag : sequence) {
            builder.writeLongsAsStrings(flag);
        }
        WriteOptions options = builder.build();
        assertEquals(expected, options.isWriteLongsAsStrings(), () -> "After sequence " + java.util.Arrays.toString(sequence) + " the flag should be " + expected);
    }

    /**
     * Ensure that setting another option (prettyPrint) does not interfere with writeLongsAsStrings.
     */
    @Test
    void writeLongsAsStrings_doesNotAffectOtherOptions() {
        // set a different flag first
        builder.prettyPrint(true).writeLongsAsStrings(// then enable writeLongsAsStrings
        true);
        WriteOptions options = builder.build();
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings(true) should enable the flag");
        assertTrue(options.isPrettyPrint(), "prettyPrint(true) should remain true and not be altered by writeLongsAsStrings");
    }
}
