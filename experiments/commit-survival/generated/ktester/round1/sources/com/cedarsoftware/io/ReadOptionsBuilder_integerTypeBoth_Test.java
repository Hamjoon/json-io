package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeBoth_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    @Test
    void integerTypeBoth_setsIntegerTypeToBoth() {
        // GIVEN – a new ReadOptionsBuilder (already created in @BeforeEach)
        // WHEN – the integerTypeBoth() method is invoked
        builder.integerTypeBoth();
        // THEN – the built ReadOptions should report that the integer type is BOTH
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "ReadOptions should indicate integer type BOTH after calling integerTypeBoth()");
        // Also verify that the other integer type checks are false
        assertFalse(readOptions.isIntegerTypeLong(), "ReadOptions should not report integer type LONG when BOTH is selected");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "ReadOptions should not report integer type BIG_INTEGER when BOTH is selected");
    }

    /**
     * Verify the default integer handling mode of a newly created builder.
     * Expected: LONG is the default, BOTH and BIG_INTEGER are false.
     */
    @Test
    void defaultIntegerType_isLong() {
        // GIVEN – a fresh builder (created in @BeforeEach)
        // WHEN – we build the options without touching integer‑type configuration
        ReadOptions readOptions = builder.build();
        // THEN – default is LONG
        assertTrue(readOptions.isIntegerTypeLong(), "Default integer type should be LONG");
        assertFalse(readOptions.isIntegerTypeBoth(), "Default integer type should not be BOTH");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Default integer type should not be BIG_INTEGER");
    }

    /**
     * Calling {@code integerTypeBoth()} should set the integer handling mode to BOTH
     * and return the same builder instance for fluent chaining.
     */
    @Test
    void integerTypeBoth_setsIntegerTypeToBoth_andReturnsSameBuilder() {
        // GIVEN – a fresh builder
        // WHEN – invoke integerTypeBoth()
        ReadOptionsBuilder returned = builder.integerTypeBoth();
        // THEN – the method returns the same builder (fluent API)
        assertSame(builder, returned, "integerTypeBoth() should return the same builder instance for chaining");
        // AND – the built options report BOTH and not LONG or BIG_INTEGER
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "ReadOptions should indicate integer type BOTH after calling integerTypeBoth()");
        assertFalse(readOptions.isIntegerTypeLong(), "ReadOptions should not report integer type LONG when BOTH is selected");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "ReadOptions should not report integer type BIG_INTEGER when BOTH is selected");
    }

    /**
     * Verify that the builder remains mutable: after {@code integerTypeBoth()}
     * a subsequent call to {@code integerTypeLong()} resets the mode back to LONG.
     */
    @Test
    void integerTypeBoth_then_integerTypeLong_resetsToLong() {
        // GIVEN – a builder that has been set to BOTH
        builder.integerTypeBoth();
        // WHEN – chain a call to integerTypeLong()
        ReadOptionsBuilder returned = builder.integerTypeLong();
        // THEN – the same builder instance is returned
        assertSame(builder, returned, "integerTypeLong() should also return the same builder instance for chaining");
        // AND – the resulting options reflect LONG and not BOTH
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeLong(), "After chaining integerTypeLong(), integer type should be LONG");
        assertFalse(readOptions.isIntegerTypeBoth(), "After chaining integerTypeLong(), integer type should not be BOTH");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "After chaining integerTypeLong(), integer type should not be BIG_INTEGER");
    }

    /**
     * Calling {@code integerTypeBoth()} multiple times must be idempotent:
     * the builder instance stays the same and the integer handling mode stays BOTH.
     */
    @Test
    void integerTypeBoth_idempotent_whenCalledTwice() {
        // GIVEN – first call
        builder.integerTypeBoth();
        // WHEN – second call
        ReadOptionsBuilder returned = builder.integerTypeBoth();
        // THEN – same instance and mode unchanged
        assertSame(builder, returned, "Second call to integerTypeBoth() should return the same builder instance");
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "Integer type should remain BOTH after calling integerTypeBoth() twice");
        assertFalse(readOptions.isIntegerTypeLong(), "Integer type LONG should remain false after repeated integerTypeBoth() calls");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Integer type BIG_INTEGER should remain false after repeated integerTypeBoth() calls");
    }
}