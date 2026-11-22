package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapFactory_newInstance_Test {

    private MapFactory mapFactory;

    @Mock
    private JsonObject mockJsonObject;

    @Mock
    private Resolver mockResolver;

    @BeforeEach
    void setupBeforeEach() {
        mapFactory = new MapFactory();
        // Mockito will inject mocks for JsonObject and Resolver.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        mapFactory = null;
    }

    /* -----------------------------------------------------------
     * Success cases – parameterized to avoid duplication
     * ----------------------------------------------------------- */
    private static Stream<Arguments> successCases() {
        return Stream.of(Arguments.of(NavigableMap.class, TreeMap.class, "When the supplied class implements NavigableMap, the factory should return a new TreeMap instance."), Arguments.of(SortedMap.class, TreeMap.class, "When the supplied class implements SortedMap (but not NavigableMap), the factory should still return a new TreeMap instance."), Arguments.of(Map.class, LinkedHashMap.class, "When the supplied class implements Map (but not SortedMap/NavigableMap), the factory should return a new LinkedHashMap instance."));
    }

    /* -----------------------------------------------------------
     * Tests
     * ----------------------------------------------------------- */
    @Test
    void newInstance_givenNavigableMapClass_returnsTreeMap() {
        // GIVEN
        Class<?> targetClass = NavigableMap.class;
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof TreeMap, "NavigableMap should be instantiated as TreeMap");
    }

    @Test
    void newInstance_givenSortedMapClass_returnsTreeMap() {
        // GIVEN
        Class<?> targetClass = SortedMap.class;
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof TreeMap, "SortedMap should be instantiated as TreeMap");
    }

    @Test
    void newInstance_givenMapClass_returnsLinkedHashMap() {
        // GIVEN
        Class<?> targetClass = Map.class;
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof LinkedHashMap, "Map should be instantiated as LinkedHashMap");
    }

    @Test
    void newInstance_givenUnsupportedClass_throwsJsonIoException() {
        // GIVEN
        // String is not a Map type
        Class<?> unsupported = String.class;
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> mapFactory.newInstance(unsupported, mockJsonObject, mockResolver));
        assertTrue(ex.getMessage().contains("MapFactory handed Class for which it was not expecting"), "Exception message should indicate unexpected class");
        assertTrue(ex.getMessage().contains(unsupported.getName()), "Exception message should contain the name of the unsupported class");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("successCases")
    void newInstance_success_cases(Class<?> targetClass, Class<?> expectedImpl, String description) {
        // GIVEN – targetClass supplied, JsonObject and Resolver are not used by the implementation
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(expectedImpl.isInstance(result), String.format("%s should be instantiated as %s", targetClass.getSimpleName(), expectedImpl.getSimpleName()));
    }

    @Test
    void newInstance_givenPrimitiveInt_throwsJsonIoException() {
        // GIVEN
        Class<?> primitiveInt = int.class;
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> mapFactory.newInstance(primitiveInt, mockJsonObject, mockResolver));
        assertTrue(ex.getMessage().contains("MapFactory handed Class for which it was not expecting"), "Exception message should indicate unexpected class");
        assertTrue(ex.getMessage().contains(primitiveInt.getName()), "Exception message should contain the name of the primitive type");
    }

    @Test
    void newInstance_givenNullClass_throwsNullPointerException() {
        // GIVEN
        Class<?> nullClass = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mapFactory.newInstance(nullClass, mockJsonObject, mockResolver), "Passing a null Class should result in NullPointerException from isAssignableFrom");
    }
}