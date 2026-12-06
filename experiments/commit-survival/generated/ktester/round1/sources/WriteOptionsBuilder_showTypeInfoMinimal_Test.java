package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_showTypeInfoMinimal_Test {

    @Test
    void showTypeInfoMinimalReturnsSameBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.showTypeInfoMinimal();
        assertSame(builder, returned, "showTypeInfoMinimal() should return the same builder instance for fluent chaining");
    }

    @Test
    void showTypeInfoMinimalSetsShowTypeToMinimal() {
        // Start with a different setting to ensure the method really changes the value.
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoAlways();
        // Apply the method under test.
        builder.showTypeInfoMinimal();
        WriteOptions options = builder.build();
        assertTrue(options.isMinimalShowingType(), "After calling showTypeInfoMinimal(), the WriteOptions should report minimal type info");
        assertFalse(options.isAlwaysShowingType(), "The builder should no longer be in ALWAYS mode after showTypeInfoMinimal()");
        assertFalse(options.isNeverShowingType(), "The builder should not be in NEVER mode after showTypeInfoMinimal()");
    }

    @Test
    void showTypeInfoMinimalOnFreshBuilderIsMinimal() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Directly invoke the method without any prior configuration.
        builder.showTypeInfoMinimal();
        WriteOptions options = builder.build();
        assertTrue(options.isMinimalShowingType(), "A fresh builder after showTypeInfoMinimal() must have minimal type info");
    }

    @Test
    void showTypeInfoMinimalOverridesNever() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoNever();
        builder.showTypeInfoMinimal();
        WriteOptions options = builder.build();
        assertTrue(options.isMinimalShowingType(), "showTypeInfoMinimal() must override a previous NEVER setting");
        assertFalse(options.isNeverShowingType(), "After overriding, the NEVER flag must be cleared");
    }

    @Test
    void showTypeInfoMinimalIsIdempotent() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoMinimal().// second call should have no effect
        showTypeInfoMinimal();
        WriteOptions options = builder.build();
        assertTrue(options.isMinimalShowingType(), "Repeated calls to showTypeInfoMinimal() must leave the flag at MINIMAL");
    }

    @Test
    void showTypeInfoMinimalInteractionWithShortMetaKeys_After() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoMinimal().shortMetaKeys(true);
        WriteOptions options = builder.build();
        assertTrue(options.isMinimalShowingType(), "showTypeInfoMinimal() should keep the MINIMAL flag when other options are set later");
        assertTrue(options.isShortMetaKeys(), "shortMetaKeys(true) must be retained");
    }

    @Test
    void showTypeInfoMinimalInteractionWithShortMetaKeys_Before() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().shortMetaKeys(// minimal should coexist with shortMetaKeys
        true).showTypeInfoMinimal();
        WriteOptions options = builder.build();
        assertTrue(options.isMinimalShowingType(), "showTypeInfoMinimal() must not clear previously set options");
        assertTrue(options.isShortMetaKeys(), "shortMetaKeys(true) must still be true after showTypeInfoMinimal()");
    }

    @Test
    void showTypeInfoMinimalDoesNotAffectPreviouslyBuiltOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoMinimal();
        // first instance – should be MINIMAL
        WriteOptions first = builder.build();
        // Change the builder again; the first instance must stay unchanged.
        builder.showTypeInfoNever();
        WriteOptions second = builder.build();
        assertTrue(first.isMinimalShowingType(), "The first built WriteOptions must remain MINIMAL");
        assertFalse(first.isNeverShowingType(), "The first built WriteOptions must not become NEVER after the builder is reused");
        assertTrue(second.isNeverShowingType(), "The second built WriteOptions should reflect the later NEVER setting");
    }

    @Test
    void showTypeInfoMinimalReferenceEqualityWhenCalledRepeatedly() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder r1 = builder.showTypeInfoMinimal();
        WriteOptionsBuilder r2 = builder.showTypeInfoMinimal();
        assertSame(builder, r1, "First call must return the original builder");
        assertSame(builder, r2, "Second call must also return the original builder");
    }

    @Test
    void showTypeInfoMinimalLeavesUnrelatedOptionsIntact() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().lruSize(2000).writeLongsAsStrings(true).addCustomOption("myKey", 42).showTypeInfoMinimal();
        WriteOptions options = builder.build();
        assertEquals(2000, options.getLruSize(), "lruSize should be preserved after calling showTypeInfoMinimal()");
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings flag should be preserved after calling showTypeInfoMinimal()");
        assertEquals(42, options.getCustomOption("myKey"), "Custom options added before showTypeInfoMinimal() must be retained");
        assertTrue(options.isMinimalShowingType(), "The showTypeInfo flag must be MINIMAL");
    }

//     @ParameterizedTest
//     @EnumSource(PriorSetting.class)
//     void showTypeInfoMinimalOverridesPriorSetting(PriorSetting prior) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Apply the prior setting
//         if (prior == PriorSetting.ALWAYS) {
//             builder.showTypeInfoAlways();
//         } else {
//             builder.showTypeInfoNever();
//         }
//         // Now override with minimal
//         builder.showTypeInfoMinimal();
//         WriteOptions options = builder.build();
//         assertTrue(options.isMinimalShowingType(), "showTypeInfoMinimal() must override prior " + prior + " setting");
//         assertFalse(options.isAlwaysShowingType(), "After overriding, ALWAYS flag must be cleared");
//         assertFalse(options.isNeverShowingType(), "After overriding, NEVER flag must be cleared");
//     }
}