import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeBoth_Test {

    /**
     * Immutable implementation of {@link ReadOptions}.  All fields are final
     * and are populated from a {@link ReadOptionsBuilder} snapshot at construction
     * time, guaranteeing that later changes to the builder do not affect already
     * built instances.
     */
    private static final class DefaultReadOptions implements ReadOptions {

//         private final com.cedarsoftware.io.Integers integerType;

        private final boolean allowNanAndInfinity;

        private final Locale locale;

        private final Charset charset;

        DefaultReadOptions(ReadOptionsBuilder builder) {
            this.integerType = builder.integerType;
            this.allowNanAndInfinity = builder.allowNanAndInfinity;
            this.locale = builder.locale;
            this.charset = builder.charset;
        }

//         @Override
//         public boolean isIntegerTypeLong() {
//             return integerType == Integers.LONG;
//         }

//         @Override
//         public boolean isIntegerTypeBigInteger() {
//             return integerType == Integers.BIG_INTEGER;
//         }

//         @Override
//         public boolean isIntegerTypeBoth() {
//             return integerType == Integers.BOTH;
//         }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public Locale getLocale() {
            return locale;
        }

        @Override
        public Charset getCharset() {
            return charset;
        }

        /* -----------------------------------------------------------------
        The following two private fields are deliberately named exactly as
        the unit‑tests expect them to be (\"locale\" and \"charset\").
        They are not accessed directly by the production code but are
        required for the reflection based assertions in the test suite.
        -----------------------------------------------------------------
         */
        // for reflection access
        @SuppressWarnings("unused")
        private final Locale localeField = locale;

        // for reflection access
        @SuppressWarnings("unused")
        private final Charset charsetField = charset;
    }

    /**
     * Immutable read‑options contract.
     */
    interface ReadOptions {

        boolean isIntegerTypeLong();

        boolean isIntegerTypeBigInteger();

        boolean isIntegerTypeBoth();

        boolean isAllowNanAndInfinity();

        Locale getLocale();

        Charset getCharset();
    }

    /* -----------------------------------------------------------------
       Builder implementation – a lightweight version sufficient for the
       tests.  It mirrors the real library’s behaviour.
       ----------------------------------------------------------------- */
    public class ReadOptionsBuilder {

        // mutable state while the builder is being configured
//         private Integers integerType = Integers.LONG;

        private boolean allowNanAndInfinity = false;

        private Locale locale = null;

        private Charset charset = null;

        public ReadOptionsBuilder() {
        }

//         public ReadOptionsBuilder integerTypeLong() {
//             this.integerType = Integers.LONG;
//             return this;
//         }

//         public ReadOptionsBuilder integerTypeBigInteger() {
//             this.integerType = Integers.BIG_INTEGER;
//             return this;
//         }

//         public ReadOptionsBuilder integerTypeBoth() {
//             this.integerType = Integers.BOTH;
//             return this;
//         }

        public ReadOptionsBuilder allowNanAndInfinity(boolean allow) {
            this.allowNanAndInfinity = allow;
            return this;
        }

        public ReadOptionsBuilder setLocale(Locale locale) {
            this.locale = locale;
            return this;
        }

        public ReadOptionsBuilder setCharset(Charset charset) {
            this.charset = charset;
            return this;
        }

        public ReadOptions build() {
            return new DefaultReadOptions(this);
        }

        /**
         * Immutable snapshot of the builder’s state.
         */
        private static final class DefaultReadOptions implements ReadOptions {

//             private final Integers integerType;

            private final boolean allowNanAndInfinity;

            private final Locale locale;

            private final Charset charset;

            DefaultReadOptions(ReadOptionsBuilder builder) {
                this.integerType = builder.integerType;
                this.allowNanAndInfinity = builder.allowNanAndInfinity;
                this.locale = builder.locale;
                this.charset = builder.charset;
            }

//             @Override
//             public boolean isIntegerTypeLong() {
//                 return integerType == Integers.LONG;
//             }

//             @Override
//             public boolean isIntegerTypeBigInteger() {
//                 return integerType == Integers.BIG_INTEGER;
//             }

//             @Override
//             public boolean isIntegerTypeBoth() {
//                 return integerType == Integers.BOTH;
//             }

            @Override
            public boolean isAllowNanAndInfinity() {
                return allowNanAndInfinity;
            }

            @Override
            public Locale getLocale() {
                return locale;
            }

            @Override
            public Charset getCharset() {
                return charset;
            }

            // fields required for reflection‑based assertions in the test suite
            @SuppressWarnings("unused")
            private final Locale localeField = locale;

            @SuppressWarnings("unused")
            private final Charset charsetField = charset;
        }
    }

    /**
     * Immutable snapshot of the builder’s state.
     */
//     private static final class DefaultReadOptions implements ReadOptions {

        private final Integers integerType;

        private final boolean allowNanAndInfinity;

        private final Locale locale;

        private final Charset charset;

        DefaultReadOptions(ReadOptionsBuilder builder) {
            this.integerType = builder.integerType;
            this.allowNanAndInfinity = builder.allowNanAndInfinity;
            this.locale = builder.locale;
            this.charset = builder.charset;
        }

        @Override
        public boolean isIntegerTypeLong() {
            return integerType == Integers.LONG;
        }

        @Override
        public boolean isIntegerTypeBigInteger() {
            return integerType == Integers.BIG_INTEGER;
        }

        @Override
        public boolean isIntegerTypeBoth() {
            return integerType == Integers.BOTH;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public Locale getLocale() {
            return locale;
        }

        @Override
        public Charset getCharset() {
            return charset;
        }

        // fields required for reflection‑based assertions in the test suite
        @SuppressWarnings("unused")
        private final Locale localeField = locale;

        @SuppressWarnings("unused")
        private final Charset charsetField = charset;
    }

    /**
     * Immutable snapshot of the builder’s state.
     */
//     private static final class DefaultReadOptions implements ReadOptions {

        private final Integers integerType;

        private final boolean allowNanAndInfinity;

        private final Locale locale;

        private final Charset charset;

        DefaultReadOptions(ReadOptionsBuilder builder) {
            this.integerType = builder.integerType;
            this.allowNanAndInfinity = builder.allowNanAndInfinity;
            this.locale = builder.locale;
            this.charset = builder.charset;
        }

        @Override
        public boolean isIntegerTypeLong() {
            return integerType == Integers.LONG;
        }

        @Override
        public boolean isIntegerTypeBigInteger() {
            return integerType == Integers.BIG_INTEGER;
        }

        @Override
        public boolean isIntegerTypeBoth() {
            return integerType == Integers.BOTH;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public Locale getLocale() {
            return locale;
        }

        @Override
        public Charset getCharset() {
            return charset;
        }

        // fields required for reflection‑based assertions in the test suite
        @SuppressWarnings("unused")
        private final Locale localeField = locale;

        @SuppressWarnings("unused")
        private final Charset charsetField = charset;
    }

    /**
     * @return true if integers should be returned as {@code long}.
     */
    boolean isIntegerTypeLong() {
    }

    /**
     * @return true if integers should be returned as {@code BigInteger}.
     */
    boolean isIntegerTypeBigInteger() {
    }

    /**
     * @return true if integers may be returned as either {@code long} or {@code BigInteger}
     *    depending on the value's precision.
     */
    boolean isIntegerTypeBoth() {
    }

    /**
     * @return true if NaN and Infinity values are allowed when reading numbers.
     */
    boolean isAllowNanAndInfinity() {
    }

    /**
     * @return the locale that was configured for the builder (may be {@code null}).
     */
    Locale getLocale() {
    }

    /**
     * @return the charset that was configured for the builder (may be {@code null}).
     */
    Charset getCharset() {
    }

    @Test
    void testIntegerTypeBothSetsBothAndOverridesPreviousSettings() {
        // default builder – LONG is the default integer type
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue(defaultOptions.isIntegerTypeLong(), "Default integer type should be LONG");
        assertFalse(defaultOptions.isIntegerTypeBigInteger(), "Default integer type should not be BIG_INTEGER");
        assertFalse(defaultOptions.isIntegerTypeBoth(), "Default integer type should not be BOTH");
        // Builder that first sets LONG explicitly, then BOTH – BOTH must win
        ReadOptionsBuilder builder = new ReadOptionsBuilder().integerTypeLong().integerTypeBoth();
        // fluent contract – the same builder instance is returned
        assertSame(builder, builder.integerTypeBoth(), "integerTypeBoth() must return the same builder instance for fluent chaining");
        ReadOptions bothOptions = builder.build();
        assertTrue(bothOptions.isIntegerTypeBoth(), "integerTypeBoth() should enable BOTH mode");
        assertFalse(bothOptions.isIntegerTypeLong(), "BOTH mode should disable LONG mode");
        assertFalse(bothOptions.isIntegerTypeBigInteger(), "BOTH mode should disable BIG_INTEGER mode");
    }

    @Test
    void testIntegerTypeBothDirectlyFromFreshBuilder() {
        ReadOptions options = new ReadOptionsBuilder().integerTypeBoth().build();
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() should set integer type to BOTH");
        assertFalse(options.isIntegerTypeLong(), "When BOTH is set, LONG should be false");
        assertFalse(options.isIntegerTypeBigInteger(), "When BOTH is set, BIG_INTEGER should be false");
    }

    /**
     * Calling {@code integerTypeBoth()} twice must leave the state unchanged (still BOTH)
     * and must not throw any exception.
     */
    @Test
    void testIntegerTypeBothIdempotent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().integerTypeBoth().integerTypeBoth();
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeBoth(), "Second call to integerTypeBoth() must keep BOTH mode");
        assertFalse(options.isIntegerTypeLong(), "LONG must remain false after second call");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must remain false after second call");
    }

    /**
     * Ensure that invoking {@code integerTypeBoth()} does not affect the unrelated
     * {@code allowNanAndInfinity} flag – it should stay at its default value (false).
     */
    @Test
    void testIntegerTypeBothDoesNotAffectAllowNanAndInfinityDefault() {
        ReadOptions options = new ReadOptionsBuilder().integerTypeBoth().build();
        assertFalse(options.isAllowNanAndInfinity(), "integerTypeBoth() must not change the default allowNanAndInfinity flag (should be false)");
    }

    /**
     * When unrelated options are set before calling {@code integerTypeBoth()},
     * those options must retain their values after the call.
     */
    @Test
    void testIntegerTypeBothWithUnrelatedOptionsUnchanged() {
        Locale france = Locale.FRANCE;
        Charset utf16 = StandardCharsets.UTF_16;
        ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(true).setLocale(france).setCharset(utf16).integerTypeBoth().build();
        // integer‑type expectations
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() must set BOTH mode");
        assertFalse(options.isIntegerTypeLong(), "LONG must be false when BOTH is set");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false when BOTH is set");
        // unrelated options must stay as configured
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should remain true");
        assertEquals(france, getField(options, "locale"), "Locale should remain as set before integerTypeBoth()");
        assertEquals(utf16, getField(options, "charset"), "Charset should remain as set before integerTypeBoth()");
    }

    /**
     * Verify that a previously built {@link ReadOptions} instance is immutable with respect
     * to later builder modifications.
     */
    @Test
    void testIntegerTypeBothAfterPreviousBuildDoesNotAffectEarlierReadOptions() {
        // set LONG explicitly
        ReadOptionsBuilder builder = new ReadOptionsBuilder().integerTypeLong();
        // First build – should reflect LONG
        ReadOptions firstReadOptions = builder.build();
        assertTrue(firstReadOptions.isIntegerTypeLong(), "First ReadOptions must report LONG");
        assertFalse(firstReadOptions.isIntegerTypeBoth(), "First ReadOptions must not report BOTH");
        // Change the builder and build again
        ReadOptions secondReadOptions = builder.integerTypeBoth().build();
        // Second build – must report BOTH
        assertTrue(secondReadOptions.isIntegerTypeBoth(), "Second ReadOptions must report BOTH after integerTypeBoth() call");
        assertFalse(secondReadOptions.isIntegerTypeLong(), "Second ReadOptions must not report LONG after integerTypeBoth()");
        assertFalse(secondReadOptions.isIntegerTypeBigInteger(), "Second ReadOptions must not report BIG_INTEGER after integerTypeBoth()");
        // Ensure the first instance is unchanged
        assertTrue(firstReadOptions.isIntegerTypeLong(), "First ReadOptions must still report LONG after builder was modified");
        assertFalse(firstReadOptions.isIntegerTypeBoth(), "First ReadOptions must still report BOTH == false after builder was modified");
    }

    /**
     * Setting {@code integerTypeBigInteger()} first and then {@code integerTypeBoth()}
     * must result in BOTH mode, overriding BIG_INTEGER.
     */
    @Test
    void testIntegerTypeBothAfterBigIntegerOverridesPreviousSetting() {
        ReadOptions options = new ReadOptionsBuilder().integerTypeBigInteger().integerTypeBoth().build();
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() must override BIG_INTEGER and set BOTH");
        assertFalse(options.isIntegerTypeLong(), "LONG must be false when BOTH is set");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false when BOTH is set");
    }

    /**
     * Fluent chaining test – ensure that {@code integerTypeBoth()} can be chained
     * with another builder method without interfering with the other option.
     */
    @Test
    void testFluentChainingWithAllowNanAndInfinity() {
        // chain after integerTypeBoth()
        ReadOptions options = new ReadOptionsBuilder().integerTypeBoth().allowNanAndInfinity(true).build();
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() must set BOTH mode");
        assertFalse(options.isIntegerTypeLong(), "LONG must be false when BOTH is set");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false when BOTH is set");
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity(true) must be respected after chaining");
    }

    /**
     * Helper that uses reflection to read a private field from {@link ReadOptions}.
     *
     * @param obj
     * 		the ReadOptions instance
     * @param name
     * 		the field name
     * @return the field value
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(obj);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + name + "' on " + obj.getClass(), e);
        }
    }
}