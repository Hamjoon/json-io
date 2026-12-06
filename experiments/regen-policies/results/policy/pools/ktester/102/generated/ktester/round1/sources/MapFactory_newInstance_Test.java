package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapFactory_newInstance_Test {

    /**
     * Class under test
     */
    private MapFactory mapFactory;

    /**
     * Dependencies – they are not used by the implementation but are required by the signature
     */
    @Mock
    private JsonObject mockJsonObject;

    @Mock
    private Resolver mockResolver;

    /**
     * Simple concrete subclass of {@link HashMap} used to verify that any
     * concrete class implementing {@link Map} (but not {@link SortedMap})
     * results in a {@link LinkedHashMap}.
     */
    private static class MyHashMap extends HashMap<Object, Object> {
        // No additional behaviour – just a distinct type for testing.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        mapFactory = new MapFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps GC and makes test intent explicit.
        mapFactory = null;
    }

    /**
     * Provides all successful creation scenarios.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the class to pass to {@code newInstance}</li>
     *   <li>the concrete {@link Map} implementation expected</li>
     *   <li>a human‑readable description (used as test name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideSuccessCases() {
        return Stream.of(// NavigableMap interface itself – first branch
        Arguments.of(NavigableMap.class, TreeMap.class, "NavigableMap interface should yield TreeMap"), // SortedMap interface – second branch
        Arguments.of(SortedMap.class, TreeMap.class, "SortedMap interface should yield TreeMap"), // Map interface – third branch
        Arguments.of(Map.class, LinkedHashMap.class, "Map interface should yield LinkedHashMap"), // Concrete NavigableMap implementation (TreeMap)
        Arguments.of(TreeMap.class, TreeMap.class, "TreeMap class implements NavigableMap → TreeMap"), // UnmodifiableSortedMap (SortedMap but not NavigableMap)
        Arguments.of(Collections.unmodifiableSortedMap(new TreeMap<>()).getClass(), TreeMap.class, "UnmodifiableSortedMap should fall through to SortedMap branch → TreeMap"), // HashMap (plain Map)
        Arguments.of(HashMap.class, LinkedHashMap.class, "HashMap implements Map but not SortedMap → LinkedHashMap"), // AbstractMap (abstract class implementing Map)
        Arguments.of(AbstractMap.class, LinkedHashMap.class, "AbstractMap should still produce LinkedHashMap"), // Custom subclass of HashMap
        Arguments.of(MyHashMap.class, LinkedHashMap.class, "MyHashMap (subclass of HashMap) → LinkedHashMap"), // ConcurrentSkipListMap implements NavigableMap
        Arguments.of(ConcurrentSkipListMap.class, TreeMap.class, "ConcurrentSkipListMap implements NavigableMap → TreeMap"));
    }

    /**
     * Provides all exception scenarios.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the class to pass to {@code newInstance}</li>
     *   <li>the expected exception type</li>
     *   <li>optional message fragment to verify (null if not needed)</li>
     *   <li>a description for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Class that does not implement any Map interface
        Arguments.of(Set.class, JsonIoException.class, "MapFactory handed Class for which it was not expecting", "Set.class → JsonIoException"), // Plain Object class
        Arguments.of(Object.class, JsonIoException.class, "MapFactory handed Class for which it was not expecting", "Object.class → JsonIoException"), // Primitive type
        Arguments.of(int.class, JsonIoException.class, "MapFactory handed Class for which it was not expecting", "int primitive → JsonIoException"), // Array type
        Arguments.of(String[].class, JsonIoException.class, "MapFactory handed Class for which it was not expecting", "String[] array → JsonIoException"), // Null class – NPE occurs before our own JsonIoException
        Arguments.of(null, NullPointerException.class, null, "null class → NullPointerException"));
    }

    @Test
    void newInstance_givenNavigableMapClass_returnsTreeMap() {
        // GIVEN
        Class<?> targetClass = NavigableMap.class;
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertTrue(result instanceof TreeMap, "Expected a TreeMap for NavigableMap.class");
    }

    @Test
    void newInstance_givenSortedMapClass_returnsTreeMap() {
        // GIVEN
        Class<?> targetClass = SortedMap.class;
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertTrue(result instanceof TreeMap, "Expected a TreeMap for SortedMap.class");
    }

    @Test
    void newInstance_givenMapClass_returnsLinkedHashMap() {
        // GIVEN
        Class<?> targetClass = Map.class;
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertTrue(result instanceof LinkedHashMap, "Expected a LinkedHashMap for Map.class");
    }

    @Test
    void newInstance_givenUnsupportedClass_throwsJsonIoException() {
        // GIVEN
        // Set is not a Map, NavigableMap or SortedMap
        Class<?> targetClass = Set.class;
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> mapFactory.newInstance(targetClass, mockJsonObject, mockResolver));
        assertTrue(ex.getMessage().contains("MapFactory handed Class for which it was not expecting"), "Exception message should indicate unexpected class");
        assertTrue(ex.getMessage().contains(targetClass.getName()), "Exception message should contain the offending class name");
    }

    /**
     * Parameterized test for all inputs that should result in a concrete {@link Map}
     * implementation (either {@link TreeMap} or {@link LinkedHashMap}).
     *
     * @param targetClass   the {@code Class<?>} supplied to {@code newInstance}
     * @param expectedClass the concrete {@link Map} implementation we expect
     * @param description   a short description of the scenario (used for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessCases")
    void newInstance_successfulCreation(Class<?> targetClass, Class<?> expectedClass, String description) {
        // WHEN
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertTrue(expectedClass.isInstance(result), () -> String.format("Expected instance of %s but got %s", expectedClass.getSimpleName(), result.getClass().getSimpleName()));
    }

    /**
     * Parameterized test for inputs that must cause an exception.
     *
     * @param targetClass          the {@code Class<?>} supplied to {@code newInstance}
     * @param expectedException    the type of exception we expect
     * @param expectedMessagePart  a fragment that should appear in the exception message (null if not applicable)
     * @param description          a short description of the scenario
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideExceptionCases")
    void newInstance_exceptionCases(Class<?> targetClass, Class<? extends Throwable> expectedException, String expectedMessagePart, String description) {
        // WHEN / THEN
        Throwable thrown = assertThrows(expectedException, () -> mapFactory.newInstance(targetClass, mockJsonObject, mockResolver), () -> "Expected " + expectedException.getSimpleName() + " for class: " + targetClass);
        if (expectedMessagePart != null) {
            assertTrue(thrown.getMessage().contains(expectedMessagePart), () -> "Exception message should contain '" + expectedMessagePart + "' but was: " + thrown.getMessage());
        }
    }
}
