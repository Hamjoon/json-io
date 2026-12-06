package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_forceMapOutputAsTwoArrays_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    @Test
    void forceMapOutputAsTwoArrays_true_setsOptionAndReturnsBuilder() {
        // GIVEN
        // (builder is already instantiated in @BeforeEach)
        // WHEN
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(true);
        WriteOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(options.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays(true) should enable the option in the built WriteOptions");
    }

    @Test
    void forceMapOutputAsTwoArrays_false_setsOptionAndReturnsBuilder() {
        // GIVEN
        // (builder is already instantiated in @BeforeEach)
        // WHEN
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(false);
        WriteOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(options.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays(false) should disable the option in the built WriteOptions");
    }

    @Test
    void forceMapOutputAsTwoArrays_overwriteWithDifferentValue() {
        // GIVEN: first set true, then set false
        builder.forceMapOutputAsTwoArrays(true);
        // WHEN
        builder.forceMapOutputAsTwoArrays(false);
        WriteOptions options = builder.build();
        // THEN
        assertFalse(options.isForceMapOutputAsTwoArrays(), "The second call (false) should overwrite the first (true)");
    }

    @Test
    void forceMapOutputAsTwoArrays_trueIdempotent() {
        builder.forceMapOutputAsTwoArrays(true);
        // second call with same value
        builder.forceMapOutputAsTwoArrays(true);
        WriteOptions options = builder.build();
        assertTrue(options.isForceMapOutputAsTwoArrays(), "Calling forceMapOutputAsTwoArrays(true) twice should leave the flag true");
    }

    @Test
    void forceMapOutputAsTwoArrays_falseIdempotent() {
        builder.forceMapOutputAsTwoArrays(false);
        // second call with same value
        builder.forceMapOutputAsTwoArrays(false);
        WriteOptions options = builder.build();
        assertFalse(options.isForceMapOutputAsTwoArrays(), "Calling forceMapOutputAsTwoArrays(false) twice should leave the flag false");
    }

    @Test
    void forceMapOutputAsTwoArrays_withPrettyPrintDoesNotInterfere() {
        // Set another option first
        builder.prettyPrint(true);
        // Then set the map flag
        builder.forceMapOutputAsTwoArrays(true);
        WriteOptions options = builder.build();
        assertTrue(options.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays(true) should be true after setting prettyPrint");
        assertTrue(options.isPrettyPrint(), "prettyPrint(true) should be retained alongside the map flag");
    }

    @Test
    void forceMapOutputAsTwoArrays_persistenceAcrossMultipleBuilds() {
        builder.forceMapOutputAsTwoArrays(true);
        WriteOptions first = builder.build();
        // second build without mutating builder
        WriteOptions second = builder.build();
        assertTrue(first.isForceMapOutputAsTwoArrays(), "First built WriteOptions should have the flag set to true");
        assertTrue(second.isForceMapOutputAsTwoArrays(), "Second built WriteOptions should also have the flag set to true, confirming builder persistence");
    }

    @Test
    void methodChainingAcrossDifferentSetters_returnsSameBuilder() {
        // Chain two different setters
        WriteOptionsBuilder chained = builder.forceMapOutputAsTwoArrays(true).prettyPrint(true);
        // Verify the same instance is returned after each call
        assertSame(builder, chained, "Chaining forceMapOutputAsTwoArrays(...).prettyPrint(...) should return the original builder instance");
        // Verify both options are correctly set
        WriteOptions options = builder.build();
        assertTrue(options.isForceMapOutputAsTwoArrays(), "Flag should be true after chained call");
        assertTrue(options.isPrettyPrint(), "prettyPrint flag should be true after chained call");
    }

    @ParameterizedTest
    @CsvSource({ "true, true", "false, false" })
    void forceMapOutputAsTwoArrays_parameterized(boolean input, boolean expected) {
        // WHEN
        builder.forceMapOutputAsTwoArrays(input);
        WriteOptions options = builder.build();
        // THEN
        assertEquals(expected, options.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays(" + input + ") should result in isForceMapOutputAsTwoArrays()==" + expected);
    }
}