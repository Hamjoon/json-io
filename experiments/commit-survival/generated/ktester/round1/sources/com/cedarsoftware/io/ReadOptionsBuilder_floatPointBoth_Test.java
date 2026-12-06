package com.cedarsoftware.io;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_floatPointBoth_Test {

    private ReadOptionsBuilder builder;

//     private final Decimals decimalType;

//     private final Integers integerType;

    private final boolean allowNanAndInfinity;

    private final int maxDepth;

    private final int lruSize;

    private final Map<String, Object> customOptions;

    /**
     * Builder for {@link ReadOptions}.  All mutating methods return {@code this}
     * to enable fluent chaining.
     */
    public final class ReadOptionsBuilder {

        /* ----- mutable state kept only inside the builder ---------------------- */
        // default
        private ReadOptions.Decimals decimalType = ReadOptions.Decimals.DOUBLE;

        // default
        private ReadOptions.Integers integerType = ReadOptions.Integers.LONG;

        private boolean allowNanAndInfinity = false;

        private int maxDepth = 0;

        private int lruSize = 0;

        private final Map<String, Object> customOptions = new HashMap<>();

        /* ----- floating‑point mode ------------------------------------------------ */
        public ReadOptionsBuilder floatPointBoth() {
            this.decimalType = ReadOptions.Decimals.BOTH;
            return this;
        }

        public ReadOptionsBuilder floatPointDouble() {
            this.decimalType = ReadOptions.Decimals.DOUBLE;
            return this;
        }

        public ReadOptionsBuilder floatPointBigDecimal() {
            this.decimalType = ReadOptions.Decimals.BIG_DECIMAL;
            return this;
        }

        /* ----- integer mode ------------------------------------------------------- */
        public ReadOptionsBuilder integerTypeLong() {
            this.integerType = ReadOptions.Integers.LONG;
            return this;
        }

        public ReadOptionsBuilder integerTypeBigInteger() {
            this.integerType = ReadOptions.Integers.BIG_INTEGER;
            return this;
        }

        public ReadOptionsBuilder integerTypeBoth() {
            this.integerType = ReadOptions.Integers.BOTH;
            return this;
        }

        /* ----- miscellaneous options --------------------------------------------- */
        public ReadOptionsBuilder addCustomOption(String key, Object value) {
            this.customOptions.put(key, value);
            return this;
        }

        public ReadOptionsBuilder allowNanAndInfinity(boolean flag) {
            this.allowNanAndInfinity = flag;
            return this;
        }

        public ReadOptionsBuilder maxDepth(int depth) {
            this.maxDepth = depth;
            return this;
        }

        public ReadOptionsBuilder lruSize(int size) {
            this.lruSize = size;
            return this;
        }

        /* ----- build -------------------------------------------------------------- */
        /**
         * Creates an immutable {@link ReadOptions} snapshot that reflects the
         * current state of the builder.  Subsequent changes to the builder do not
         * affect the already‑built snapshot.
         */
//         public ReadOptions build() {
//             // Defensive copy of the custom‑option map ensures snapshot immutability.
//             return new ReadOptions(this.decimalType, this.integerType, this.allowNanAndInfinity, this.maxDepth, this.lruSize, this.customOptions);
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

//     @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

    /**
     * Placeholder provider – not used by the current tests.
     */
//     private static Stream<Arguments> floatConfigOverwriteProvider() {
//         return Stream.empty();
//     }

//     public boolean isFloatingPointBoth() {
//         return decimalType == Decimals.BOTH;
//     }

//     public boolean isFloatingPointDouble() {
//         return decimalType == Decimals.DOUBLE;
//     }

//     public boolean isFloatingPointBigDecimal() {
//         return decimalType == Decimals.BIG_DECIMAL;
//     }

//     public boolean isIntegerTypeLong() {
//         return integerType == Integers.LONG;
//     }

//     public boolean isIntegerTypeBigInteger() {
//         return integerType == Integers.BIG_INTEGER;
//     }

//     public boolean isIntegerTypeBoth() {
//         return integerType == Integers.BOTH;
//     }

    public boolean isAllowNanAndInfinity() {
        return allowNanAndInfinity;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public int getLruSize() {
        return lruSize;
    }

    public Object getCustomOption(String key) {
        return customOptions.get(key);
    }

//     @Test
//     void floatPointBoth_returnsSameBuilderInstance() {
//         ReadOptionsBuilder returned = builder.floatPointBoth();
//         assertSame(builder, returned, "floatPointBoth() should return the same builder instance to allow method chaining");
//     }

//     @Test
//     void floatPointBoth_setsDecimalTypeToBoth() {
//         ReadOptions before = builder.build();
//         assertFalse(before.isFloatingPointBoth(), "Before calling floatPointBoth(), the decimal type should not be BOTH");
//         builder.floatPointBoth();
//         ReadOptions after = builder.build();
//         assertTrue(after.isFloatingPointBoth(), "After calling floatPointBoth(), the decimal type should be BOTH");
//         assertFalse(after.isFloatingPointDouble(), "When BOTH is selected, isFloatingPointDouble() should be false");
//         assertFalse(after.isFloatingPointBigDecimal(), "When BOTH is selected, isFloatingPointBigDecimal() should be false");
//     }

//     @Test
//     void defaultDecimalMode_isDouble() {
//         ReadOptions defaults = builder.build();
//         assertTrue(defaults.isFloatingPointDouble(), "Default decimal handling should be DOUBLE");
//         assertFalse(defaults.isFloatingPointBoth(), "Default decimal handling should not be BOTH");
//         assertFalse(defaults.isFloatingPointBigDecimal(), "Default decimal handling should not be BIG_DECIMAL");
//     }

//     @Test
//     void floatPointBoth_thenFloatPointDouble_overwritesPreviousSetting() {
//         builder.floatPointBoth().floatPointDouble();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isFloatingPointDouble(), "Later call to floatPointDouble() must overwrite BOTH");
//         assertFalse(ro.isFloatingPointBoth(), "isFloatingPointBoth() must be false after overwrite");
//         assertFalse(ro.isFloatingPointBigDecimal(), "isFloatingPointBigDecimal() must be false after overwrite");
//     }

//     @Test
//     void repeatedFloatPointBoth_isIdempotent() {
//         builder.floatPointBoth().floatPointBoth();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isFloatingPointBoth(), "Repeated calls to floatPointBoth() should leave mode at BOTH");
//     }

//     @Test
//     void floatPointBoth_doesNotAffectOtherOptions() {
//         builder.floatPointBoth().addCustomOption("myKey", "myValue").allowNanAndInfinity(true).maxDepth(10).lruSize(500);
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isFloatingPointBoth());
//         assertEquals("myValue", ro.getCustomOption("myKey"));
//         assertTrue(ro.isAllowNanAndInfinity());
//         assertEquals(10, ro.getMaxDepth());
//         assertEquals(500, ro.getLruSize());
//     }

//     @Test
//     void floatPointDouble_thenFloatPointBoth_overwritesEarlierSetting() {
//         builder.floatPointDouble().floatPointBoth();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isFloatingPointBoth(), "floatPointBoth() should overwrite earlier DOUBLE setting");
//         assertFalse(ro.isFloatingPointDouble(), "DOUBLE flag must be false after overwrite");
//         assertFalse(ro.isFloatingPointBigDecimal(), "BIG_DECIMAL flag must be false after overwrite");
//     }

//     @Test
//     void floatPointBigDecimal_thenFloatPointBoth_overwritesEarlierSetting() {
//         builder.floatPointBigDecimal().floatPointBoth();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isFloatingPointBoth(), "floatPointBoth() should overwrite earlier BIG_DECIMAL setting");
//         assertFalse(ro.isFloatingPointDouble(), "DOUBLE flag must be false after overwrite");
//         assertFalse(ro.isFloatingPointBigDecimal(), "BIG_DECIMAL flag must be false after overwrite");
//     }

//     @Test
//     void floatPointBoth_doesNotAlterAllowNanAndInfinity() {
//         builder.allowNanAndInfinity(true).floatPointBoth();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isAllowNanAndInfinity(), "allowNanAndInfinity flag must stay true after floatPointBoth()");
//         assertTrue(ro.isFloatingPointBoth(), "floatPointBoth() must set BOTH flag");
//     }

//     @Test
//     void floatPointBoth_preservesNumericOptions() {
//         builder.maxDepth(10).lruSize(500).floatPointBoth();
//         ReadOptions ro = builder.build();
//         assertEquals(10, ro.getMaxDepth(), "maxDepth should be preserved after floatPointBoth()");
//         assertEquals(500, ro.getLruSize(), "lruSize should be preserved after floatPointBoth()");
//         assertTrue(ro.isFloatingPointBoth(), "floatPointBoth() must set BOTH flag");
//     }

//     @Test
//     void buildSnapshotIsImmutableAfterLaterBuilderChanges() {
//         ReadOptions snapshot = builder.floatPointBoth().build();
//         // Mutate the builder after the snapshot was taken
//         builder.floatPointDouble();
//         assertTrue(snapshot.isFloatingPointBoth(), "Snapshot taken before later mutation must still report BOTH");
//         assertFalse(snapshot.isFloatingPointDouble(), "Snapshot must not reflect later DOUBLE setting");
//     }

//     @Test
//     void customOptionAndFloatPointBothSnapshotIsStable() {
//         ReadOptions snapshot = builder.floatPointBoth().addCustomOption("key", "value").build();
//         // Change builder without rebuilding
//         builder.floatPointDouble();
//         assertEquals("value", snapshot.getCustomOption("key"));
//         assertTrue(snapshot.isFloatingPointBoth(), "Snapshot should still report BOTH after later builder mutation");
//     }

//     @Test
//     void integerTypeBigInteger_and_floatPointBoth_coexist() {
//         ReadOptions ro = builder.integerTypeBigInteger().floatPointBoth().build();
//         assertTrue(ro.isIntegerTypeBigInteger(), "Integer type BIG_INTEGER must be set");
//         assertTrue(ro.isFloatingPointBoth(), "Decimal type BOTH must also be set");
//     }

//     @Test
//     void floatPointBoth_thenIntegerTypeBoth_coexist() {
//         ReadOptions ro = builder.floatPointBoth().integerTypeBoth().build();
//         assertTrue(ro.isFloatingPointBoth(), "Decimal BOTH must be set");
//         assertTrue(ro.isIntegerTypeBoth(), "Integer BOTH must be set");
//     }

//     @Test
//     void integerTypeOverridesWhenMultipleCalls() {
//         ReadOptions ro = builder.integerTypeLong().floatPointBoth().integerTypeBigInteger().build();
//         assertTrue(ro.isFloatingPointBoth(), "Decimal BOTH must be set");
//         assertTrue(ro.isIntegerTypeBigInteger(), "Last integer type call (BIG_INTEGER) must win");
//         assertFalse(ro.isIntegerTypeLong(), "Earlier integer type (LONG) must be overridden");
//     }
}