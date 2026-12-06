package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_showTypeInfoAlways_Test {

    // above already cover all scenarios required by the JSON specification.
    private static Stream<Arguments> dummyProvider() {
        // placeholder – not used
        return Stream.empty();
    }

    @Test
    void showTypeInfoAlways_setsAlwaysShowingType() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Act
        WriteOptionsBuilder returned = builder.showTypeInfoAlways();
        WriteOptions options = builder.build();
        // Assert
        assertSame(builder, returned, "showTypeInfoAlways() should return the same builder instance for fluent chaining");
        assertTrue(options.isAlwaysShowingType(), "After calling showTypeInfoAlways() the WriteOptions must report ALWAYS showing type");
        // Additional sanity checks – the other modes must be false
        assertFalse(options.isNeverShowingType(), "Never showing type should be false when ALWAYS is selected");
        assertFalse(options.isMinimalShowingType(), "Minimal showing type should be false when ALWAYS is selected");
    }

    @Test
    @DisplayName("A newly created WriteOptionsBuilder has ShowType = MINIMAL")
    void defaultShowTypeBehavior() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Act
        WriteOptions options = builder.build();
        // Assert – the default must be MINIMAL, i.e. ALWAYS and NEVER are false
        assertFalse(options.isAlwaysShowingType(), "Default ShowType should NOT be ALWAYS");
        assertTrue(options.isMinimalShowingType(), "Default ShowType should be MINIMAL");
        assertFalse(options.isNeverShowingType(), "Default ShowType should NOT be NEVER");
    }

    @Test
    @DisplayName("showTypeInfoNever() followed by showTypeInfoAlways() results in ALWAYS")
    void chainingNeverThenAlways_resultsInAlways() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.// set to NEVER first
        showTypeInfoNever().// override with ALWAYS
        showTypeInfoAlways().build();
        assertTrue(options.isAlwaysShowingType(), "Final ShowType must be ALWAYS after chaining never → always");
        assertFalse(options.isNeverShowingType(), "Never flag must be cleared after overriding with ALWAYS");
        assertFalse(options.isMinimalShowingType(), "Minimal flag must be cleared after overriding with ALWAYS");
    }

    @Test
    @DisplayName("Calling showTypeInfoAlways() multiple times keeps ShowType as ALWAYS")
    void multipleAlwaysCalls_staysAlways() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.showTypeInfoAlways().showTypeInfoAlways().build();
        assertTrue(options.isAlwaysShowingType(), "ShowType should remain ALWAYS after multiple calls to showTypeInfoAlways()");
    }

    @Test
    @DisplayName("showTypeInfoMinimal() then showTypeInfoAlways() results in ALWAYS")
    void minimalThenAlways_overridesToAlways() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.// set to MINIMAL explicitly
        showTypeInfoMinimal().// override
        showTypeInfoAlways().build();
        assertTrue(options.isAlwaysShowingType(), "ALWAYS must win over a previous MINIMAL setting");
        assertFalse(options.isMinimalShowingType(), "Minimal flag must be cleared after overriding with ALWAYS");
        assertFalse(options.isNeverShowingType(), "Never flag must remain false when overriding MINIMAL with ALWAYS");
    }

    @Test
    @DisplayName("showTypeInfoNever() then showTypeInfoAlways() results in ALWAYS")
    void neverThenAlways_overridesToAlways() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.// set to NEVER first
        showTypeInfoNever().// override
        showTypeInfoAlways().build();
        assertTrue(options.isAlwaysShowingType(), "ALWAYS must win over a previous NEVER setting");
        assertFalse(options.isNeverShowingType(), "Never flag must be cleared after overriding with ALWAYS");
        assertFalse(options.isMinimalShowingType(), "Minimal flag must remain false when overriding NEVER with ALWAYS");
    }
}