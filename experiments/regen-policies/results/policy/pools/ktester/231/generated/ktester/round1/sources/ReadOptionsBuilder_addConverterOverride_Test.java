package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addConverterOverride_Test {

    @Mock
    Convert<Object> // a dummy conversion function
    mockConvert;

    private static final DummyConvert DUMMY = new DummyConvert();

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
     * Parameter provider for primitive/wrapper combinations.
     */
    private static Stream<ArgumentsHolder> primitiveAndWrapperProvider() {
        return Stream.of(// both primitives
        new ArgumentsHolder(int.class, double.class, Integer.class, Double.class), // both wrappers
        new ArgumentsHolder(Integer.class, Double.class, Integer.class, Double.class), // primitive source, wrapper target
        new ArgumentsHolder(int.class, Double.class, Integer.class, Double.class), // wrapper source, primitive target
        new ArgumentsHolder(Integer.class, double.class, Integer.class, Double.class), // both null
        new ArgumentsHolder(null, null, null, null));
    }

    @Test
    void testAddConverterOverrideStoresOverrideForReferenceTypes() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addConverterOverride(Integer.class, String.class, mockConvert);
        ReadOptions options = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOptions().getConverterOverrides();
        Converter.ConversionPair expectedKey = Converter.pair(Integer.class, String.class);
        assertTrue(overrides.containsKey(expectedKey), "Converter overrides map should contain the added pair");
        assertSame(mockConvert, overrides.get(expectedKey), "Stored conversion function should be the same instance that was added");
    }

    @Test
    void testAddConverterOverrideConvertsPrimitivesToWrappers() {
        // Use primitive types as arguments – the builder should convert them to their wrapper classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addConverterOverride(int.class, long.class, mockConvert);
        ReadOptions options = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOptions().getConverterOverrides();
        // The expected key uses the wrapper classes Integer and Long
        Converter.ConversionPair expectedKey = Converter.pair(Integer.class, Long.class);
        assertTrue(overrides.containsKey(expectedKey), "Primitive types should be converted to wrapper classes before being stored");
        assertSame(mockConvert, overrides.get(expectedKey), "Stored conversion function should be the same instance that was added");
    }

    @ParameterizedTest
    @MethodSource("primitiveAndWrapperProvider")
    void testAddConverterOverride_PrimitiveAndWrapperHandling(ArgumentsHolder args) {
        // Build the options with the supplied source/target classes.
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addConverterOverride(args.source, args.target, DUMMY);
        ReadOptions options = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOptions().getConverterOverrides();
        // Expected key after the builder has normalised primitive types to wrappers.
        Converter.ConversionPair expectedKey = Converter.pair(args.expectedSource, args.expectedTarget);
        assertTrue(overrides.containsKey(expectedKey), () -> "Expected map to contain key " + expectedKey);
        assertSame(DUMMY, overrides.get(expectedKey), "The stored Convert instance should be the same object that was supplied");
    }

    @Test
    void testAddConverterOverride_NullSource() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addConverterOverride(null, Integer.class, DUMMY);
        ReadOptions options = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOptions().getConverterOverrides();
        Converter.ConversionPair expectedKey = Converter.pair(null, Integer.class);
        assertTrue(overrides.containsKey(expectedKey), "Map should contain a pair with a null source class");
        assertSame(DUMMY, overrides.get(expectedKey));
    }

    @Test
    void testAddConverterOverride_NullTarget() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addConverterOverride(String.class, null, DUMMY);
        ReadOptions options = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOptions().getConverterOverrides();
        Converter.ConversionPair expectedKey = Converter.pair(String.class, null);
        assertTrue(overrides.containsKey(expectedKey), "Map should contain a pair with a null target class");
        assertSame(DUMMY, overrides.get(expectedKey));
    }

    @Test
    void testAddConverterOverride_NullConversionFunction_ThrowsNPE() {
        // source and target are non‑null – the NPE should arise from the null value insertion.
        assertThrows(NullPointerException.class, () -> new ReadOptionsBuilder().addConverterOverride(String.class, Integer.class, null));
    }

    @Test
    void testAddConverterOverride_NullConversionFunction_WithNullSource_ThrowsNPE() {
        // Even when source is null, a null conversion function must still cause NPE.
        assertThrows(NullPointerException.class, () -> new ReadOptionsBuilder().addConverterOverride(null, Double.class, null));
    }

    @Test
    void testAddConverterOverride_NullConversionFunction_WithNullTarget_ThrowsNPE() {
        // Even when target is null, a null conversion function must still cause NPE.
        assertThrows(NullPointerException.class, () -> new ReadOptionsBuilder().addConverterOverride(int.class, null, null));
    }
}
