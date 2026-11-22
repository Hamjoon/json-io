package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_showTypeInfoNever_Test {

    @Test
    void showTypeInfoNeverReturnsBuilderItself() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.showTypeInfoNever();
        assertSame(builder, returned, "showTypeInfoNever should return the same builder instance for chaining");
    }

    @Test
    void showTypeInfoNeverSetsNeverShowingType() {
        // Build options with the method under test
        WriteOptions options = new WriteOptionsBuilder().showTypeInfoNever().build();
        // The concrete implementation is package‑private, but the test resides in the same package,
        // so we can safely cast to access the public query methods.
        WriteOptionsBuilder.DefaultWriteOptions concrete = (WriteOptionsBuilder.DefaultWriteOptions) options;
        assertTrue(concrete.isNeverShowingType(), "After calling showTypeInfoNever() the WriteOptions should report isNeverShowingType() == true");
        assertFalse(concrete.isAlwaysShowingType(), "After calling showTypeInfoNever() the WriteOptions should not report isAlwaysShowingType()");
        assertFalse(concrete.isMinimalShowingType(), "After calling showTypeInfoNever() the WriteOptions should not report isMinimalShowingType()");
    }

    @Test
    void showTypeInfoNeverOverridesPreviousShowTypeSetting() {
        // First set a different mode, then override with NEVER
        WriteOptionsBuilder builder = new WriteOptionsBuilder().// set to ALWAYS first
        showTypeInfoAlways();
        // Verify the intermediate state
        WriteOptionsBuilder.DefaultWriteOptions before = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(before.isAlwaysShowingType(), "Initial state should be ALWAYS");
        // Now override
        WriteOptions options = builder.showTypeInfoNever().build();
        WriteOptionsBuilder.DefaultWriteOptions after = (WriteOptionsBuilder.DefaultWriteOptions) options;
        assertTrue(after.isNeverShowingType(), "After overriding, isNeverShowingType() should be true");
        assertFalse(after.isAlwaysShowingType(), "After overriding, isAlwaysShowingType() should be false");
        assertFalse(after.isMinimalShowingType(), "After overriding, isMinimalShowingType() should be false");
    }

    @Test
    void defaultShowTypeIsMinimal_beforeCallingShowTypeInfoNever() {
        // The builder creates a DefaultWriteOptions with ShowType.MINIMAL by default.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder.DefaultWriteOptions defaults = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(defaults.isMinimalShowingType(), "Default ShowType should be MINIMAL before any explicit call");
        assertFalse(defaults.isNeverShowingType(), "Default isNeverShowingType() should be false");
        assertFalse(defaults.isAlwaysShowingType(), "Default isAlwaysShowingType() should be false");
    }

    @Test
    void showTypeInfoNeverOverridesPreviousShowTypeAlways() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().// set to ALWAYS first
        showTypeInfoAlways();
        // Verify intermediate state
        WriteOptionsBuilder.DefaultWriteOptions before = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(before.isAlwaysShowingType(), "Initial state should be ALWAYS");
        // Override with NEVER
        WriteOptions options = builder.showTypeInfoNever().build();
        WriteOptionsBuilder.DefaultWriteOptions after = (WriteOptionsBuilder.DefaultWriteOptions) options;
        assertTrue(after.isNeverShowingType(), "After overriding, isNeverShowingType() should be true");
        assertFalse(after.isAlwaysShowingType(), "After overriding, isAlwaysShowingType() should be false");
        assertFalse(after.isMinimalShowingType(), "After overriding, isMinimalShowingType() should be false");
    }

    @Test
    void showTypeInfoNeverOverridesPreviousShowTypeMinimal() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().// explicitly set to MINIMAL (default)
        showTypeInfoMinimal();
        // Verify intermediate state
        WriteOptionsBuilder.DefaultWriteOptions before = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(before.isMinimalShowingType(), "Initial state should be MINIMAL");
        // Override with NEVER
        WriteOptions options = builder.showTypeInfoNever().build();
        WriteOptionsBuilder.DefaultWriteOptions after = (WriteOptionsBuilder.DefaultWriteOptions) options;
        assertTrue(after.isNeverShowingType(), "After overriding, isNeverShowingType() should be true");
        assertFalse(after.isMinimalShowingType(), "After overriding, isMinimalShowingType() should be false");
        assertFalse(after.isAlwaysShowingType(), "After overriding, isAlwaysShowingType() should be false");
    }

    @Test
    void showTypeInfoNeverDoesNotAffectPrettyPrintOption() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(// set an unrelated option first
        true).showTypeInfoNever();
        WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(options.isPrettyPrint(), "prettyPrint should remain true after calling showTypeInfoNever()");
        assertTrue(options.isNeverShowingType(), "ShowType should be set to NEVER");
    }

    @Test
    void showTypeInfoNeverDoesNotAffectWriteLongsAsStringsOption() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().writeLongsAsStrings(// unrelated option
        true).showTypeInfoNever();
        WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings should remain true after calling showTypeInfoNever()");
        assertTrue(options.isNeverShowingType(), "ShowType should be set to NEVER");
    }

    @Test
    void showTypeInfoNeverPreservesCustomOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("myKey", 123).showTypeInfoNever();
        WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertEquals(123, options.getCustomOption("myKey"), "Custom option added before showTypeInfoNever() must be retained");
        assertTrue(options.isNeverShowingType(), "ShowType should be set to NEVER");
    }

    @Test
    void showTypeInfoNeverIsIdempotentWhenCalledTwice() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoNever().// second call should have no side‑effects
        showTypeInfoNever();
        WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(options.isNeverShowingType(), "After two calls, isNeverShowingType() must still be true");
        assertFalse(options.isAlwaysShowingType(), "After two calls, isAlwaysShowingType() must be false");
        assertFalse(options.isMinimalShowingType(), "After two calls, isMinimalShowingType() must be false");
    }

    @Test
    void complexOptionSequencePreservesAllSettings() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true).addCustomOption("a", "b").showTypeInfoNever().writeLongsAsStrings(true);
        WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(options.isPrettyPrint(), "prettyPrint should be true after the sequence");
        assertEquals("b", options.getCustomOption("a"), "custom option \"a\" should retain its value");
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings should be true after the sequence");
        assertTrue(options.isNeverShowingType(), "ShowType should be NEVER after the sequence");
    }

    @Test
    void builderReuseAfterBuildCapturesStateAtEachBuild() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoNever();
        // First build – should capture NEVER
        WriteOptions first = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions firstConcrete = (WriteOptionsBuilder.DefaultWriteOptions) first;
        assertTrue(firstConcrete.isNeverShowingType(), "First built instance must have NEVER ShowType");
        // Change builder state and build again
        builder.showTypeInfoAlways();
        WriteOptions second = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions secondConcrete = (WriteOptionsBuilder.DefaultWriteOptions) second;
        assertTrue(secondConcrete.isAlwaysShowingType(), "Second built instance must have ALWAYS ShowType");
        // Verify first instance is unchanged
        assertTrue(firstConcrete.isNeverShowingType(), "First instance must remain NEVER after builder is modified");
    }

    @Test
    void showTypeInfoNeverThrowsNPEWhenInternalOptionsIsNull() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Use reflection to null out the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // Expect a NullPointerException when the method tries to dereference 'options'
        assertThrows(NullPointerException.class, builder::showTypeInfoNever, "Calling showTypeInfoNever() with a null internal options field should throw NPE");
    }

    @Test
    void otherSettersWorkAfterShowTypeInfoNever() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().showTypeInfoNever().prettyPrint(true).writeLongsAsStrings(false);
        WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(options.isNeverShowingType(), "ShowType should be NEVER");
        assertTrue(options.isPrettyPrint(), "prettyPrint should be true");
        assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings should be false");
    }
}
