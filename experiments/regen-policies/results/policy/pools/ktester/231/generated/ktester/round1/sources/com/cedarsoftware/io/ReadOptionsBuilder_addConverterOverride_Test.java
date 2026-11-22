package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ClassUtilities;
import java.util.Objects;
import java.util.Map;

class ReadOptionsBuilder_addConverterOverride_Test {

    //     @Mock
    Convert<Object> // a dummy conversion function
    mockConvert;

    private static final DummyConvert DUMMY = new DummyConvert();

    /**
     * Holds the options that will be transferred to the immutable {@link ReadOptions}.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple {@link Convert} implementation used for all non‑null conversion‑function tests.
     */
    private static class DummyConvert implements Convert<Object> {

        /**
         * Identity conversion – the actual conversion logic is irrelevant for the builder tests.
         *
         * @param source    the source object to convert
         * @param converter the {@link Converter} instance (not used here)
         * @return the source object unchanged
         */
        @Override
        public Object convert(Object source, Converter converter) {
            return source;
        }
    }

    /**
     * Simple holder for the arguments and the expected normalised classes.
     */
    private static class ArgumentsHolder {

        final Class<?> source;

        final Class<?> target;

        final Class<?> expectedSource;

        final Class<?> expectedTarget;

        ArgumentsHolder(Class<?> source, Class<?> target, Class<?> expectedSource, Class<?> expectedTarget) {
            this.source = source;
            this.target = target;
            this.expectedSource = expectedSource;
            this.expectedTarget = expectedTarget;
        }
    }

    /**
     * Simple holder for the options that will be transferred to the immutable
     * {@link ReadOptions}.
     */
    static class DefaultReadOptions {

        final DefaultConverterOptions converterOptions = new DefaultConverterOptions();
    }

    /**
     * Simple holder for the map of conversion overrides.
     */
    static class DefaultConverterOptions {

        final Map<Converter.ConversionPair, Convert<?>> converterOverrides = new java.util.HashMap<>();
    }

    /**
     * Immutable options returned by {@link ReadOptionsBuilder#build()}.
     */
    final class ReadOptions {

        private final ReadOptionsBuilder.DefaultReadOptions options;

        ReadOptions(ReadOptionsBuilder.DefaultReadOptions options) {
            // The builder guarantees that the internal map will not be mutated after
            // the {@code ReadOptions} instance is created, so a shallow copy is safe.
            this.options = options;
        }

        /**
         * Returns the converter‑related options (including the map of overrides).
         *
         * @return the converter options
         */
//         public ReadOptionsBuilder.DefaultConverterOptions getConverterOptions() {
//             return options.converterOptions;
//         }
    }

    /**
     * Adds a conversion function that overrides the default conversion for a
     * specific source‑target pair.
     *
     * @param source             source class; may be {@code null}
     * @param target             target class; may be {@code null}
     * @param conversionFunction conversion function; must not be {@code null}
     * @return this builder for chained calls
     *
     * @throws NullPointerException if {@code conversionFunction} is {@code null}
     */
//     public ReadOptionsBuilder addConverterOverride(Class<?> source, Class<?> target, Convert<?> conversionFunction) {
//         // The contract requires an NPE when the conversion function itself is null.
//         Objects.requireNonNull(conversionFunction, "conversionFunction must not be null");
//         // Normalise primitive types to their wrapper equivalents, but only when the
//         // class reference is non‑null. This prevents a NPE for null source/target.
//         Class<?> sourceKey = (source == null) ? null : ClassUtilities.toPrimitiveWrapperClass(source);
//         Class<?> targetKey = (target == null) ? null : ClassUtilities.toPrimitiveWrapperClass(target);
//         // Store the override in the internal map.
//         options.converterOptions.converterOverrides.put(Converter.pair(sourceKey, targetKey), conversionFunction);
//         return this;
//     }

    /**
     * Builds an immutable {@link ReadOptions} instance containing the data
     * collected by this builder.
     *
     * @return a new {@link ReadOptions}
     */
//     public ReadOptions build() {
//         return new ReadOptions(options);
//     }
}