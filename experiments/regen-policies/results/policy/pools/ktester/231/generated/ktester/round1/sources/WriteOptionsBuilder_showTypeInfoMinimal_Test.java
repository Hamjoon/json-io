package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_showTypeInfoMinimal_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Verify that the default {@link WriteOptions} created by the builder already has
     * minimal type information enabled, and that invoking {@code showTypeInfoMinimal()}
     * leaves the state unchanged (still minimal).
     */
    @Test
    void defaultAndExplicitMinimalShowsMinimal() {
        // default – without calling the method
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();
        assertTrue(defaultOpts.isMinimalShowingType(), "Default WriteOptions should have minimal type info");
        assertFalse(defaultOpts.isAlwaysShowingType(), "Default WriteOptions should not be set to always show type");
        assertFalse(defaultOpts.isNeverShowingType(), "Default WriteOptions should not be set to never show type");
        // explicit call – should still be minimal
        WriteOptions explicitOpts = builder.showTypeInfoMinimal().build();
        assertTrue(explicitOpts.isMinimalShowingType(), "After calling showTypeInfoMinimal() the option should be minimal");
        assertFalse(explicitOpts.isAlwaysShowingType(), "After calling showTypeInfoMinimal() the option should not be always");
        assertFalse(explicitOpts.isNeverShowingType(), "After calling showTypeInfoMinimal() the option should not be never");
    }

    /**
     * Verify that when a {@link WriteOptions} instance with a different {@code ShowType}
     * (e.g., ALWAYS) is copied, calling {@code showTypeInfoMinimal()} correctly overrides
     * the previous setting.
     */
    @Test
    void copyConstructorThenSetMinimalOverridesPreviousSetting() {
        // Build an options instance that always shows type information
        WriteOptions alwaysOpts = new WriteOptionsBuilder().showTypeInfoAlways().build();
        assertTrue(alwaysOpts.isAlwaysShowingType(), "Setup: options should be in ALWAYS mode before copy");
        // Use the copy‑constructor builder and change to MINIMAL
        WriteOptions afterCopy = new WriteOptionsBuilder(alwaysOpts).showTypeInfoMinimal().build();
        assertTrue(afterCopy.isMinimalShowingType(), "After copying and calling showTypeInfoMinimal() the option must be MINIMAL");
        assertFalse(afterCopy.isAlwaysShowingType(), "After calling showTypeInfoMinimal() the ALWAYS flag must be cleared");
        assertFalse(afterCopy.isNeverShowingType(), "After calling showTypeInfoMinimal() the NEVER flag must be cleared");
    }

    /**
     * Verify that the builder method returns the same builder instance (fluent API).
     */
    @Test
    void methodReturnsSameBuilderInstance() {
        WriteOptionsBuilder returned = builder.showTypeInfoMinimal();
        assertSame(builder, returned, "showTypeInfoMinimal() should return the same builder instance for chaining");
    }

    /**
     * Idempotence: calling {@code showTypeInfoMinimal()} twice must keep the setting MINIMAL
     * and still return the original builder.
     */
    @Test
    void idempotentCallsKeepMinimal() {
        WriteOptionsBuilder first = builder.showTypeInfoMinimal();
        // second call
        WriteOptionsBuilder second = first.showTypeInfoMinimal();
        assertSame(first, second, "Second call should return the same builder instance");
        WriteOptions opts = second.build();
        assertTrue(opts.isMinimalShowingType(), "After two successive calls the ShowType must remain MINIMAL");
    }

    /**
     * Ensure that calling {@code showTypeInfoMinimal()} after enabling {@code prettyPrint}
     * does not affect the prettyPrint flag.
     */
    @Test
    void minimalDoesNotAffectPrettyPrint() {
        WriteOptions opts = builder.prettyPrint(// enable another option first
        true).// then set minimal type info
        showTypeInfoMinimal().build();
        assertTrue(opts.isPrettyPrint(), "prettyPrint flag must stay true");
        assertTrue(opts.isMinimalShowingType(), "ShowType must be MINIMAL");
    }

    /**
     * Ensure that calling {@code showTypeInfoMinimal()} after enabling {@code shortMetaKeys}
     * does not affect the shortMetaKeys flag.
     */
    @Test
    void minimalDoesNotAffectShortMetaKeys() {
        WriteOptions opts = builder.shortMetaKeys(// enable another option first
        true).showTypeInfoMinimal().build();
        assertTrue(opts.isShortMetaKeys(), "shortMetaKeys flag must stay true");
        assertTrue(opts.isMinimalShowingType(), "ShowType must be MINIMAL");
    }

    /**
     * Chain three type‑visibility calls: ALWAYS → NEVER → MINIMAL.
     * The final state must be MINIMAL, demonstrating that the last call wins.
     */
    @Test
    void chainAlwaysNeverMinimalResultsInMinimal() {
        WriteOptions opts = builder.showTypeInfoAlways().showTypeInfoNever().showTypeInfoMinimal().build();
        assertTrue(opts.isMinimalShowingType(), "Final ShowType should be MINIMAL");
        assertFalse(opts.isAlwaysShowingType(), "ALWAYS flag must be cleared");
        assertFalse(opts.isNeverShowingType(), "NEVER flag must be cleared");
    }

    /**
     * Verify that custom options added before calling {@code showTypeInfoMinimal()}
     * are preserved in the built {@link WriteOptions}.
     */
    @Test
    void customOptionIsPreservedAfterMinimal() {
        WriteOptions opts = builder.addCustomOption("myKey", 123).showTypeInfoMinimal().build();
        assertEquals(123, opts.getCustomOption("myKey"), "Custom option added before showTypeInfoMinimal() must be retained");
        assertTrue(opts.isMinimalShowingType(), "ShowType must still be MINIMAL");
    }

    /**
     * Validate that invoking {@code showTypeInfoMinimal()} does not change the default
     * LRU cache size (should remain 1000 unless explicitly modified).
     */
    @Test
    void lruSizeRemainsDefaultAfterMinimal() {
        WriteOptions opts = builder.showTypeInfoMinimal().build();
        assertEquals(1000, opts.getLruSize(), "LRU size should stay at its default value of 1000");
    }
}
