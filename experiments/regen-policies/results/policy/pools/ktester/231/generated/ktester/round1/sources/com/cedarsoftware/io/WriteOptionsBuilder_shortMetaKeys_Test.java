package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_shortMetaKeys_Test {

    /**
     * Verify that calling {@code shortMetaKeys(true)} results in a
     * {@link WriteOptions} where {@code isShortMetaKeys()} returns {@code true}.
     */
    @Test
    void shortMetaKeys_true_isReflectedInBuiltOptions() {
        WriteOptions opts = new WriteOptionsBuilder().shortMetaKeys(// the method under test
        true).build();
        assertTrue(opts.isShortMetaKeys(), "shortMetaKeys(true) should set the flag to true in the built WriteOptions");
    }

    /**
     * Verify that when the flag is not set (or set to {@code false}),
     * the default value {@code false} is retained.
     */
    @Test
    void shortMetaKeys_false_defaultsToFalse() {
        // Explicitly set to false to make the intention clear
        WriteOptions opts = new WriteOptionsBuilder().shortMetaKeys(false).build();
        assertFalse(opts.isShortMetaKeys(), "shortMetaKeys(false) should leave the flag as false in the built WriteOptions");
    }

    /**
     * Ensure that the builder remains mutable after calling {@code shortMetaKeys}
     * and that other unrelated options keep their default values.
     */
    @Test
    void shortMetaKeys_chainingDoesNotAffectOtherOptions() {
        WriteOptions opts = new WriteOptionsBuilder().shortMetaKeys(// method under test
        true).prettyPrint(// another option to verify chaining
        true).build();
        // Verify the flag we set
        assertTrue(opts.isShortMetaKeys(), "shortMetaKeys(true) should be true");
        // Verify that the unrelated option was also applied, proving chaining works
        assertTrue(opts.isPrettyPrint(), "prettyPrint(true) should be true, confirming fluent chaining works");
        // Verify a default option that we did not touch remains at its default (e.g., allowNanAndInfinity)
        assertFalse(opts.isAllowNanAndInfinity(), "allowNanAndInfinity should retain its default false value");
    }

    /**
     * Verify that creating a new builder from an existing {@link WriteOptions}
     * copies the {@code shortMetaKeys} setting correctly.
     */
    @Test
    void shortMetaKeys_copiedFromExistingWriteOptions() {
        // Build an initial options instance with shortMetaKeys = true
        WriteOptions original = new WriteOptionsBuilder().shortMetaKeys(true).build();
        // Create a new builder from the original options (the constructor exists in the library)
        WriteOptions copy = new WriteOptionsBuilder(original).build();
        assertTrue(copy.isShortMetaKeys(), "The copied WriteOptions should retain shortMetaKeys=true from the original");
    }

    /* --------------------------------------------------------------
     *  Parameterized basic functionality tests
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "shortMetaKeys({0}) should be reflected in built options")
    @CsvSource({ "true", "false" })
    void shortMetaKeys_basicFunctionality(boolean flag) {
        WriteOptions opts = new WriteOptionsBuilder().shortMetaKeys(// method under test
        flag).build();
        if (flag) {
            assertTrue(opts.isShortMetaKeys(), "shortMetaKeys(true) should set the flag to true in the built WriteOptions");
        } else {
            assertFalse(opts.isShortMetaKeys(), "shortMetaKeys(false) should leave the flag as false in the built WriteOptions");
        }
    }

    /* --------------------------------------------------------------
     *  Verify fluent‑interface identity (method returns the same builder)
     * -------------------------------------------------------------- */
    @Test
    void shortMetaKeys_returnsSameBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.shortMetaKeys(true);
        // The builder should return itself to allow chaining.
        assertSame(builder, returned, "shortMetaKeys(true) must return the same WriteOptionsBuilder instance for fluent chaining");
    }

    /* --------------------------------------------------------------
     *  Ensure later calls overwrite earlier ones (last call wins)
     * -------------------------------------------------------------- */
    @Test
    void shortMetaKeys_subsequentCallsOverwritePreviousValue() {
        WriteOptions opts = new WriteOptionsBuilder().shortMetaKeys(// first call
        true).shortMetaKeys(// second call – should win
        false).build();
        assertFalse(opts.isShortMetaKeys(), "After calling shortMetaKeys(true) then shortMetaKeys(false), the final flag should be false");
    }
}
