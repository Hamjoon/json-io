package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WriteOptionsBuilder_shortMetaKeys_Test {

    @Test
    void shortMetaKeysTrueIsReflectedInBuiltOptions() {
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(true).build();
        assertTrue(options.isShortMetaKeys(), "shortMetaKeys(true) should result in isShortMetaKeys() returning true");
    }

    @Test
    void shortMetaKeysFalseIsReflectedInBuiltOptions() {
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(false).build();
        assertFalse(options.isShortMetaKeys(), "shortMetaKeys(false) should result in isShortMetaKeys() returning false");
    }

    @Test
    void shortMetaKeysReturnsBuilderForChaining() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.shortMetaKeys(true);
        assertSame(builder, returned, "shortMetaKeys should return the same builder instance to allow method chaining");
    }

    @Test
    void copyConstructorPreservesExistingValueWhenNotOverridden() {
        // Build an initial options instance with shortMetaKeys set to true
        WriteOptions original = new WriteOptionsBuilder().shortMetaKeys(true).build();
        // Create a new builder from the original but do NOT call shortMetaKeys()
        WriteOptionsBuilder copyBuilder = new WriteOptionsBuilder(original);
        WriteOptions copied = copyBuilder.build();
        assertTrue(copied.isShortMetaKeys(), "Copy constructor should preserve the shortMetaKeys flag when it is not overridden");
    }

    @Test
    void copyConstructorOverridesExistingValueWhenSet() {
        // Original with false
        WriteOptions original = new WriteOptionsBuilder().shortMetaKeys(false).build();
        // Builder based on original, then override to true
        WriteOptions overridden = new WriteOptionsBuilder(original).shortMetaKeys(true).build();
        assertTrue(overridden.isShortMetaKeys(), "shortMetaKeys(true) on a copied builder should override the previous value");
    }

    /* ------------------------------------------------------------
     *  Parameterized basic functionality (true / false)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "shortMetaKeys({0}) should be reflected in built options")
    @CsvSource({ "true, true", "false, false" })
    void shortMetaKeysBasic(boolean input, boolean expected) {
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(input).build();
        assertEquals(expected, options.isShortMetaKeys(), () -> "shortMetaKeys(" + input + ") should result in isShortMetaKeys() == " + expected);
    }

    /* ------------------------------------------------------------
     *  Default value when method is never called
     * ------------------------------------------------------------ */
    @Test
    void defaultShortMetaKeysIsFalse() {
        WriteOptions options = new WriteOptionsBuilder().build();
        assertFalse(options.isShortMetaKeys(), "A newly created WriteOptionsBuilder should have shortMetaKeys == false by default");
    }

    /* ------------------------------------------------------------
     *  Overriding a previously set value
     * ------------------------------------------------------------ */
    @Test
    void laterCallOverridesEarlierValue() {
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(// first call
        true).shortMetaKeys(// second call – should win
        false).build();
        assertFalse(options.isShortMetaKeys(), "The second call to shortMetaKeys(false) must override the earlier true value");
    }

    /* ------------------------------------------------------------
     *  Interaction with another option (prettyPrint) – method chaining
     * ------------------------------------------------------------ */
    @Test
    void chainingWithOtherOptionRetainsBothSettings() {
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(true).prettyPrint(true).build();
        assertAll(() -> assertTrue(options.isShortMetaKeys(), "shortMetaKeys(true) should be retained after chaining"), () -> assertTrue(options.isPrettyPrint(), "prettyPrint(true) should be retained after chaining"));
    }

    /* ------------------------------------------------------------
     *  No side‑effects on unrelated options
     * ------------------------------------------------------------ */
    @Test
    void shortMetaKeysDoesNotAffectOtherFlags() {
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(true).build();
        assertAll(() -> assertTrue(options.isShortMetaKeys(), "shortMetaKeys flag must be true as set"), () -> assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings should remain false (default)"), () -> assertFalse(options.isSkipNullFields(), "skipNullFields should remain false (default)"), () -> assertFalse(options.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays should remain false (default)"));
    }
}
