package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeLong_Test {

    /**
     * Verify that {@code integerTypeLong()} sets the integer handling mode to {@code LONG}
     * and returns the same builder instance for method‑chaining.
     */
    @Test
    void integerTypeLong_setsLongAndReturnsBuilder() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder returned = builder.integerTypeLong();
        ReadOptions readOptions = returned.build();
        // THEN
        // the builder should be the same instance (fluent API)
        assertSame(builder, returned, "integerTypeLong() should return the same builder instance");
        // the built ReadOptions must report that integer type is LONG
        assertTrue(readOptions.isIntegerTypeLong(), "ReadOptions built after integerTypeLong() should report integer type LONG");
        // ensure the other integer‑type predicates are false
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Integer type should not be BIG_INTEGER after calling integerTypeLong()");
        assertFalse(readOptions.isIntegerTypeBoth(), "Integer type should not be BOTH after calling integerTypeLong()");
    }

    /**
     * When the builder was previously configured for BIG_INTEGER,
     * calling {@code integerTypeLong()} must override the setting.
     */
    @Test
    void integerTypeLong_overridesBigIntegerSetting() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// set to BIG_INTEGER first
        integerTypeBigInteger();
        // WHEN
        // override
        builder.integerTypeLong();
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isIntegerTypeLong(), "integerTypeLong() should set integer type to LONG");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Previous BIG_INTEGER setting must be cleared");
        assertFalse(readOptions.isIntegerTypeBoth(), "Previous BOTH setting must be cleared");
    }

    /**
     * When the builder was previously configured for BOTH,
     * calling {@code integerTypeLong()} must override the setting.
     */
    @Test
    void integerTypeLong_overridesBothSetting() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// set to BOTH first
        integerTypeBoth();
        // WHEN
        // override
        builder.integerTypeLong();
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isIntegerTypeLong(), "integerTypeLong() should set integer type to LONG");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Previous BIG_INTEGER setting must be cleared");
        assertFalse(readOptions.isIntegerTypeBoth(), "Previous BOTH setting must be cleared");
    }

    /**
     * Repeated calls to {@code integerTypeLong()} must be idempotent
     * and leave the integer type as LONG.
     */
    @Test
    void integerTypeLong_multipleCallsRemainLong() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.integerTypeLong().integerTypeLong().// three successive calls
        integerTypeLong();
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isIntegerTypeLong(), "After multiple calls integerTypeLong() the integer type must stay LONG");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Integer type should not become BIG_INTEGER after multiple calls");
        assertFalse(readOptions.isIntegerTypeBoth(), "Integer type should not become BOTH after multiple calls");
    }

    /**
     * Verify that {@code integerTypeLong()} does not affect the return‑type
     * configuration. The default is Java objects.
     */
    @Test
    void integerTypeLong_doesNotChangeReturnType_default() {
        // GIVEN
        // default returns Java objects
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.integerTypeLong();
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isReturningJavaObjects(), "Default return type (Java objects) must stay true");
        assertFalse(readOptions.isReturningJsonObjects(), "Default return type (JSON objects) must stay false");
    }

    /**
     * Verify that {@code integerTypeLong()} does not change the return‑type
     * after it has been switched to native JSON objects.
     */
    @Test
    void integerTypeLong_doesNotChangeReturnType_afterSwitchToJsonObjects() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// change return type to JSON objects
        returnAsNativeJsonObjects();
        // WHEN
        builder.integerTypeLong();
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isReturningJsonObjects(), "Return type should remain JSON objects after integerTypeLong()");
        assertFalse(readOptions.isReturningJavaObjects(), "Return type should not be Java objects after integerTypeLong() when JSON objects were selected");
    }

    /**
     * Verify that a custom option added before calling {@code integerTypeLong()}
     * remains unchanged.
     */
    @Test
    void integerTypeLong_preservesCustomOption() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("foo", "bar");
        // WHEN
        builder.integerTypeLong();
        ReadOptions readOptions = builder.build();
        // THEN
        assertEquals("bar", readOptions.getCustomOption("foo"), "Custom option 'foo' should retain its value after integerTypeLong()");
        assertTrue(readOptions.isIntegerTypeLong(), "Integer type must be LONG after integerTypeLong()");
    }

    /**
     * Verify that {@code lruSize} and {@code maxDepth} settings are not altered
     * by {@code integerTypeLong()}.
     */
    @Test
    void integerTypeLong_preservesLruSizeAndMaxDepth() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().lruSize(2000).maxDepth(500);
        // WHEN
        builder.integerTypeLong();
        ReadOptions readOptions = builder.build();
        // THEN
        assertEquals(2000, readOptions.getLruSize(), "lruSize should remain 2000 after integerTypeLong()");
        assertEquals(500, readOptions.getMaxDepth(), "maxDepth should remain 500 after integerTypeLong()");
        assertTrue(readOptions.isIntegerTypeLong(), "Integer type must be LONG after integerTypeLong()");
    }
}
