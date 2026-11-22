package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeEnumSetOldWay_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for true / false values
     * ------------------------------------------------------------- */
    private static Stream<Boolean> booleanValues() {
        return Stream.of(Boolean.TRUE, Boolean.FALSE);
    }

    @Test
    void writeEnumSetOldWay_true_setsOptionAndReturnsBuilder() {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumSetOldWay(true);
        WriteOptions built = builder.build();
        // Assert that the builder is returned (method chaining)
        assertSame(builder, returned, "writeEnumSetOldWay should return the same builder instance");
        // The built options should reflect the change
        WriteOptionsBuilder.DefaultWriteOptions opts = (WriteOptionsBuilder.DefaultWriteOptions) built;
        assertTrue(opts.isEnumSetWrittenOldWay(), "EnumSet should be written the old way when true is passed");
    }

    @Test
    void writeEnumSetOldWay_false_setsOptionAndReturnsBuilder() {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumSetOldWay(false);
        WriteOptions built = builder.build();
        // Assert chaining
        assertSame(builder, returned, "writeEnumSetOldWay should return the same builder instance");
        // Verify the option is now false
        WriteOptionsBuilder.DefaultWriteOptions opts = (WriteOptionsBuilder.DefaultWriteOptions) built;
        assertFalse(opts.isEnumSetWrittenOldWay(), "EnumSet should not be written the old way when false is passed");
    }

    /* -------------------------------------------------------------
     *  Default value test
     * ------------------------------------------------------------- */
    @Test
    void defaultEnumSetWrittenOldWay_isTrue() {
        // No call to writeEnumSetOldWay – we just build the options.
        WriteOptions built = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions opts = (WriteOptionsBuilder.DefaultWriteOptions) built;
        assertTrue(opts.isEnumSetWrittenOldWay(), "The default value of enumSetWrittenOldWay should be true");
    }

    @ParameterizedTest
    @MethodSource("booleanValues")
    void writeEnumSetOldWay_setsOptionAndReturnsBuilder(boolean value) {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumSetOldWay(value);
        WriteOptions built = builder.build();
        // Assert chaining – the same instance must be returned
        assertSame(builder, returned, "writeEnumSetOldWay should return the same builder instance for fluent API");
        // Verify the built options reflect the supplied value
        WriteOptionsBuilder.DefaultWriteOptions opts = (WriteOptionsBuilder.DefaultWriteOptions) built;
        assertEquals(value, opts.isEnumSetWrittenOldWay(), "EnumSetWrittenOldWay flag should match the value passed to writeEnumSetOldWay");
    }

    /* -------------------------------------------------------------
     *  Chaining test – the last call wins
     * ------------------------------------------------------------- */
    @Test
    void writeEnumSetOldWay_chainingLastCallWins() {
        // Chain two calls with different values
        WriteOptionsBuilder chained = builder.writeEnumSetOldWay(false).writeEnumSetOldWay(true);
        WriteOptions built = chained.build();
        WriteOptionsBuilder.DefaultWriteOptions opts = (WriteOptionsBuilder.DefaultWriteOptions) built;
        assertTrue(opts.isEnumSetWrittenOldWay(), "After chaining false then true, the final flag should be true");
    }

    /* -------------------------------------------------------------
     *  Idempotence tests – calling the method repeatedly with the same value
     * ------------------------------------------------------------- */
    @Test
    void writeEnumSetOldWay_idempotentWhenTrue() {
        // Call the method twice with the same value
        WriteOptionsBuilder first = builder.writeEnumSetOldWay(true);
        WriteOptionsBuilder second = first.writeEnumSetOldWay(true);
        // Both calls should return the same builder instance
        assertSame(first, second, "Repeated calls with the same value should return the same builder instance");
        WriteOptions built = second.build();
        WriteOptionsBuilder.DefaultWriteOptions opts = (WriteOptionsBuilder.DefaultWriteOptions) built;
        assertTrue(opts.isEnumSetWrittenOldWay(), "Flag should remain true after idempotent calls with true");
    }

    @Test
    void writeEnumSetOldWay_idempotentWhenFalse() {
        // Call the method twice with the same value
        WriteOptionsBuilder first = builder.writeEnumSetOldWay(false);
        WriteOptionsBuilder second = first.writeEnumSetOldWay(false);
        // Both calls should return the same builder instance
        assertSame(first, second, "Repeated calls with the same value should return the same builder instance");
        WriteOptions built = second.build();
        WriteOptionsBuilder.DefaultWriteOptions opts = (WriteOptionsBuilder.DefaultWriteOptions) built;
        assertFalse(opts.isEnumSetWrittenOldWay(), "Flag should remain false after idempotent calls with false");
    }

    /* -------------------------------------------------------------
     *  Exception test – internal options field set to null via reflection
     * ------------------------------------------------------------- */
    @Test
    void writeEnumSetOldWay_whenInternalOptionsIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to nullify the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        // now builder.options == null
        optionsField.set(builder, null);
        // Expect a NullPointerException when the method tries to assign to a null reference
        assertThrows(NullPointerException.class, () -> builder.writeEnumSetOldWay(false), "Calling writeEnumSetOldWay when internal options is null should throw NullPointerException");
    }
}