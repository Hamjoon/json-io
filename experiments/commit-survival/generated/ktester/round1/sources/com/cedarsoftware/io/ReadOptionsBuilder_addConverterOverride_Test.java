package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Convert;
import org.junit.jupiter.api.*;
import java.util.AbstractMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addConverterOverride_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    /**
     * Supplies all non‑exceptional test cases from the JSON specification.
     */
    private static Stream<Arguments> successfulCases() {
        // identity conversion – simply returns the source object
        Convert<Object> identity = (src, target) -> src;
        return Stream.of(// primitive source & target – convert Integer to Long (as Object)
        Arguments.of(int.class, long.class, (Convert<Object>) (src, target) -> ((Integer) src).longValue(), Integer.class, Long.class), // already‑wrapper classes
        Arguments.of(Integer.class, Long.class, identity, Integer.class, Long.class), // primitive source, wrapper target – convert Integer to Long (as Object)
        Arguments.of(int.class, Long.class, (Convert<Object>) (src, target) -> ((Integer) src).longValue(), Integer.class, Long.class), // wrapper source, primitive target
        Arguments.of(Integer.class, long.class, (Convert<Object>) (src, target) -> ((Integer) src).longValue(), Integer.class, Long.class), // String → Integer (length)
        Arguments.of(String.class, Integer.class, (Convert<Object>) (src, target) -> Integer.valueOf(((String) src).length()), String.class, Integer.class), // boolean → char (as Character)
        Arguments.of(boolean.class, char.class, (Convert<Object>) (src, target) -> (char) (((Boolean) src) ? 1 : 0), Boolean.class, Character.class), // identity with wrappers
        Arguments.of(Integer.class, Integer.class, identity, Integer.class, Integer.class), // double → Double (multiply)
        Arguments.of(double.class, Double.class, (Convert<Object>) (src, target) -> ((Double) src) * 2.0, Double.class, Double.class), // Float → float (unbox)
        Arguments.of(Float.class, float.class, (Convert<Object>) (src, target) -> ((Float) src).floatValue(), Float.class, Float.class), // Long → String
        Arguments.of(Long.class, String.class, (Convert<Object>) (src, target) -> ((Long) src).toString(), Long.class, String.class));
    }

    /**
     * Supplies the combinations where at least one argument is {@code null}.
     */
    private static Stream<Arguments> nullArgumentCases() {
        Convert<Object> dummy = (src, target) -> src;
        return Stream.of(// source null
        Arguments.of(null, Long.class, dummy), // target null
        Arguments.of(Integer.class, null, dummy), // conversion function null
        Arguments.of(Integer.class, Long.class, null), // all three null
        Arguments.of(null, null, null), // source null + conversion null
        Arguments.of(null, Long.class, null), // target null + conversion null
        Arguments.of(Integer.class, null, null), // source null + target null + conversion non‑null
        Arguments.of(null, null, dummy));
    }

    @Test
    void addConverterOverride_storesMappingWithWrapperClasses() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Convert<Object> mockConvert = (Convert<Object>) (source, target) -> "converted";
        // WHEN
        builder.addConverterOverride(int.class, String.class, mockConvert);
        ReadOptions readOptions = builder.build();
        // THEN
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = getOverrides(internal);
        // The primitive int should have been converted to its wrapper Integer
        Map.Entry<Class<?>, Class<?>> expectedKey = new AbstractMap.SimpleImmutableEntry<>(Integer.class, String.class);
        Assertions.assertTrue(overrides.containsKey(expectedKey), "Converter override map should contain the wrapper key");
        Assertions.assertSame(mockConvert, overrides.get(expectedKey), "Stored conversion function should be the one supplied");
    }

    @Test
    void addConverterOverride_allowsNonPrimitiveClasses() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Convert<Object> mockConvert = (Convert<Object>) (source, target) -> 42;
        // WHEN
        builder.addConverterOverride(Long.class, Integer.class, mockConvert);
        ReadOptions readOptions = builder.build();
        // THEN
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = getOverrides(internal);
        Map.Entry<Class<?>, Class<?>> expectedKey = new AbstractMap.SimpleImmutableEntry<>(Long.class, Integer.class);
        Assertions.assertTrue(overrides.containsKey(expectedKey), "Converter override map should contain the supplied key");
        Assertions.assertSame(mockConvert, overrides.get(expectedKey), "Stored conversion function should be the one supplied");
    }

    /**
     * Parameterised test that verifies the map contains the expected key (with wrappers) and the exact
     * {@link Convert} instance supplied.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1}")
    @MethodSource("successfulCases")
    void addConverterOverride_successful(Class<?> source, Class<?> target, Convert<?> conversionFunction, Class<?> expectedSource, Class<?> expectedTarget) {
        // WHEN
        builder.addConverterOverride(source, target, conversionFunction);
        ReadOptions readOptions = builder.build();
        // THEN
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = getOverrides(internal);
        Map.Entry<Class<?>, Class<?>> expectedKey = new AbstractMap.SimpleImmutableEntry<>(expectedSource, expectedTarget);
        Assertions.assertTrue(overrides.containsKey(expectedKey), () -> "Map should contain entry for key (" + expectedSource + ", " + expectedTarget + ")");
        Assertions.assertSame(conversionFunction, overrides.get(expectedKey), "Stored conversion function must be the exact instance supplied");
    }

    /**
     * Verifies that a later call with the same source/target pair overwrites the previous conversion function.
     */
    @Test
    void addConverterOverride_overwritesExistingEntry() {
        // GIVEN
        Convert<Object> first = (src, target) -> ((Integer) src) + 1;
        Convert<Object> second = (src, target) -> ((Integer) src) + 2;
        // first insertion
        builder.addConverterOverride(Integer.class, Long.class, first);
        // second insertion with same key
        builder.addConverterOverride(Integer.class, Long.class, second);
        ReadOptions readOptions = builder.build();
        // THEN
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = getOverrides(internal);
        Map.Entry<Class<?>, Class<?>> key = new AbstractMap.SimpleImmutableEntry<>(Integer.class, Long.class);
        Assertions.assertEquals(second, overrides.get(key), "The second conversion function should replace the first one for the same key");
    }

    /**
     * After adding a series of distinct overrides, the internal map should contain the expected number of entries.
     */
    @Test
    void addConverterOverride_accumulatesDistinctEntries() {
        // Add 12 distinct entries (the test data set contains 12 unique source/target pairs)
        builder.addConverterOverride(int.class, long.class, (Convert<Object>) (src, target) -> ((Integer) src).toString());
        builder.addConverterOverride(Integer.class, Long.class, (Convert<Object>) (src, target) -> src);
        builder.addConverterOverride(Long.class, Integer.class, (Convert<Object>) (src, target) -> 42);
        builder.addConverterOverride(boolean.class, char.class, (Convert<Object>) (src, target) -> (char) (((Boolean) src) ? 1 : 0));
        builder.addConverterOverride(String.class, Integer.class, (Convert<Object>) (src, target) -> ((String) src).length());
        builder.addConverterOverride(double.class, Double.class, (Convert<Object>) (src, target) -> ((Double) src) * 2);
        builder.addConverterOverride(Float.class, float.class, (Convert<Object>) (src, target) -> ((Float) src).floatValue());
        builder.addConverterOverride(Long.class, String.class, (Convert<Object>) (src, target) -> ((Long) src).toString());
        builder.addConverterOverride(short.class, Short.class, (Convert<Object>) (src, target) -> src);
        builder.addConverterOverride(byte.class, Byte.class, (Convert<Object>) (src, target) -> src);
        builder.addConverterOverride(char.class, Character.class, (Convert<Object>) (src, target) -> src);
        builder.addConverterOverride(boolean.class, Boolean.class, (Convert<Object>) (src, target) -> src);
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = getOverrides(internal);
        Assertions.assertEquals(12, overrides.size(), "After adding 12 distinct overrides the map size should be 12");
    }

    @ParameterizedTest(name = "[{index}] source={0}, target={1}, conversion={2}")
    @MethodSource("nullArgumentCases")
    void addConverterOverride_nullArgumentsThrowNPE(Class<?> source, Class<?> target, Convert<?> conversion) {
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> builder.addConverterOverride(source, target, conversion), "Calling addConverterOverride with any null argument must throw NullPointerException");
    }

    /**
     * Helper to obtain the internal map that stores the overrides.
     */
    @SuppressWarnings("unchecked")
    private static Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getOverrides(ReadOptionsBuilder.DefaultReadOptions internal) {
        try {
            // DefaultReadOptions has a field named "converterOptions"
            Field optField = internal.getClass().getDeclaredField("converterOptions");
            optField.setAccessible(true);
            Object converterOptions = optField.get(internal);
            // DefaultConverterOptions has a field named "converterOverrides"
            Field mapField = converterOptions.getClass().getDeclaredField("converterOverrides");
            mapField.setAccessible(true);
            return (Map<Map.Entry<Class<?>, Class<?>>, Convert<?>>) mapField.get(converterOptions);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
