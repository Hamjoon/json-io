package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapResolver_readWithFactoryIfExists_Test {

    /**
     * Mocked dependencies required by {@link MapResolver}'s constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * Instance of a concrete subclass that makes the protected method accessible.
     */
    private TestableMapResolver resolver;

    /**
     * Concrete subclass that makes the protected method public for testing.
     */
    private static class TestableMapResolver extends MapResolver {

        TestableMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Public wrapper for the protected method under test.
         */
        public Object invokeReadWithFactoryIfExists(Object o, Class<?> compType) {
            return super.readWithFactoryIfExists(o, compType);
        }
    }

    /**
     * Simple user‑defined classes used in a few test cases.
     */
    public static class CustomDummy {
        /* no behaviour needed */
    }

    public static class BaseDummy {
        /* no behaviour needed */
    }

    public static class SubDummy extends BaseDummy {
        /* no behaviour needed */
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete resolver using the mocked collaborators.
        resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * Provides a stream of arguments covering all test cases described in the JSON spec.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the object to pass as the first parameter {@code o}</li>
     *   <li>the {@code Class<?>} to pass as the second parameter {@code compType}</li>
     *   <li>a textual description (used only for readability in test reports)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> readWithFactoryIfExistsArguments() {
        return Stream.of(// ----- group: readWithFactoryIfExists always returns null -----
        org.junit.jupiter.params.provider.Arguments.of(null, null, "Both arguments are null; method should safely return null without throwing."), org.junit.jupiter.params.provider.Arguments.of("simple string", String.class, "Non‑null object and matching class; method still returns null."), org.junit.jupiter.params.provider.Arguments.of(new HashMap<>(), Map.class, "A map instance with Map.class as component type; expected null per implementation."), org.junit.jupiter.params.provider.Arguments.of(new ArrayList<>(), List.class, "A collection instance with List.class; method should ignore and return null."), org.junit.jupiter.params.provider.Arguments.of(42, Integer.class, "Primitive wrapper value with its class; method still returns null."), org.junit.jupiter.params.provider.Arguments.of(new Date(), Date.class, "Date object with Date.class; verifies that no special handling occurs."), org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("123.45"), BigDecimal.class, "BigDecimal instance; confirms method returns null for numeric types."), org.junit.jupiter.params.provider.Arguments.of(new CustomDummy(), CustomDummy.class, "User‑defined class instance; method should still return null."), // ----- group: readWithFactoryIfExists edge cases -----
        org.junit.jupiter.params.provider.Arguments.of(null, String.class, "Object is null while component type is a concrete class; method should still return null without NPE."), org.junit.jupiter.params.provider.Arguments.of("non‑null string", null, "Non‑null object with a null component type; method must ignore the type and return null."), org.junit.jupiter.params.provider.Arguments.of(new TreeMap<>(), SortedMap.class, "A SortedMap implementation with its interface as component type; verifies that no special handling is added."), org.junit.jupiter.params.provider.Arguments.of(new ConcurrentHashMap<>(), Map.class, "ConcurrentHashMap instance with Map.class; ensures thread‑safe map types are also ignored."), org.junit.jupiter.params.provider.Arguments.of(new ArrayList<>(), Collection.class, "A collection instance with a super‑interface type; confirms that inheritance does not affect the null return."), org.junit.jupiter.params.provider.Arguments.of(new HashMap<>(), AbstractMap.class, "Map instance with an abstract superclass as component type; method should still return null."), org.junit.jupiter.params.provider.Arguments.of(new int[] { 1, 2, 3 }, int[].class, "Primitive array object with matching array class; verifies that array types are not treated specially."), org.junit.jupiter.params.provider.Arguments.of(LocalDate.now(), java.time.temporal.Temporal.class, "Java 8 date‑time object with a super‑interface; ensures newer API types are ignored."), org.junit.jupiter.params.provider.Arguments.of(DayOfWeek.MONDAY, Enum.class, "Enum constant with Enum.class as component type; confirms enums do not trigger factory logic."), org.junit.jupiter.params.provider.Arguments.of(new SubDummy(), BaseDummy.class, "Subclass instance with its superclass as component type; tests inheritance hierarchy handling."));
    }

    @Test
    void readWithFactoryIfExists_returnsNull_whenBothArgumentsAreNull() {
        Object result = resolver.invokeReadWithFactoryIfExists(null, null);
        assertNull(result, "Expected null when both arguments are null");
    }

    @Test
    void readWithFactoryIfExists_returnsNull_whenObjectIsNonNullAndCompTypeIsNull() {
        Object dummy = new Object();
        Object result = resolver.invokeReadWithFactoryIfExists(dummy, null);
        assertNull(result, "Expected null when compType is null");
    }

    @Test
    void readWithFactoryIfExists_returnsNull_whenObjectIsNullAndCompTypeIsNonNull() {
        Class<?> dummyClass = String.class;
        Object result = resolver.invokeReadWithFactoryIfExists(null, dummyClass);
        assertNull(result, "Expected null when object is null");
    }

    @Test
    void readWithFactoryIfExists_returnsNull_forArbitraryNonNullArguments() {
        Object dummyObject = new java.util.HashMap<>();
        Class<?> dummyClass = java.util.Map.class;
        Object result = resolver.invokeReadWithFactoryIfExists(dummyObject, dummyClass);
        assertNull(result, "Expected null for arbitrary non‑null arguments");
    }

    /**
     * Parameterized test that iterates over all supplied argument combinations and asserts that
     * {@link MapResolver#readWithFactoryIfExists(Object, Class)} always returns {@code null}.
     *
     * @param o          the object to pass as the first argument
     * @param compType   the class to pass as the second argument
     * @param description textual description of the case (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("readWithFactoryIfExistsArguments")
    void readWithFactoryIfExists_alwaysReturnsNull(Object o, Class<?> compType, String description) {
        // Act
        Object result = resolver.invokeReadWithFactoryIfExists(o, compType);
        // Assert
        assertNull(result, "Method should return null for case: " + description);
    }
}
