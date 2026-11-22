package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_allowNanAndInfinity_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage
        builder = null;
    }

    @Test
    void allowNanAndInfinity_true_isReflectedInBuiltOptions() {
        // GIVEN
        boolean flag = true;
        // WHEN
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(flag);
        WriteOptions built = builder.build();
        // THEN
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance");
        assertTrue(built.isAllowNanAndInfinity(), "When allowNanAndInfinity(true) is called, the built WriteOptions should report true");
    }

    @Test
    void allowNanAndInfinity_false_isReflectedInBuiltOptions() {
        // GIVEN
        // First set true to ensure the flag can be changed
        builder.allowNanAndInfinity(true);
        boolean flag = false;
        // WHEN
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(flag);
        WriteOptions built = builder.build();
        // THEN
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance");
        assertFalse(built.isAllowNanAndInfinity(), "When allowNanAndInfinity(false) is called, the built WriteOptions should report false");
    }

    @Test
    void defaultAllowNanAndInfinity_isFalseWhenNeverSet() {
        // WHEN
        WriteOptions built = builder.build();
        // THEN
        assertFalse(built.isAllowNanAndInfinity(), "The default value of allowNanAndInfinity should be false when the method is never called");
    }

    @ParameterizedTest(name = "allowNanAndInfinity({0}) should be reflected in built options")
    @CsvSource({ "true", "false" })
    void allowNanAndInfinity_parameterized_booleanValues(boolean value) {
        // WHEN
        builder.allowNanAndInfinity(value);
        WriteOptions built = builder.build();
        // THEN
        assertEquals(value, built.isAllowNanAndInfinity(), "Built WriteOptions should reflect the value passed to allowNanAndInfinity");
    }

    @Test
    void multipleCalls_lastCallOverridesPreviousValue() {
        // GIVEN
        builder.allowNanAndInfinity(true);
        // WHEN
        builder.allowNanAndInfinity(false);
        WriteOptions built = builder.build();
        // THEN
        assertFalse(built.isAllowNanAndInfinity(), "The last call to allowNanAndInfinity should win, resulting in false");
    }

    @Test
    void multipleCalls_sameValue_isIdempotent() {
        // GIVEN
        builder.allowNanAndInfinity(true);
        // WHEN
        builder.allowNanAndInfinity(true);
        WriteOptions built = builder.build();
        // THEN
        assertTrue(built.isAllowNanAndInfinity(), "Repeated calls with the same value should leave the flag unchanged (true)");
    }

    @Test
    void allowNanAndInfinity_trueDoesNotAffectOtherDefaultFlags() {
        // WHEN
        builder.allowNanAndInfinity(true);
        WriteOptions built = builder.build();
        // THEN – verify every other boolean flag stays at its documented default
        assertAll("other flags remain default", () -> assertTrue(built.isAllowNanAndInfinity(), "allowNanAndInfinity should be true"), () -> assertFalse(built.isPrettyPrint(), "prettyPrint default is false"), () -> assertFalse(built.isWriteLongsAsStrings(), "writeLongsAsStrings default is false"), () -> assertFalse(built.isSkipNullFields(), "skipNullFields default is false"), () -> assertFalse(built.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays default is false"), () -> assertFalse(built.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly default is false"), () -> assertTrue(built.isEnumSetWrittenOldWay(), "enumSetWrittenOldWay default is true"), () -> assertTrue(built.isCloseStream(), "closeStream default is true"));
    }

    @Test
    void allowNanAndInfinity_trueFollowedByPrettyPrint_trueBothPersist() {
        // WHEN
        builder.allowNanAndInfinity(true).prettyPrint(// fluent chaining
        true);
        WriteOptions built = builder.build();
        // THEN
        assertAll("combined flags", () -> assertTrue(built.isAllowNanAndInfinity(), "allowNanAndInfinity should stay true"), () -> assertTrue(built.isPrettyPrint(), "prettyPrint should be true after chaining"));
    }

    @Test
    void allowNanAndInfinity_autoboxedBoolean_isUnboxedCorrectly() {
        // GIVEN
        Boolean boxed = Boolean.TRUE;
        // WHEN
        // autounboxing
        builder.allowNanAndInfinity(boxed);
        WriteOptions built = builder.build();
        // THEN
        assertTrue(built.isAllowNanAndInfinity(), "A boxed Boolean.TRUE should be unboxed and set the flag to true");
    }
}