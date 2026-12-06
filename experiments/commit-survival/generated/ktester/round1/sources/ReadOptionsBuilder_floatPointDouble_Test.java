package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_floatPointDouble_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    @Test
    void floatPointDouble_ShouldReturnBuilderItself() {
        // Act
        ReadOptionsBuilder returned = builder.floatPointDouble();
        // Assert
        assertSame(builder, returned, "floatPointDouble() should return the same builder instance for fluent chaining");
    }

    @Test
    void floatPointDouble_ShouldSetDecimalTypeToDouble() {
        // Arrange – switch to a different floating‑point mode first
        // sets decimalType to BIG_DECIMAL
        builder.floatPointBigDecimal();
        // Verify pre‑condition
        ReadOptions before = builder.build();
        assertFalse(before.isFloatingPointDouble(), "Pre‑condition failed: decimal type should not be DOUBLE after calling floatPointBigDecimal()");
        // Act
        builder.floatPointDouble();
        // Assert
        ReadOptions after = builder.build();
        assertTrue(after.isFloatingPointDouble(), "floatPointDouble() must configure the builder so that isFloatingPointDouble() returns true");
        assertFalse(after.isFloatingPointBigDecimal(), "floatPointDouble() must clear the BIG_DECIMAL flag");
        assertFalse(after.isFloatingPointBoth(), "floatPointDouble() must clear the BOTH flag");
    }

    @Test
    void floatPointDouble_ShouldNotAffectIntegerTypeFlags() {
        // Default integer configuration is LONG
        ReadOptions before = builder.build();
        assertTrue(before.isIntegerTypeLong(), "Default integer type should be LONG before any modification");
        assertFalse(before.isIntegerTypeBigInteger(), "Default integer type should not be BIG_INTEGER before any modification");
        assertFalse(before.isIntegerTypeBoth(), "Default integer type should not be BOTH before any modification");
        // Change floating‑point handling to BIG_DECIMAL and then back to DOUBLE
        builder.floatPointBigDecimal().floatPointDouble();
        ReadOptions after = builder.build();
        assertTrue(after.isIntegerTypeLong(), "Changing floating‑point configuration must not alter integer‑type LONG flag");
        assertFalse(after.isIntegerTypeBigInteger(), "Changing floating‑point configuration must not set integer‑type BIG_INTEGER flag");
        assertFalse(after.isIntegerTypeBoth(), "Changing floating‑point configuration must not set integer‑type BOTH flag");
    }

    @Test
    void floatPointDouble_IdempotentBehaviour() {
        // First call
        ReadOptionsBuilder firstReturn = builder.floatPointDouble();
        assertSame(builder, firstReturn, "First call should return the same builder instance");
        // Capture state after first call
        ReadOptions afterFirst = builder.build();
        // Second call – should be a no‑op with respect to state
        ReadOptionsBuilder secondReturn = builder.floatPointDouble();
        assertSame(builder, secondReturn, "Second call should also return the same builder instance");
        ReadOptions afterSecond = builder.build();
        // Verify that the relevant flags are unchanged and still indicate DOUBLE handling
        assertTrue(afterSecond.isFloatingPointDouble(), "After second invocation, isFloatingPointDouble() must still be true");
        assertFalse(afterSecond.isFloatingPointBigDecimal(), "After second invocation, isFloatingPointBigDecimal() must be false");
        assertFalse(afterSecond.isFloatingPointBoth(), "After second invocation, isFloatingPointBoth() must be false");
        // Ensure no other configuration was altered (compare the two ReadOptions objects)
        assertEquals(afterFirst.isIntegerTypeLong(), afterSecond.isIntegerTypeLong(), "Integer‑type LONG flag must remain unchanged");
        assertEquals(afterFirst.isIntegerTypeBigInteger(), afterSecond.isIntegerTypeBigInteger(), "Integer‑type BIG_INTEGER flag must remain unchanged");
        assertEquals(afterFirst.isIntegerTypeBoth(), afterSecond.isIntegerTypeBoth(), "Integer‑type BOTH flag must remain unchanged");
    }

    @Test
    void floatPointDouble_BuildReflectsDecimalType() {
        builder.floatPointDouble();
        ReadOptions built = builder.build();
        // Directly query the helper methods – they delegate to the underlying enum value
        assertTrue(built.isFloatingPointDouble(), "Built ReadOptions must report floating‑point type DOUBLE");
        assertFalse(built.isFloatingPointBigDecimal(), "Built ReadOptions must not report BIG_DECIMAL after floatPointDouble()");
        assertFalse(built.isFloatingPointBoth(), "Built ReadOptions must not report BOTH after floatPointDouble()");
    }

    @Test
    void floatPointDouble_NullOptionsField_ThrowsNullPointerException() throws Exception {
        // Use reflection to corrupt the internal state
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        // now builder.options == null
        optionsField.set(builder, null);
        // The method attempts to dereference the field, which should result in NPE
        assertThrows(NullPointerException.class, builder::floatPointDouble, "Calling floatPointDouble() when internal 'options' is null must throw NullPointerException");
    }

    /**
     * The original test description asks for an {@link IllegalArgumentException} when the
     * {@code options} field is replaced with a mock that throws on field assignment.
     * <p>
     * In pure Java, direct field assignment cannot be intercepted by a mock, therefore
     * reproducing this behaviour would require byte‑code manipulation (e.g. PowerMock) which
     * is outside the scope of this test suite. The test is provided as a placeholder and is
     * disabled with an explanatory comment.
     */
    @Disabled("Requires byte‑code manipulation to intercept direct field writes; not feasible with plain Mockito/JUnit")
    @Test
    void floatPointDouble_MockedOptionsThrowsIllegalArgumentException() {
        // Placeholder – implementation would involve a custom class loader or instrumentation.
    }
}
