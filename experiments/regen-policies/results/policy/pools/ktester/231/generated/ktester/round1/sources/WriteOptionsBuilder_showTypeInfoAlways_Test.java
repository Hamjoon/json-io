package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_showTypeInfoAlways_Test {

    @Test
    void testShowTypeInfoAlwaysChangesOption() {
        // Verify the default behavior (should be MINIMAL)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse(defaultOptions.isAlwaysShowingType(), "Default options should not always show type");
        assertTrue(defaultOptions.isMinimalShowingType(), "Default options should show minimal type");
        assertFalse(defaultOptions.isNeverShowingType(), "Default options should not never show type");
        // Apply the builder method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoAlways();
        WriteOptions options = builder.build();
        // Verify that the option has been updated correctly
        assertTrue(options.isAlwaysShowingType(), "showTypeInfoAlways() should set ALWAYS mode");
        assertFalse(options.isMinimalShowingType(), "After showTypeInfoAlways() the mode should no longer be MINIMAL");
        assertFalse(options.isNeverShowingType(), "After showTypeInfoAlways() the mode should not be NEVER");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testFluentChainingOverridesPreviousSetting() {
        // Start with NEVER, then chain ALWAYS
        WriteOptionsBuilder builder = new WriteOptionsBuilder().// set to NEVER first
        showTypeInfoNever().// override to ALWAYS
        showTypeInfoAlways();
        WriteOptions options = builder.build();
        assertTrue(options.isAlwaysShowingType(), "Chaining showTypeInfoAlways() after showTypeInfoNever() must result in ALWAYS");
        assertFalse(options.isNeverShowingType(), "NEVER flag must be cleared after overriding with ALWAYS");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testShowTypeInfoAlwaysReturnsSameBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.showTypeInfoAlways();
        assertSame(builder, returned, "showTypeInfoAlways() must return the same builder instance for fluent API");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUnrelatedOptionsRemainAtDefaults() {
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoAlways().build();
        // Defaults defined in DefaultWriteOptions
        assertFalse(options.isPrettyPrint(), "prettyPrint should remain false (default) after changing showTypeInfo");
        assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings should remain false (default) after changing showTypeInfo");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testShowTypeInfoAlwaysIdempotentWhenCalledTwice() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoAlways().// second call should be a no‑op
        showTypeInfoAlways();
        WriteOptions options = builder.build();
        assertTrue(options.isAlwaysShowingType(), "After calling showTypeInfoAlways() twice, the mode must be ALWAYS");
        assertFalse(options.isNeverShowingType(), "Never flag must stay false after repeated calls");
        assertFalse(options.isMinimalShowingType(), "Minimal flag must stay false after repeated calls");
    }

    @Test
    void testShowTypeInfoAlwaysIdempotentAfterNeverThenAlwaysTwice() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().// set to NEVER first
        showTypeInfoNever().// first override to ALWAYS
        showTypeInfoAlways().// second override (should stay ALWAYS)
        showTypeInfoAlways();
        WriteOptions options = builder.build();
        assertTrue(options.isAlwaysShowingType(), "Final mode must be ALWAYS after NEVER then two ALWAYS calls");
        assertFalse(options.isNeverShowingType(), "Never flag must be cleared after overriding with ALWAYS");
        assertFalse(options.isMinimalShowingType(), "Minimal flag must be cleared after overriding with ALWAYS");
    }
}
