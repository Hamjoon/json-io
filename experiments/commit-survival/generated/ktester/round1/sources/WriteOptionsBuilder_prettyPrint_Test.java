package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class WriteOptionsBuilder_prettyPrint_Test {

    private WriteOptionsBuilder builder;

    /**
     * Simple holder for toggle‑sequence test data.
     */
    private static final class ArgumentsHolder {

        final List<Boolean> toggleValues;

        final boolean expectedResult;

        final String description;

        ArgumentsHolder(List<Boolean> toggleValues, boolean expectedResult, String description) {
            this.toggleValues = toggleValues;
            this.expectedResult = expectedResult;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder to avoid cross‑test state leakage.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current test implementation.
        builder = null;
    }

    private static Stream<ArgumentsHolder> toggleSequenceProvider() {
        return Stream.of(new ArgumentsHolder(List.of(true, false), false, "prettyPrint(true) then prettyPrint(false) should result in false"), new ArgumentsHolder(List.of(false, true), true, "prettyPrint(false) then prettyPrint(true) should result in true"));
    }

    @Test
    void prettyPrint_defaultIsFalse() {
        // The builder creates a WriteOptions with prettyPrint = false by default.
        WriteOptions options = builder.build();
        assertFalse(options.isPrettyPrint(), "Pretty‑print should be disabled by default");
    }

    @Test
    void prettyPrint_trueSetsFlag() {
        WriteOptions options = builder.prettyPrint(true).build();
        assertTrue(options.isPrettyPrint(), "Pretty‑print should be enabled after calling prettyPrint(true)");
    }

    @Test
    void prettyPrint_falseSetsFlag() {
        WriteOptions options = builder.prettyPrint(false).build();
        assertFalse(options.isPrettyPrint(), "Pretty‑print should be disabled after calling prettyPrint(false)");
    }

    @Test
    void prettyPrint_isChainable() {
        // Verify that the method returns the builder itself, allowing fluent chaining.
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        assertSame(builder, returned, "prettyPrint should return the same builder instance for chaining");
        // After chaining, the built options must reflect the last supplied value.
        WriteOptions options = builder.prettyPrint(false).build();
        assertFalse(options.isPrettyPrint(), "The last call to prettyPrint(false) should override the previous true value");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("toggleSequenceProvider")
    void prettyPrint_toggleSequence(ArgumentsHolder holder) {
        // Apply each toggle in order.
        for (Boolean flag : holder.toggleValues) {
            builder.prettyPrint(flag);
        }
        WriteOptions options = builder.build();
        assertEquals(holder.expectedResult, options.isPrettyPrint(), holder.description);
    }

    @Test
    void prettyPrint_doesNotAffectOtherOptions() {
        WriteOptions options = builder.prettyPrint(true).build();
        // A selection of unrelated defaults; all should stay false.
        assertAll("Unrelated defaults", () -> assertFalse(options.isShortMetaKeys(), "shortMetaKeys should remain false"), () -> assertFalse(options.isSkipNullFields(), "skipNullFields should remain false"), () -> assertFalse(options.isAllowNanAndInfinity(), "allowNanAndInfinity should remain false"), () -> assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings should remain false"));
    }

    @Test
    void builtWriteOptions_snapshotIsImmutable() {
        // Build with prettyPrint = true.
        WriteOptions firstOptions = builder.prettyPrint(true).build();
        // Change the builder after the build.
        builder.prettyPrint(false);
        // The previously built instance must still report true.
        assertTrue(firstOptions.isPrettyPrint(), "The WriteOptions instance returned by build() must retain the state at build time");
    }

    @Test
    void fluentChaining_withAnotherOption() {
        WriteOptions options = builder.prettyPrint(true).shortMetaKeys(// another fluent method
        true).build();
        assertAll("Both flags should be true after chaining", () -> assertTrue(options.isPrettyPrint(), "prettyPrint should be true"), () -> assertTrue(options.isShortMetaKeys(), "shortMetaKeys should be true"));
    }
}
