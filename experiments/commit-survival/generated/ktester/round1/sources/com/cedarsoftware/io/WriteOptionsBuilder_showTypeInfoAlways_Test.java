package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_showTypeInfoAlways_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new WriteOptionsBuilder();
    }

    @Test
    void showTypeInfoAlways_setsShowTypeToAlways_andReturnsBuilder() {
        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.showTypeInfoAlways();
        // Assert: the method should be fluent (return the same builder instance)
        assertSame(builder, returned, "showTypeInfoAlways() should return the same builder instance");
        // Build the final WriteOptions and verify the configuration
        WriteOptions options = builder.build();
        // The WriteOptions implementation (DefaultWriteOptions) exposes a public query method
        // isAlwaysShowingType() that reflects the internal showTypeInfo setting.
        assertTrue(options.isAlwaysShowingType(), "After calling showTypeInfoAlways(), the WriteOptions should report always showing type");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_overridesPreviousNeverSetting() {
        // Arrange: set to NEVER first
        builder.showTypeInfoNever();
        // Act: set to ALWAYS
        WriteOptionsBuilder returned = builder.showTypeInfoAlways();
        // Assert fluent return
        assertSame(builder, returned, "Fluent API should return the same builder instance");
        // Verify final state
        WriteOptions options = builder.build();
        assertTrue(options.isAlwaysShowingType(), "ALWAYS should win over previous NEVER");
        assertFalse(options.isNeverShowingType(), "NEVER flag must be cleared");
        assertFalse(options.isMinimalShowingType(), "MINIMAL flag must be cleared");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_overridesPreviousMinimalSetting() {
        // Arrange: set to MINIMAL first
        builder.showTypeInfoMinimal();
        // Act: set to ALWAYS
        WriteOptionsBuilder returned = builder.showTypeInfoAlways();
        // Assert fluent return
        assertSame(builder, returned, "Fluent API should return the same builder instance");
        // Verify final state
        WriteOptions options = builder.build();
        assertTrue(options.isAlwaysShowingType(), "ALWAYS should win over previous MINIMAL");
        assertFalse(options.isNeverShowingType(), "NEVER flag must be false");
        assertFalse(options.isMinimalShowingType(), "MINIMAL flag must be cleared");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_fluentApiChaining_returnsSameInstance() {
        WriteOptionsBuilder firstReference = builder;
        WriteOptionsBuilder secondReference = builder.showTypeInfoAlways();
        assertSame(firstReference, secondReference, "The object returned by showTypeInfoAlways() must be the exact same instance");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_doesNotAffectOtherOptions() {
        // Act
        builder.showTypeInfoAlways();
        WriteOptions options = builder.build();
        // Verify default values of unrelated options
        assertFalse(options.isShortMetaKeys(), "shortMetaKeys default should be false");
        assertFalse(options.isPrettyPrint(), "prettyPrint default should be false");
        assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings default should be false");
        assertFalse(options.isSkipNullFields(), "skipNullFields default should be false");
        assertFalse(options.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays default should be false");
        assertFalse(options.isAllowNanAndInfinity(), "allowNanAndInfinity default should be false");
        assertFalse(options.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly default should be false");
        assertTrue(options.isCloseStream(), "closeStream default should be true");
        assertEquals(1000, options.getLruSize(), "lruSize default should be 1000");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_idempotentCall_returnsSameInstanceEachTime() {
        WriteOptionsBuilder firstCall = builder.showTypeInfoAlways();
        WriteOptionsBuilder secondCall = builder.showTypeInfoAlways();
        assertSame(firstCall, secondCall, "Both calls must return the same builder instance");
        WriteOptions options = builder.build();
        assertTrue(options.isAlwaysShowingType(), "ShowType should be ALWAYS after repeated calls");
        assertFalse(options.isNeverShowingType(), "Never flag must be false");
        assertFalse(options.isMinimalShowingType(), "Minimal flag must be false");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_afterSettingOtherOptions_preservesThoseOptions() {
        // Arrange: set some other options before calling showTypeInfoAlways()
        builder.prettyPrint(true).writeLongsAsStrings(true).shortMetaKeys(// explicitly set to false for clarity
        false);
        // Act
        builder.showTypeInfoAlways();
        WriteOptions options = builder.build();
        // Verify ShowType flag
        assertTrue(options.isAlwaysShowingType(), "ShowType should be ALWAYS");
        // Verify previously set options are retained
        assertTrue(options.isPrettyPrint(), "prettyPrint should remain true");
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings should remain true");
        assertFalse(options.isShortMetaKeys(), "shortMetaKeys should remain false");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_retainsCustomOptions() {
        // Arrange: add a custom option
        builder.addCustomOption("myKey", "myValue");
        // Act
        builder.showTypeInfoAlways();
        WriteOptions options = builder.build();
        // Verify ShowType flag
        assertTrue(options.isAlwaysShowingType(), "ShowType should be ALWAYS");
        // Verify custom option is still present
        assertEquals("myValue", options.getCustomOption("myKey"), "Custom option added before showTypeInfoAlways() must be retained");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_retainsAliasMappings() {
        // Arrange: add an alias for ArrayList
        builder.aliasTypeName(java.util.ArrayList.class, "ArrayList");
        // Act
        builder.showTypeInfoAlways();
        WriteOptions options = builder.build();
        // Verify ShowType flag
        assertTrue(options.isAlwaysShowingType(), "ShowType should be ALWAYS");
        // Verify alias mapping is present
        Map<String, String> aliases = options.aliases();
        assertTrue(aliases.containsKey("java.util.ArrayList"), "Alias map must contain the key for java.util.ArrayList");
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"), "Alias value for java.util.ArrayList must be 'ArrayList'");
    }

    // -------------------------------------------------------------------------
    @Test
    void showTypeInfoAlways_builderReuseAfterBuild_allowsSubsequentChanges() {
        // First configuration: ALWAYS
        builder.showTypeInfoAlways();
        WriteOptions firstOptions = builder.build();
        assertTrue(firstOptions.isAlwaysShowingType(), "First build should have ALWAYS");
        assertFalse(firstOptions.isNeverShowingType(), "First build should not have NEVER");
        // Change configuration: NEVER
        builder.showTypeInfoNever();
        WriteOptions secondOptions = builder.build();
        assertTrue(secondOptions.isNeverShowingType(), "Second build should have NEVER");
        assertFalse(secondOptions.isAlwaysShowingType(), "Second build should not have ALWAYS");
    }
}
