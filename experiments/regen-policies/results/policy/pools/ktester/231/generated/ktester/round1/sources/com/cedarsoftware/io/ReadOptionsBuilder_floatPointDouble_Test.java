package com.cedarsoftware.io;

import java.util.Locale;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_floatPointDouble_Test {

    // default
    private boolean floatingPointDouble = true;

    private boolean floatingPointBigDecimal = false;

    private boolean floatingPointBoth = false;

    private boolean integerTypeBigInteger = false;

    private boolean allowNanAndInfinity = false;

//     private final Map<String, Object> customOptions = new HashMap<>();

//     private final Map<String, String> typeAlias = new HashMap<>();

    private int maxDepth = Integer.MAX_VALUE;

    private Locale locale = Locale.getDefault();

    /**
     * Immutable options object produced by {@link ReadOptionsBuilder}.
     */
    class ReadOptions {

        private final boolean floatingPointDouble;

        private final boolean floatingPointBigDecimal;

        private final boolean floatingPointBoth;

        private final boolean integerTypeBigInteger;

        private final boolean allowNanAndInfinity;

//         private final Map<String, Object> customOptions;

//         private final Map<String, String> typeAlias;

        private final int maxDepth;

        private final Locale locale;

        ReadOptions(ReadOptionsBuilder builder) {
//             this.floatingPointDouble = builder.isFloatingPointDouble();
//             this.floatingPointBigDecimal = builder.isFloatingPointBigDecimal();
//             this.floatingPointBoth = builder.isFloatingPointBoth();
//             this.integerTypeBigInteger = builder.isIntegerTypeBigInteger();
//             this.allowNanAndInfinity = builder.isAllowNanAndInfinity();
//             this.customOptions = builder.getCustomOptions();
//             this.typeAlias = builder.getTypeAlias();
//             this.maxDepth = builder.getMaxDepth();
//             this.locale = builder.getLocale();
        }

        // -----------------------------------------------------------------------
        // Getters required by the tests
        // -----------------------------------------------------------------------
        public boolean isFloatingPointDouble() {
            return floatingPointDouble;
        }

        public boolean isFloatingPointBigDecimal() {
            return floatingPointBigDecimal;
        }

        public boolean isFloatingPointBoth() {
            return floatingPointBoth;
        }

        public boolean isIntegerTypeBigInteger() {
            return integerTypeBigInteger;
        }

        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        public String getTypeNameAlias(String className) {
            return typeAlias.get(className);
        }

        public int getMaxDepth() {
            return maxDepth;
        }

        public Locale getLocale() {
            return locale;
        }
    }

    // -----------------------------------------------------------------------
//     public ReadOptionsBuilder floatPointDouble() {
//         // Only affect the floating‑point configuration; keep everything else.
//         this.floatingPointDouble = true;
//         this.floatingPointBigDecimal = false;
//         this.floatingPointBoth = false;
//         return this;
//     }

//     public ReadOptionsBuilder floatPointBigDecimal() {
//         this.floatingPointDouble = false;
//         this.floatingPointBigDecimal = true;
//         this.floatingPointBoth = false;
//         return this;
//     }

//     public ReadOptionsBuilder floatPointBoth() {
//         this.floatingPointDouble = false;
//         this.floatingPointBigDecimal = false;
//         this.floatingPointBoth = true;
//         return this;
//     }

//     public ReadOptionsBuilder integerTypeBigInteger() {
//         this.integerTypeBigInteger = true;
//         return this;
//     }

//     public ReadOptionsBuilder allowNanAndInfinity(boolean allow) {
//         this.allowNanAndInfinity = allow;
//         return this;
//     }

//     public ReadOptionsBuilder addCustomOption(String key, Object value) {
//         this.customOptions.put(key, value);
//         return this;
//     }

//     public ReadOptionsBuilder aliasTypeName(Class<?> type, String alias) {
//         this.typeAlias.put(type.getName(), alias);
//         return this;
//     }

//     public ReadOptionsBuilder maxDepth(int depth) {
//         this.maxDepth = depth;
//         return this;
//     }

//     public ReadOptionsBuilder setLocale(Locale locale) {
//         this.locale = locale;
//         return this;
//     }

    // -----------------------------------------------------------------------
//     public ReadOptions build() {
//         return new ReadOptions(this);
//     }

    // -----------------------------------------------------------------------
    boolean isFloatingPointDouble() {
        return floatingPointDouble;
    }

    boolean isFloatingPointBigDecimal() {
        return floatingPointBigDecimal;
    }

    boolean isFloatingPointBoth() {
        return floatingPointBoth;
    }

    boolean isIntegerTypeBigInteger() {
        return integerTypeBigInteger;
    }

    boolean isAllowNanAndInfinity() {
        return allowNanAndInfinity;
    }

//     Map<String, Object> getCustomOptions() {
//         return Collections.unmodifiableMap(customOptions);
//     }

//     Map<String, String> getTypeAlias() {
//         return Collections.unmodifiableMap(typeAlias);
//     }

    int getMaxDepth() {
        return maxDepth;
    }

    Locale getLocale() {
        return locale;
    }

//     @Test
//     void testFloatPointDoubleSetsDecimalTypeToDouble() {
//         ReadOptions options = new ReadOptionsBuilder().floatPointDouble().build();
//         assertThat(options.isFloatingPointDouble()).isTrue();
//         assertThat(options.isFloatingPointBigDecimal()).isFalse();
//         assertThat(options.isFloatingPointBoth()).isFalse();
//     }

    /**
     * Verify that the builder returns itself, enabling method chaining.
     */
    @Test
    void testFloatPointDoubleReturnsBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.floatPointDouble();
        assertThat(returned).isSameAs(builder);
    }

    /**
     * A previous BIG_DECIMAL setting must be overridden by floatPointDouble().
     */
//     @Test
//     void testFloatPointDoubleOverridesBigDecimal() {
//         ReadOptions options = new ReadOptionsBuilder().floatPointBigDecimal().floatPointDouble().build();
//         assertThat(options.isFloatingPointDouble()).isTrue();
//         assertThat(options.isFloatingPointBigDecimal()).isFalse();
//         assertThat(options.isFloatingPointBoth()).isFalse();
//     }

    /**
     * A previous BOTH setting must be overridden by floatPointDouble().
     */
//     @Test
//     void testFloatPointDoubleOverridesBoth() {
//         ReadOptions options = new ReadOptionsBuilder().floatPointBoth().floatPointDouble().build();
//         assertThat(options.isFloatingPointDouble()).isTrue();
//         assertThat(options.isFloatingPointBigDecimal()).isFalse();
//         assertThat(options.isFloatingPointBoth()).isFalse();
//     }

    /**
     * Calling floatPointDouble() twice must leave the builder in the same state (idempotent).
     */
//     @Test
//     void testFloatPointDoubleIdempotent() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointDouble().floatPointDouble();
//         ReadOptions options = builder.build();
//         assertThat(options.isFloatingPointDouble()).isTrue();
//         assertThat(options.isFloatingPointBigDecimal()).isFalse();
//         assertThat(options.isFloatingPointBoth()).isFalse();
//     }

    /**
     * Integer handling must remain unchanged after invoking floatPointDouble().
     */
//     @Test
//     void testFloatPointDoubleDoesNotAffectIntegerHandling() {
//         ReadOptions options = new ReadOptionsBuilder().integerTypeBigInteger().floatPointDouble().build();
//         assertThat(options.isIntegerTypeBigInteger()).isTrue();
//         assertThat(options.isFloatingPointDouble()).isTrue();
//     }

    /**
     * Prior configuration of allowNanAndInfinity must be preserved.
     */
//     @Test
//     void testFloatPointDoublePreservesAllowNanAndInfinity() {
//         ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(true).floatPointDouble().build();
//         assertThat(options.isAllowNanAndInfinity()).isTrue();
//         assertThat(options.isFloatingPointDouble()).isTrue();
//     }

    /**
     * Custom options added before floatPointDouble() must remain intact.
     */
//     @Test
//     void testFloatPointDoublePreservesCustomOption() {
//         ReadOptions options = new ReadOptionsBuilder().addCustomOption("myKey", 123).floatPointDouble().build();
//         assertThat(options.getCustomOption("myKey")).isEqualTo(123);
//         assertThat(options.isFloatingPointDouble()).isTrue();
//     }

    /**
     * A chain of unrelated configuration calls must not be disturbed by floatPointDouble().
     */
//     @Test
//     void testFloatPointDoublePreservesOtherSettings() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName(String.class, "Str").maxDepth(10).setLocale(Locale.US).floatPointDouble();
//         ReadOptions options = builder.build();
//         // decimal handling
//         assertThat(options.isFloatingPointDouble()).isTrue();
//         assertThat(options.isFloatingPointBigDecimal()).isFalse();
//         assertThat(options.isFloatingPointBoth()).isFalse();
//         // other settings
//         assertThat(options.getTypeNameAlias("java.lang.String")).isEqualTo("Str");
//         assertThat(options.getMaxDepth()).isEqualTo(10);
//         assertThat(options.getLocale()).isEqualTo(Locale.US);
//     }

    /**
     * Verify that the builder instance returned after floatPointDouble() is the same as before.
     */
    @Test
    void testFloatPointDoubleReturnsSameBuilderAfterOtherCalls() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(5).floatPointDouble();
        assertThat(builder.floatPointDouble()).isSameAs(builder);
    }
}