package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_allowNanAndInfinity_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the builder reference is cleared after each test
        builder = null;
    }

    @Test
    void defaultAllowNanAndInfinity_isFalse() {
        WriteOptions opts = builder.build();
        assertFalse(opts.isAllowNanAndInfinity(), "By default, allowNanAndInfinity should be false");
    }

    @Test
    void allowNanAndInfinity_trueIsReflectedInBuiltOptions() {
        WriteOptions opts = builder.allowNanAndInfinity(true).build();
        assertTrue(opts.isAllowNanAndInfinity(), "allowNanAndInfinity(true) should result in true in the built options");
    }

    @Test
    void allowNanAndInfinity_falseIsReflectedInBuiltOptions() {
        WriteOptions opts = builder.allowNanAndInfinity(false).build();
        assertFalse(opts.isAllowNanAndInfinity(), "allowNanAndInfinity(false) should result in false in the built options");
    }

    @Test
    void copyConstructorPreservesAllowNanAndInfinitySetting() {
        // Build an options instance with the flag set to true
        WriteOptions original = new WriteOptionsBuilder().allowNanAndInfinity(true).build();
        // Use the copy‑constructor of the builder (assumes such a ctor exists)
        WriteOptionsBuilder copyBuilder = new WriteOptionsBuilder(original);
        WriteOptions copy = copyBuilder.build();
        assertTrue(copy.isAllowNanAndInfinity(), "The copy constructor should preserve the allowNanAndInfinity setting");
    }

    /**
     * Parameterized test for the two possible boolean values.
     */
    @ParameterizedTest(name = "allowNanAndInfinity({0}) results in isAllowNanAndInfinity() == {0}")
    @CsvSource({ "true", "false" })
    void allowNanAndInfinity_booleanIsReflectedInBuiltOptions(boolean flag) {
        WriteOptions opts = builder.allowNanAndInfinity(flag).build();
        assertEquals(flag, opts.isAllowNanAndInfinity(), "allowNanAndInfinity(" + flag + ") should be reflected in the built options");
    }

    /**
     * Ensure that a later call overwrites an earlier one (toggle scenario).
     */
    @Test
    void allowNanAndInfinity_toggleOverwritesPreviousValue() {
        WriteOptions opts = builder.allowNanAndInfinity(// first set to true
        true).allowNanAndInfinity(// then set to false
        false).build();
        assertFalse(opts.isAllowNanAndInfinity(), "The second call to allowNanAndInfinity(false) should overwrite the earlier true value");
    }

    /**
     * The builder method must return the same instance to allow method chaining.
     */
    @Test
    void allowNanAndInfinity_returnsSameBuilderInstance() {
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame(builder, returned, "allowNanAndInfinity should return 'this' to support fluent API chaining");
    }
}
