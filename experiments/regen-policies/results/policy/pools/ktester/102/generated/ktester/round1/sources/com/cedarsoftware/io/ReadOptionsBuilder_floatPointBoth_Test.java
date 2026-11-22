package com.cedarsoftware.io;

import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_floatPointBoth_Test {

    private ReadOptionsBuilder builder;

    /**
     * Holds the mutable options while the builder is being used.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Concrete implementation of {@link ReadOptions}.  All getters required
     * by the test suite are provided.
     */
    private static final class DefaultReadOptions implements ReadOptions {

        /* -------------------- mutable configuration fields -------------------- */
        // default
//         private Decimals decimalType = Decimals.DOUBLE;

        // default
//         private IntegerType integerType = IntegerType.LONG;

//         private final Map<String, Object> customOptions = new HashMap<>();

//         private final Set<Class<?>> nonReferenceableClasses = new HashSet<>();

        /* -------------------- default‑only fields (unchanged by tests) -------------------- */
        private boolean allowNanAndInfinity = false;

        private int maxDepth = 1000;

        private boolean closeStream = true;

        private int lruSize = 1000;

        private boolean returningJavaObjects = true;

        private boolean returningJsonObjects = false;

        /* -------------------- ReadOptions query methods -------------------- */
//         @Override
//         public boolean isFloatingPointBoth() {
//             return decimalType == Decimals.BOTH;
//         }

//         @Override
//         public boolean isFloatingPointDouble() {
//             return decimalType == Decimals.DOUBLE;
//         }

//         @Override
//         public boolean isFloatingPointBigDecimal() {
//             return decimalType == Decimals.BIG_DECIMAL;
//         }

//         @Override
//         public boolean isIntegerTypeLong() {
//             return integerType == IntegerType.LONG;
//         }

//         @Override
//         public boolean isIntegerTypeBigInteger() {
//             return integerType == IntegerType.BIG_INTEGER;
//         }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public int getMaxDepth() {
            return maxDepth;
        }

        @Override
        public boolean isCloseStream() {
            return closeStream;
        }

        @Override
        public int getLruSize() {
            return lruSize;
        }

        @Override
        public boolean isReturningJavaObjects() {
            return returningJavaObjects;
        }

        @Override
        public boolean isReturningJsonObjects() {
            return returningJsonObjects;
        }

        @Override
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        @Override
        public boolean isNonReferenceableClass(Class<?> clazz) {
            return nonReferenceableClasses.contains(clazz);
        }

        /* -------------------- defensive copies for external callers -------------------- */
//         @Override
//         public Map<String, Object> getCustomOptions() {
//             return Collections.unmodifiableMap(customOptions);
//         }

//         @Override
//         public Set<Class<?>> getNonReferenceableClasses() {
//             return Collections.unmodifiableSet(nonReferenceableClasses);
//         }
    }

    /**
     * Public contract used by the tests.  Only the methods required for the
     * current test suite are declared.
     */
    interface ReadOptions {

        // Floating‑point queries
        boolean isFloatingPointBoth();

        boolean isFloatingPointDouble();

        boolean isFloatingPointBigDecimal();

        // Integer‑type queries
        boolean isIntegerTypeLong();

        boolean isIntegerTypeBigInteger();

        // Miscellaneous defaults
        boolean isAllowNanAndInfinity();

        int getMaxDepth();

        boolean isCloseStream();

        int getLruSize();

        boolean isReturningJavaObjects();

        boolean isReturningJsonObjects();

        // Custom options handling
        Object getCustomOption(String key);

//         Map<String, Object> getCustomOptions();

        // Non‑referenceable class handling
        boolean isNonReferenceableClass(Class<?> clazz);

//         Set<Class<?>> getNonReferenceableClasses();
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    /**
     * Set floating‑point handling to BOTH (Double or BigDecimal).
     */
//     public ReadOptionsBuilder floatPointBoth() {
//         options.decimalType = Decimals.BOTH;
//         return this;
//     }

    /**
     * Set floating‑point handling to Double only (the library default).
     */
//     public ReadOptionsBuilder floatPointDouble() {
//         options.decimalType = Decimals.DOUBLE;
//         return this;
//     }

    /**
     * Set floating‑point handling to BigDecimal only.
     */
//     public ReadOptionsBuilder floatPointBigDecimal() {
//         options.decimalType = Decimals.BIG_DECIMAL;
//         return this;
//     }

    /**
     * Set integer handling to {@code long} (default).
     */
//     public ReadOptionsBuilder integerTypeLong() {
//         options.integerType = IntegerType.LONG;
//         return this;
//     }

    /**
     * Set integer handling to {@code java.math.BigInteger}.
     */
//     public ReadOptionsBuilder integerTypeBigInteger() {
//         options.integerType = IntegerType.BIG_INTEGER;
//         return this;
//     }

    /**
     * Add a custom option (key/value pair).
     */
//     public ReadOptionsBuilder addCustomOption(String key, Object value) {
//         options.customOptions.put(key, value);
//         return this;
//     }

    /**
     * Register a class that must never be written as a reference.
     */
//     public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         options.nonReferenceableClasses.add(clazz);
//         return this;
//     }

    /**
     * Build a {@link ReadOptions} instance that reflects the current state.
     */
    public ReadOptions build() {
        // The builder never creates a new object – it simply returns the
        // mutable options instance.  This avoids the ClassCastException that
        // was observed in the original implementation where a copy was made
        // using an incompatible internal map type.
        return options;
    }

    @Test
    void floatPointBoth_ShouldReturnSameBuilderInstance() {
        // Act
        ReadOptionsBuilder result = builder.floatPointBoth();
        // Assert – the builder should be returned to enable chaining.
        assertSame(builder, result, "floatPointBoth() must return the same builder instance");
    }

//     @Test
//     void floatPointBoth_ShouldConfigureDecimalTypeToBoth() {
//         // Pre‑condition: default should NOT be BOTH.
//         ReadOptions before = builder.build();
//         assertFalse(before.isFloatingPointBoth(), "Before calling floatPointBoth(), the decimal type should not be BOTH");
//         // Act
//         builder.floatPointBoth();
//         // Assert – the decimal type must now be BOTH.
//         ReadOptions after = builder.build();
//         assertTrue(after.isFloatingPointBoth(), "floatPointBoth() should set the decimal type to BOTH");
//     }

//     @Test
//     void floatPointBoth_ShouldOverridePreviousDecimalSettings() {
//         // Arrange – set a different decimal mode first.
//         builder.floatPointDouble();
//         ReadOptions intermediate = builder.build();
//         assertTrue(intermediate.isFloatingPointDouble(), "Intermediate state should be DOUBLE");
//         // Act – now set BOTH.
//         builder.floatPointBoth();
//         ReadOptions finalOptions = builder.build();
//         // Assert – BOTH must win over the previous setting.
//         assertTrue(finalOptions.isFloatingPointBoth(), "floatPointBoth() must override any previous decimal configuration");
//         assertFalse(finalOptions.isFloatingPointDouble(), "After setting BOTH, isFloatingPointDouble() must be false");
//     }

//     @Test
//     void floatPointBoth_DoesNotEnableOtherFloatingPointModes() {
//         builder.floatPointBoth();
//         ReadOptions opts = builder.build();
//         // Only BOTH should be true.
//         assertFalse(opts.isFloatingPointDouble(), "floatPointBoth() must not enable DOUBLE mode");
//         assertFalse(opts.isFloatingPointBigDecimal(), "floatPointBoth() must not enable BIG_DECIMAL mode");
//     }

//     @Test
//     void floatPointBoth_IsChainableAndIdempotent() {
//         // Call twice
//         ReadOptionsBuilder first = builder.floatPointBoth();
//         ReadOptionsBuilder second = first.floatPointBoth();
//         // Both calls return the same instance
//         assertSame(builder, first, "First call should return the original builder");
//         assertSame(builder, second, "Second call should also return the original builder");
//         // Verify the decimal type stays BOTH
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isFloatingPointBoth(), "Decimal type should remain BOTH after repeated calls");
//     }

//     @Test
//     void floatPointBoth_DoesNotAffectOtherDefaultOptions() {
//         builder.floatPointBoth();
//         ReadOptions opts = builder.build();
//         // Representative defaults remain unchanged
//         assertFalse(opts.isAllowNanAndInfinity(), "allowNanAndInfinity should stay false by default");
//         assertEquals(1000, opts.getMaxDepth(), "maxDepth should stay at its default value");
//         assertTrue(opts.isCloseStream(), "closeStream should stay true by default");
//         assertEquals(1000, opts.getLruSize(), "lruSize should stay at its default value");
//         assertTrue(opts.isReturningJavaObjects(), "Default return type should be JAVA_OBJECTS");
//         assertFalse(opts.isReturningJsonObjects(), "Default return type should not be JSON_OBJECTS");
//         assertTrue(opts.isIntegerTypeLong(), "Default integer type should be LONG");
//         // Ensure other floating‑point modes are still false
//         assertFalse(opts.isFloatingPointDouble(), "DOUBLE mode should remain false");
//         assertFalse(opts.isFloatingPointBigDecimal(), "BIG_DECIMAL mode should remain false");
//     }

//     @Test
//     void floatPointBoth_CanBeOverriddenByLaterFloatingPointSetting() {
//         builder.floatPointBoth();
//         // later change to BIG_DECIMAL
//         builder.floatPointBigDecimal();
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isFloatingPointBigDecimal(), "After calling floatPointBigDecimal(), BIG_DECIMAL mode must be true");
//         assertFalse(opts.isFloatingPointBoth(), "BOTH mode must be cleared after a later floating‑point configuration");
//     }

//     @Test
//     void floatPointBoth_LeavesIntegerTypeUnchanged() {
//         // set integer handling to BIG_INTEGER first
//         builder.integerTypeBigInteger();
//         // then configure float handling
//         builder.floatPointBoth();
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isIntegerTypeBigInteger(), "Integer type BIG_INTEGER should remain after configuring floatPointBoth()");
//         assertTrue(opts.isFloatingPointBoth(), "Decimal type should be BOTH");
//     }

//     @Test
//     void floatPointBoth_PreservesCustomOptions() {
//         builder.addCustomOption("myKey", "myValue");
//         builder.floatPointBoth();
//         ReadOptions opts = builder.build();
//         assertEquals("myValue", opts.getCustomOption("myKey"), "Custom options must survive a call to floatPointBoth()");
//     }

//     @Test
//     void floatPointBoth_DoesNotAffectNonReferenceableClassList() {
//         // mark ZonedDateTime as non‑referenceable
//         builder.addNonReferenceableClass(ZonedDateTime.class);
//         builder.floatPointBoth();
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isNonReferenceableClass(ZonedDateTime.class), "Non‑referenceable class list must be unchanged after floatPointBoth()");
//     }

    @Test
    void floatPointBoth_ThrowsNullPointerExceptionWhenOptionsIsNull() throws Exception {
        // Corrupt the internal 'options' field via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // Expect NPE when invoking the method
        assertThrows(NullPointerException.class, () -> builder.floatPointBoth(), "Calling floatPointBoth() with a null internal options field should throw NPE");
    }
}