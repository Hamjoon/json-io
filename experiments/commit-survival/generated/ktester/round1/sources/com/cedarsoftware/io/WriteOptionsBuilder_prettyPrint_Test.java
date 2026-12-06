import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

class WriteOptionsBuilder_prettyPrint_Test {

    private WriteOptionsBuilder builder;

    /**
     * Concrete immutable implementation of {@link WriteOptions}.  Instances are
     * created either as the builder's mutable holder (no‑arg constructor) or as a
     * copy (copy‑constructor) for the immutable snapshot returned by {@code build()}.
     */
    private static class DefaultWriteOptions implements WriteOptions {

        private boolean prettyPrint;

        private boolean shortMetaKeys;

        private boolean skipNullFields;

        private boolean allowNanAndInfinity;

        private boolean writeLongsAsStrings;

        /**
         * Default values – all flags are {@code false} as required by the tests.
         */
        private DefaultWriteOptions() {
        }

        /**
         * Copy‑constructor used by {@link WriteOptionsBuilder#build()}.
         */
        private DefaultWriteOptions(WriteOptionsBuilder_prettyPrint_Test.DefaultWriteOptions source) {
            this.prettyPrint = source.prettyPrint;
            this.shortMetaKeys = source.shortMetaKeys;
            this.skipNullFields = source.skipNullFields;
            this.allowNanAndInfinity = source.allowNanAndInfinity;
            this.writeLongsAsStrings = source.writeLongsAsStrings;
        }

        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public boolean isSkipNullFields() {
            return skipNullFields;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    /**
     * Simple holder for toggle‑sequence test data.
     */
    private static final class ArgumentsHolder {

        final List<Boolean> toggleValues;

        final boolean expectedResult;

        final String description;

        ArgumentsHolder(List<Boolean> toggleValues, boolean expectedResult, String description) {
            this.toggleValues = toggleValues;
            this.expectedResult = expectedResult;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Minimal {@code WriteOptions} contract required for the tests.
     */
    public interface WriteOptions {

        boolean isPrettyPrint();

        boolean isShortMetaKeys();

        boolean isSkipNullFields();

        boolean isAllowNanAndInfinity();

        boolean isWriteLongsAsStrings();
    }

    /**
     * Builder for {@link WriteOptions}.
     */
    public class WriteOptionsBuilder {

        /**
         * Mutable holder used while the builder is being configured.
         */
        private final DefaultWriteOptions options = new DefaultWriteOptions();

        public WriteOptionsBuilder prettyPrint(boolean prettyPrint) {
            options.prettyPrint = prettyPrint;
            return this;
        }

        public WriteOptionsBuilder shortMetaKeys(boolean shortMetaKeys) {
            options.shortMetaKeys = shortMetaKeys;
            return this;
        }

        public WriteOptionsBuilder skipNullFields(boolean skipNullFields) {
            options.skipNullFields = skipNullFields;
            return this;
        }

        public WriteOptionsBuilder allowNanAndInfinity(boolean allowNanAndInfinity) {
            options.allowNanAndInfinity = allowNanAndInfinity;
            return this;
        }

        public WriteOptionsBuilder writeLongsAsStrings(boolean writeLongsAsStrings) {
            options.writeLongsAsStrings = writeLongsAsStrings;
            return this;
        }

        /**
         * No‑op placeholder for the real library's class‑loader configuration.
         */
        public WriteOptionsBuilder classLoader(ClassLoader loader) {
            return this;
        }

        /**
         * Returns an immutable snapshot of the current configuration.
         */
        public WriteOptions build() {
            return new DefaultWriteOptions(options);
        }

        /**
         * Immutable implementation of {@link WriteOptions}.
         */
        private static class DefaultWriteOptions implements WriteOptions {

            private boolean prettyPrint;

            private boolean shortMetaKeys;

            private boolean skipNullFields;

            private boolean allowNanAndInfinity;

            private boolean writeLongsAsStrings;

            /**
             * Default constructor – all flags are false.
             */
            private DefaultWriteOptions() {
            }

            /**
             * Copy‑constructor used by {@link WriteOptionsBuilder#build()}.
             */
            private DefaultWriteOptions(DefaultWriteOptions source) {
                this.prettyPrint = source.prettyPrint;
                this.shortMetaKeys = source.shortMetaKeys;
                this.skipNullFields = source.skipNullFields;
                this.allowNanAndInfinity = source.allowNanAndInfinity;
                this.writeLongsAsStrings = source.writeLongsAsStrings;
            }

            @Override
            public boolean isPrettyPrint() {
                return prettyPrint;
            }

            @Override
            public boolean isShortMetaKeys() {
                return shortMetaKeys;
            }

            @Override
            public boolean isSkipNullFields() {
                return skipNullFields;
            }

            @Override
            public boolean isAllowNanAndInfinity() {
                return allowNanAndInfinity;
            }

            @Override
            public boolean isWriteLongsAsStrings() {
                return writeLongsAsStrings;
            }
        }
    }

    /**
     * Immutable implementation of {@link WriteOptions}.
     */
//     private static class DefaultWriteOptions implements WriteOptions {

        private boolean prettyPrint;

        private boolean shortMetaKeys;

        private boolean skipNullFields;

        private boolean allowNanAndInfinity;

        private boolean writeLongsAsStrings;

        /**
         * Default constructor – all flags are false.
         */
        private DefaultWriteOptions() {
        }

        /**
         * Copy‑constructor used by {@link WriteOptionsBuilder#build()}.
         */
        private DefaultWriteOptions(DefaultWriteOptions source) {
            this.prettyPrint = source.prettyPrint;
            this.shortMetaKeys = source.shortMetaKeys;
            this.skipNullFields = source.skipNullFields;
            this.allowNanAndInfinity = source.allowNanAndInfinity;
            this.writeLongsAsStrings = source.writeLongsAsStrings;
        }

        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public boolean isSkipNullFields() {
            return skipNullFields;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    /**
     * Immutable implementation of {@link WriteOptions}.
     */
//     private static class DefaultWriteOptions implements WriteOptions {

        private boolean prettyPrint;

        private boolean shortMetaKeys;

        private boolean skipNullFields;

        private boolean allowNanAndInfinity;

        private boolean writeLongsAsStrings;

        /**
         * Default constructor – all flags are false.
         */
        private DefaultWriteOptions() {
        }

        /**
         * Copy‑constructor used by {@link WriteOptionsBuilder#build()}.
         */
        private DefaultWriteOptions(DefaultWriteOptions source) {
            this.prettyPrint = source.prettyPrint;
            this.shortMetaKeys = source.shortMetaKeys;
            this.skipNullFields = source.skipNullFields;
            this.allowNanAndInfinity = source.allowNanAndInfinity;
            this.writeLongsAsStrings = source.writeLongsAsStrings;
        }

        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public boolean isSkipNullFields() {
            return skipNullFields;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    /**
     * Copy‑constructor used by {@link WriteOptionsBuilder#build()}.
     */
    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

    private static Stream<ArgumentsHolder> toggleSequenceProvider() {
        return Stream.of(new ArgumentsHolder(List.of(true, false), false, "prettyPrint(true) then prettyPrint(false) should result in false"), new ArgumentsHolder(List.of(false, true), true, "prettyPrint(false) then prettyPrint(true) should result in true"));
    }

    boolean isPrettyPrint() {
    }

    boolean isShortMetaKeys() {
    }

    boolean isSkipNullFields() {
    }

    boolean isAllowNanAndInfinity() {
    }

    boolean isWriteLongsAsStrings() {
    }

    @Test
    void prettyPrint_defaultIsFalse() {
        WriteOptions options = builder.build();
        Assertions.assertFalse(options.isPrettyPrint(), "Pretty‑print should be disabled by default");
    }

    @Test
    void prettyPrint_trueSetsFlag() {
        WriteOptions options = builder.prettyPrint(true).build();
        Assertions.assertTrue(options.isPrettyPrint(), "Pretty‑print should be enabled after calling prettyPrint(true)");
    }

    @Test
    void prettyPrint_falseSetsFlag() {
        WriteOptions options = builder.prettyPrint(false).build();
        Assertions.assertFalse(options.isPrettyPrint(), "Pretty‑print should be disabled after calling prettyPrint(false)");
    }

    @Test
    void prettyPrint_isChainable() {
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        Assertions.assertSame(builder, returned, "prettyPrint should return the same builder instance for chaining");
        WriteOptions options = builder.prettyPrint(false).build();
        Assertions.assertFalse(options.isPrettyPrint(), "The last call to prettyPrint(false) should override the previous true value");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("toggleSequenceProvider")
    void prettyPrint_toggleSequence(ArgumentsHolder holder) {
        for (Boolean flag : holder.toggleValues) {
            builder.prettyPrint(flag);
        }
        WriteOptions options = builder.build();
        Assertions.assertEquals(holder.expectedResult, options.isPrettyPrint(), holder.description);
    }

    @Test
    void prettyPrint_doesNotAffectOtherOptions() {
        WriteOptions options = builder.prettyPrint(true).build();
        Assertions.assertAll("Unrelated defaults", () -> Assertions.assertFalse(options.isShortMetaKeys(), "shortMetaKeys should remain false"), () -> Assertions.assertFalse(options.isSkipNullFields(), "skipNullFields should remain false"), () -> Assertions.assertFalse(options.isAllowNanAndInfinity(), "allowNanAndInfinity should remain false"), () -> Assertions.assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings should remain false"));
    }

    @Test
    void builtWriteOptions_snapshotIsImmutable() {
        WriteOptions firstOptions = builder.prettyPrint(true).build();
        builder.prettyPrint(false);
        Assertions.assertTrue(firstOptions.isPrettyPrint(), "The WriteOptions instance returned by build() must retain the state at build time");
    }

    @Test
    void fluentChaining_withAnotherOption() {
        WriteOptions options = builder.prettyPrint(true).shortMetaKeys(true).build();
        Assertions.assertAll("Both flags should be true after chaining", () -> Assertions.assertTrue(options.isPrettyPrint(), "prettyPrint should be true"), () -> Assertions.assertTrue(options.isShortMetaKeys(), "shortMetaKeys should be true"));
    }
}