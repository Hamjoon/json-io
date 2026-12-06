package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addConverterOverride_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    /**
     * Retrieves the underlying {@link ConverterOptions#converterOverrides} map from a built {@link ReadOptions}.
     */
    private static Map<Converter.ConversionPair, Convert<?>> getOverrides(ReadOptions readOptions) {
        ConverterOptions options = readOptions.getConverterOptions();
        return options.getConverterOverrides();
    }

    /**
     * Simple {@link Convert} implementation that returns the supplied argument unchanged.
     */
    private static Convert<Object> identityConvert() {
        return new Convert<Object>() {

            @Override
            public Object convert(Object o, Converter converter) {
                return o;
            }
        };
    }

    /**
     * Supplies a stream of arguments covering the various scenarios described in the JSON test spec.
     */
    private static Stream<Arguments> validConversionProvider() {
        // Primitive → primitive
        Convert<Object> intToDouble = (o, c) -> ((Number) o).doubleValue();
        // Wrapper → wrapper (no conversion needed)
        Convert<Object> identity = identityConvert();
        // Mixed primitive / wrapper
        Convert<Object> intToString = (o, c) -> String.valueOf(o);
        // Non‑primitive types
        Convert<Object> stringToInteger = (o, c) -> Integer.valueOf((String) o);
        // Wrapper source, primitive target
        Convert<Object> boolIdentity = (o, c) -> ((Boolean) o).booleanValue();
        // Primitive source, wrapper target
        Convert<Object> charIdentity = (o, c) -> o;
        // Void handling
        Convert<Object> voidConvert = (o, c) -> null;
        // Array source
        Convert<Object> intArrayToString = (o, c) -> java.util.Arrays.toString((int[]) o);
        // Same class source/target
        Convert<Object> stringUpper = (o, c) -> ((String) o).toUpperCase();
        return Stream.of(// primitive → primitive
        arguments(int.class, double.class, intToDouble, Integer.class, Double.class), // wrapper → wrapper (already wrappers)
        arguments(Integer.class, Double.class, identity, Integer.class, Double.class), // mixed primitive source, wrapper target
        arguments(int.class, Double.class, intToDouble, Integer.class, Double.class), // mixed wrapper source, primitive target
        arguments(Boolean.class, boolean.class, boolIdentity, Boolean.class, Boolean.class), // primitive source, wrapper target (char → Character)
        arguments(char.class, Character.class, charIdentity, Character.class, Character.class), // non‑primitive types (String → Integer)
        arguments(String.class, Integer.class, stringToInteger, String.class, Integer.class), // void handling (void → Void)
        arguments(void.class, Void.class, voidConvert, Void.class, Void.class), // array source (int[] → Object)
        arguments(int[].class, Object.class, intArrayToString, int[].class, Object.class), // source and target are the same class (String → String)
        arguments(String.class, String.class, stringUpper, String.class, String.class));
    }

    /**
     * Verify that {@code addConverterOverride} stores the conversion function
     * in the underlying {@link ConverterOptions#converterOverrides} map using
     * wrapper types for primitive arguments.
     */
    @Test
    void addConverterOverride_registersConversionFunction(@Mock Convert<Integer> mockConvert) {
        // Act: add a conversion from primitive int to String
        builder.addConverterOverride(int.class, String.class, mockConvert);
        ReadOptions readOptions = builder.build();
        // Retrieve the map of overrides via the public API
        ConverterOptions converterOptions = readOptions.getConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = converterOptions.getConverterOverrides();
        // Expected key uses wrapper classes (Integer.class, String.class)
        Converter.ConversionPair expectedKey = Converter.pair(Integer.class, String.class);
        assertTrue(overrides.containsKey(expectedKey), "Converter overrides should contain the key for Integer -> String");
        assertSame(mockConvert, overrides.get(expectedKey), "The stored conversion function should be the same instance that was supplied");
    }

    /**
     * Ensure that multiple calls to {@code addConverterOverride} keep all entries
     * and do not overwrite unrelated mappings.
     */
    @Test
    void addConverterOverride_multipleEntriesArePreserved(@Mock Convert<Integer> intToString, @Mock Convert<Long> longToDouble) {
        // First mapping
        builder.addConverterOverride(int.class, String.class, intToString);
        // Second mapping (different source/target)
        builder.addConverterOverride(Long.class, Double.class, longToDouble);
        ReadOptions readOptions = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = readOptions.getConverterOptions().getConverterOverrides();
        Converter.ConversionPair key1 = Converter.pair(Integer.class, String.class);
        Converter.ConversionPair key2 = Converter.pair(Long.class, Double.class);
        assertEquals(2, overrides.size(), "Exactly two converter overrides should be present");
        assertSame(intToString, overrides.get(key1), "First conversion function should be stored correctly");
        assertSame(longToDouble, overrides.get(key2), "Second conversion function should be stored correctly");
    }

    /**
     * Verify that passing a null conversion function results in a {@code NullPointerException}
     * (the builder does not guard against null, so the map will reject it).
     */
    @Test
    void addConverterOverride_nullConversionFunction_throwsException() {
        assertThrows(NullPointerException.class, () -> builder.addConverterOverride(Integer.class, String.class, null));
    }

    @ParameterizedTest(name = "[{index}] source={0}, target={1}")
    @MethodSource("validConversionProvider")
    void addConverterOverride_registersCorrectKeyAndValue(Class<?> source, Class<?> target, Convert<?> conversionFunction, Class<?> expectedSource, Class<?> expectedTarget) {
        // Act – the builder should return itself for fluent usage
        ReadOptionsBuilder returned = builder.addConverterOverride(source, target, conversionFunction);
        assertSame(builder, returned, "Method must return the same builder instance for chaining");
        // Build and fetch the map
        ReadOptions readOptions = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = getOverrides(readOptions);
        // Expected map key (wrapper types)
        Converter.ConversionPair expectedKey = Converter.pair(expectedSource, expectedTarget);
        assertTrue(overrides.containsKey(expectedKey), () -> "Overrides map should contain key " + expectedKey);
        assertSame(conversionFunction, overrides.get(expectedKey), "Stored conversion function must be the exact instance supplied");
    }

    @Test
    void addConverterOverride_nullSource_throwsNullPointerException() {
        Convert<Object> dummy = identityConvert();
        assertThrows(NullPointerException.class, () -> builder.addConverterOverride(null, Double.class, dummy), "Null source class should cause NPE from ClassUtilities.toPrimitiveWrapperClass");
    }

    @Test
    void addConverterOverride_nullTarget_throwsNullPointerException() {
        Convert<Object> dummy = identityConvert();
        assertThrows(NullPointerException.class, () -> builder.addConverterOverride(Integer.class, null, dummy), "Null target class should cause NPE from ClassUtilities.toPrimitiveWrapperClass");
    }

    @Test
    void addConverterOverride_nullSourceAndTarget_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.addConverterOverride(null, null, null), "Null source triggers NPE before target is processed");
    }

    @Test
    void addConverterOverride_nullConversionFunction_isStoredAsNull() {
        // Act – store a null conversion function
        builder.addConverterOverride(Integer.class, Double.class, null);
        ReadOptions readOptions = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = getOverrides(readOptions);
        Converter.ConversionPair key = Converter.pair(Integer.class, Double.class);
        assertTrue(overrides.containsKey(key), "Map must contain the key even when value is null");
        assertNull(overrides.get(key), "Stored value for the key should be null");
    }

    @Test
    void addConverterOverride_duplicateKey_secondCallOverridesFirst() {
        // A → B
        Convert<Object> first = (o, c) -> ((Number) o).doubleValue();
        // A → B (different impl)
        Convert<Object> second = (o, c) -> 0.0;
        // First insertion
        builder.addConverterOverride(int.class, Double.class, first);
        // Second insertion – same logical key (Integer, Double)
        builder.addConverterOverride(Integer.class, double.class, second);
        ReadOptions readOptions = builder.build();
        Map<Converter.ConversionPair, Convert<?>> overrides = getOverrides(readOptions);
        Converter.ConversionPair key = Converter.pair(Integer.class, Double.class);
        assertEquals(1, overrides.size(), "Only one entry should exist for the duplicate key");
        assertSame(second, overrides.get(key), "The second conversion function must replace the first");
    }
}
