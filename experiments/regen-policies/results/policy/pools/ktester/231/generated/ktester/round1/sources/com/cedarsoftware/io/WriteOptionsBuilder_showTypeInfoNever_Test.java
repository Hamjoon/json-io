package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class WriteOptionsBuilder_showTypeInfoNever_Test {

    /**
     * Supplies builders that have been configured with a ShowType other than NEVER.
     */
    static Stream<WriteOptionsBuilder> previousShowTypeProvider() {
        WriteOptionsBuilder always = new WriteOptionsBuilder().showTypeInfoAlways();
        WriteOptionsBuilder minimal = new WriteOptionsBuilder().showTypeInfoMinimal();
        return Stream.of(always, minimal);
    }

    @Test
    void testShowTypeInfoNeverSetsNever() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.showTypeInfoNever();
        // verify fluent API (same instance)
        assertSame(builder, returned, "showTypeInfoNever() must return the same builder instance");
        WriteOptions opts = builder.build();
        assertTrue(opts.isNeverShowingType(), "showTypeInfoNever() should configure WriteOptions to never show type information");
        assertFalse(opts.isAlwaysShowingType(), "After showTypeInfoNever(), isAlwaysShowingType() must be false");
        assertFalse(opts.isMinimalShowingType(), "After showTypeInfoNever(), isMinimalShowingType() must be false");
    }

    @Test
    void testDefaultShowTypeInfoIsMinimal() {
        // Build options without calling showTypeInfoNever()
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();
        // The default is MINIMAL as defined in DefaultWriteOptions
        assertTrue(defaultOpts.isMinimalShowingType(), "Default WriteOptions should have minimal type information");
        assertFalse(defaultOpts.isNeverShowingType(), "Default WriteOptions should not be set to never show type information");
        assertFalse(defaultOpts.isAlwaysShowingType(), "Default WriteOptions should not be set to always show type information");
    }

    @Test
    void testShowTypeInfoNeverIdempotent() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoNever().// second call
        showTypeInfoNever();
        WriteOptions opts = builder.build();
        assertTrue(opts.isNeverShowingType(), "Second invocation must keep ShowType = NEVER");
        assertFalse(opts.isAlwaysShowingType(), "Second invocation must keep Always = false");
        assertFalse(opts.isMinimalShowingType(), "Second invocation must keep Minimal = false");
    }

    @Test
    void testShowTypeInfoNeverLeavesOtherOptionsIntact() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(// another option
        true).shortMetaKeys(// another option
        true).// the method under test
        showTypeInfoNever();
        WriteOptions opts = builder.build();
        assertTrue(opts.isNeverShowingType(), "ShowType must be NEVER after calling showTypeInfoNever()");
        assertTrue(opts.isPrettyPrint(), "prettyPrint flag must remain true");
        assertTrue(opts.isShortMetaKeys(), "shortMetaKeys flag must remain true");
    }

    @Test
    void testShowTypeInfoNeverChainingWithOtherMethods() {
        WriteOptions opts = new WriteOptionsBuilder().prettyPrint(true).showTypeInfoNever().shortMetaKeys(true).build();
        assertTrue(opts.isNeverShowingType(), "ShowType must be NEVER when showTypeInfoNever() is in the middle of a chain");
        assertTrue(opts.isPrettyPrint(), "prettyPrint must stay true");
        assertTrue(opts.isShortMetaKeys(), "shortMetaKeys must stay true");
    }

    @ParameterizedTest
    @MethodSource("previousShowTypeProvider")
    void testShowTypeInfoNeverOverridesPreviousShowType(WriteOptionsBuilder preConfiguredBuilder) {
        // preConfiguredBuilder already has a ShowType set (ALWAYS or MINIMAL)
        WriteOptionsBuilder afterNever = preConfiguredBuilder.showTypeInfoNever();
        WriteOptions opts = afterNever.build();
        assertTrue(opts.isNeverShowingType(), "showTypeInfoNever() must override any previous ShowType configuration");
        assertFalse(opts.isAlwaysShowingType(), "After overriding, alwaysShowing must be false");
        assertFalse(opts.isMinimalShowingType(), "After overriding, minimalShowing must be false");
    }

    @Test
    void testShowTypeInfoNeverReturnsSameInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.showTypeInfoNever();
        assertSame(builder, returned, "showTypeInfoNever() must return the same WriteOptionsBuilder instance for chaining");
    }
}
