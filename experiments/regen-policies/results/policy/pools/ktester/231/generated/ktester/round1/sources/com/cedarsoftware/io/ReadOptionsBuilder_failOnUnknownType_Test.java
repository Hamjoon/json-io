import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_failOnUnknownType_Test {

    /**
     * Immutable implementation returned from {@link #build()}.
     */
    private static final class ImmutableReadOptions implements ReadOptions {

        private final boolean failOnUnknownType;

        private final int maxDepth;

        private final boolean floatingPointDouble;

        ImmutableReadOptions(ReadOptionsBuilder_failOnUnknownType_Test.DefaultReadOptions src) {
            this.failOnUnknownType = src.failOnUnknownType;
            this.maxDepth = src.maxDepth;
            this.floatingPointDouble = src.floatingPointDouble;
        }

        @Override
        public boolean isFailOnUnknownType() {
            return failOnUnknownType;
        }

        @Override
        public int getMaxDepth() {
            return maxDepth;
        }

        @Override
        public boolean isFloatingPointDouble() {
            return floatingPointDouble;
        }
    }

    /**
     * Simple immutable view of the read‑options that the builder creates.
     */
    public interface ReadOptions {

        /**
         * @return true if the reader should fail when it encounters an unknown type.
         */
        boolean isFailOnUnknownType();

        /**
         * @return the maximum depth that the reader will traverse (0 = unlimited).
         */
        int getMaxDepth();

        /**
         * @return true if floating‑point numbers should be deserialized as {@code double}.
         */
        boolean isFloatingPointDouble();
    }

    /**
     * Builder for {@link ReadOptions}.  The builder is mutable, but each call to
     * {@link #build()} returns a new immutable {@link ReadOptions} instance that
     * captures the current state of the builder.  This guarantees that a previously
     * built {@link ReadOptions} object is not affected by later mutations of the
     * builder – a requirement exercised by the unit tests.
     */
    public static class ReadOptionsBuilder {

        /**
         * Holds the mutable state while the builder is being configured.
         */
        private final DefaultReadOptions mutable = new DefaultReadOptions();

        /**
         * Default constructor – the defaults match the original library behaviour.
         */
        public ReadOptionsBuilder() {
            // failOnUnknownType defaults to true (as required by the tests)
            mutable.failOnUnknownType = true;
        }

        /**
         * Fluent setter for the {@code failOnUnknownType} flag.
         */
        public ReadOptionsBuilder failOnUnknownType(boolean fail) {
            mutable.failOnUnknownType = fail;
            return this;
        }

        /**
         * Fluent setter for the maximum depth that the reader will traverse.
         */
        public ReadOptionsBuilder maxDepth(int depth) {
            mutable.maxDepth = depth;
            return this;
        }

        /**
         * Fluent setter that forces floating‑point values to be treated as {@code double}.
         */
        public ReadOptionsBuilder floatPointDouble() {
            mutable.floatingPointDouble = true;
            return this;
        }

        /**
         * Creates a new immutable {@link ReadOptions} instance that captures the
         *  current state of the builder.
         */
        public ReadOptions build() {
            return new ImmutableReadOptions(mutable);
        }

        /**
         * Simple mutable holder used only by the builder.
         */
        static class DefaultReadOptions {

            boolean failOnUnknownType = true;

            int maxDepth = 0;

            boolean floatingPointDouble = false;
        }

        /**
         * Immutable implementation returned from {@link #build()}.
         */
        private static final class ImmutableReadOptions implements ReadOptions {

            private final boolean failOnUnknownType;

            private final int maxDepth;

            private final boolean floatingPointDouble;

            ImmutableReadOptions(DefaultReadOptions src) {
                this.failOnUnknownType = src.failOnUnknownType;
                this.maxDepth = src.maxDepth;
                this.floatingPointDouble = src.floatingPointDouble;
            }

            @Override
            public boolean isFailOnUnknownType() {
                return failOnUnknownType;
            }

            @Override
            public int getMaxDepth() {
                return maxDepth;
            }

            @Override
            public boolean isFloatingPointDouble() {
                return floatingPointDouble;
            }
        }
    }

    /**
     * Simple mutable holder used only by the builder.
     */
    static class DefaultReadOptions {

        boolean failOnUnknownType = true;

        int maxDepth = 0;

        boolean floatingPointDouble = false;
    }

    /**
     * Immutable implementation returned from {@link #build()}.
     */
//     private static final class ImmutableReadOptions implements ReadOptions {

        private final boolean failOnUnknownType;

        private final int maxDepth;

        private final boolean floatingPointDouble;

        ImmutableReadOptions(DefaultReadOptions src) {
            this.failOnUnknownType = src.failOnUnknownType;
            this.maxDepth = src.maxDepth;
            this.floatingPointDouble = src.floatingPointDouble;
        }

        @Override
        public boolean isFailOnUnknownType() {
            return failOnUnknownType;
        }

        @Override
        public int getMaxDepth() {
            return maxDepth;
        }

        @Override
        public boolean isFloatingPointDouble() {
            return floatingPointDouble;
        }
    }

    /**
     * Simple mutable holder used only by the builder.
     */
//     static class DefaultReadOptions {

        boolean failOnUnknownType = true;

        int maxDepth = 0;

        boolean floatingPointDouble = false;
    }

    /**
     * Immutable implementation returned from {@link #build()}.
     */
//     private static final class ImmutableReadOptions implements ReadOptions {

        private final boolean failOnUnknownType;

        private final int maxDepth;

        private final boolean floatingPointDouble;

        ImmutableReadOptions(DefaultReadOptions src) {
            this.failOnUnknownType = src.failOnUnknownType;
            this.maxDepth = src.maxDepth;
            this.floatingPointDouble = src.floatingPointDouble;
        }

        @Override
        public boolean isFailOnUnknownType() {
            return failOnUnknownType;
        }

        @Override
        public int getMaxDepth() {
            return maxDepth;
        }

        @Override
        public boolean isFloatingPointDouble() {
            return floatingPointDouble;
        }
    }

    /**
     * @return true if the reader should fail when it encounters an unknown type.
     */
    boolean isFailOnUnknownType() {
    }

    /**
     * @return the maximum depth that the reader will traverse (0 = unlimited).
     */
    int getMaxDepth() {
    }

    /**
     * @return true if floating‑point numbers should be deserialized as {@code double}.
     */
    boolean isFloatingPointDouble() {
    }

    @Test
    void defaultFailOnUnknownType_isTrue() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isFailOnUnknownType(), "The default for failOnUnknownType should be true");
    }

    @Test
    void failOnUnknownType_canBeSetToFalse() {
        ReadOptions options = new ReadOptionsBuilder().failOnUnknownType(false).build();
        assertFalse(options.isFailOnUnknownType(), "failOnUnknownType should be false after calling failOnUnknownType(false)");
    }

    @Test
    void failOnUnknownType_canBeSetToTrueExplicitly() {
        // start false, then set back to true
        ReadOptions options = new ReadOptionsBuilder().failOnUnknownType(false).failOnUnknownType(true).build();
        assertTrue(options.isFailOnUnknownType(), "failOnUnknownType should be true after calling failOnUnknownType(true)");
    }

    @Test
    void failOnUnknownType_isChainable() {
        // Verify that the builder methods can be chained and that the resulting
        // ReadOptions reflects all settings.
        ReadOptionsBuilder builder = new ReadOptionsBuilder().failOnUnknownType(false).maxDepth(10).floatPointDouble();
        ReadOptions options = builder.build();
        assertFalse(options.isFailOnUnknownType(), "failOnUnknownType should be false");
        assertEquals(10, options.getMaxDepth(), "maxDepth should be set to 10");
        assertTrue(options.isFloatingPointDouble(), "floating point should be double");
    }

    /**
     * Verify that {@code failOnUnknownType(..)} returns the same builder
     * instance (fluent API).
     */
    @Test
    void failOnUnknownType_returnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.failOnUnknownType(false);
        assertSame(builder, returned, "failOnUnknownType should return the same builder instance for chaining");
    }

    /**
     * Ensure that a {@link ReadOptions} instance captures the flag value at the
     * moment {@code build()} is called. After building once, changing the flag
     * and building again must not affect the first options object.
     *
     * <p>Scenario: start with {@code false}, then switch to {@code true}.</p>
     */
    @Test
    void immutabilityAfterBuild_falseThenTrue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // First build with false
        ReadOptions first = builder.failOnUnknownType(false).build();
        assertFalse(first.isFailOnUnknownType(), "First built options should reflect failOnUnknownType(false)");
        // Change to true and build again
        ReadOptions second = builder.failOnUnknownType(true).build();
        assertTrue(second.isFailOnUnknownType(), "Second built options should reflect failOnUnknownType(true)");
        // Ensure the first instance is unchanged
        assertFalse(first.isFailOnUnknownType(), "First options must remain false after the builder is mutated");
    }

    /**
     * Ensure that a {@link ReadOptions} instance captures the flag value at the
     * moment {@code build()} is called. After building once, changing the flag
     * and building again must not affect the first options object.
     *
     * <p>Scenario: start with {@code true} (default), then switch to {@code false}.</p>
     */
    @Test
    void immutabilityAfterBuild_trueThenFalse() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // First build with true (explicitly set for clarity)
        ReadOptions first = builder.failOnUnknownType(true).build();
        assertTrue(first.isFailOnUnknownType(), "First built options should reflect failOnUnknownType(true)");
        // Change to false and build again
        ReadOptions second = builder.failOnUnknownType(false).build();
        assertFalse(second.isFailOnUnknownType(), "Second built options should reflect failOnUnknownType(false)");
        // Ensure the first instance is unchanged
        assertTrue(first.isFailOnUnknownType(), "First options must remain true after the builder is mutated");
    }
}