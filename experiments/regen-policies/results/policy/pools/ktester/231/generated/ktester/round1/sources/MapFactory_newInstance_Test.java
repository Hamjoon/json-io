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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapFactory_newInstance_Test {

    private MapFactory mapFactory;

    @Mock
    private JsonObject // not used by the method but required as a parameter
    mockJsonObject;

    @Mock
    private Resolver // not used by the method but required as a parameter
    mockResolver;

    /**
     * Custom subclass of {@link TreeMap} used to verify that the factory does
     * not return the subclass itself but a fresh {@link TreeMap} instance.
     */
    static class MyTreeMap extends TreeMap<Object, Object> {

        private static final long serialVersionUID = 1L;
        // No additional behaviour – just a distinct type.
    }

    @BeforeEach
    void setupBeforeEach() {
        mapFactory = new MapFactory();
    }

    /**
     * Supplies the successful test matrix.
     *
     * <ul>
     *   <li>{@link TreeMap} implements {@link NavigableMap} → {@link TreeMap}</li>
     *   <li>{@link SortedMap} (interface) → {@link TreeMap}</li>
     *   <li>{@link HashMap} → {@link LinkedHashMap}</li>
     *   <li>{@link ConcurrentSkipListMap} implements {@link NavigableMap} → {@link TreeMap}</li>
     *   <li>{@link ConcurrentHashMap} → {@link LinkedHashMap}</li>
     *   <li>{@link LinkedHashMap} → {@link LinkedHashMap}</li>
     *   <li>{@link ConcurrentMap} (interface) → {@link LinkedHashMap}</li>
     *   <li>Custom subclass {@code MyTreeMap} (extends {@link TreeMap}) → {@link TreeMap}</li>
     * </ul>
     *
     * @return a stream of arguments for the success test
     */
    private static Stream<Arguments> provideClassesForSuccess() {
        return Stream.of(// NavigableMap branch – concrete class
        Arguments.of(TreeMap.class, TreeMap.class), // SortedMap branch – interface
        Arguments.of(SortedMap.class, TreeMap.class), // Map branch – generic HashMap
        Arguments.of(HashMap.class, LinkedHashMap.class), // NavigableMap branch – concurrent implementation
        Arguments.of(ConcurrentSkipListMap.class, TreeMap.class), // Map branch – concurrent hash map
        Arguments.of(ConcurrentHashMap.class, LinkedHashMap.class), // Map branch – LinkedHashMap itself
        Arguments.of(LinkedHashMap.class, LinkedHashMap.class), // Map branch – ConcurrentMap interface
        Arguments.of(ConcurrentMap.class, LinkedHashMap.class), // Custom subclass of TreeMap (still NavigableMap)
        Arguments.of(MyTreeMap.class, TreeMap.class));
    }

    /**
     * Supplies the exception test matrix.
     *
     * <ul>
     *   <li>{@link String} – does not implement any map interface → {@link JsonIoException}</li>
     *   <li>{@code null} – leads to {@link NullPointerException} because {@code isAssignableFrom}
     *       is invoked on a {@code null} reference.</li>
     * </ul>
     *
     * @return a stream of arguments for the exception test
     */
    private static Stream<Arguments> provideClassesForException() {
        return Stream.of(Arguments.of(String.class, JsonIoException.class), Arguments.of(null, NullPointerException.class));
    }

    @Test
    void newInstance_whenClassIsNavigableMap_returnsTreeMap() {
        // given
        Class<?> targetClass = NavigableMap.class;
        // when
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // then
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof TreeMap, "Result should be a TreeMap for NavigableMap");
    }

    @Test
    void newInstance_whenClassIsSortedMap_returnsTreeMap() {
        // given
        Class<?> targetClass = SortedMap.class;
        // when
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // then
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof TreeMap, "Result should be a TreeMap for SortedMap");
    }

    @Test
    void newInstance_whenClassIsMap_returnsLinkedHashMap() {
        // given
        Class<?> targetClass = Map.class;
        // when
        Object result = mapFactory.newInstance(targetClass, mockJsonObject, mockResolver);
        // then
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof LinkedHashMap, "Result should be a LinkedHashMap for Map");
    }

    @Test
    void newInstance_whenClassIsUnsupported_throwsJsonIoException() {
        // given
        // List is not a Map, SortedMap or NavigableMap
        Class<?> targetClass = List.class;
        // when / then
        JsonIoException ex = assertThrows(JsonIoException.class, () -> mapFactory.newInstance(targetClass, mockJsonObject, mockResolver));
        assertTrue(ex.getMessage().contains("MapFactory handed Class for which it was not expecting"), "Exception message should indicate unexpected class");
    }

    /**
     * Verifies that the factory returns the correct concrete {@link Map}
     * implementation for a variety of input classes.
     *
     * @param inputClass    the class supplied to {@code newInstance}
     * @param expectedClass the concrete map class we expect to receive
     */
    @ParameterizedTest(name = "{index} => inputClass={0}, expected={1}")
    @MethodSource("provideClassesForSuccess")
    void newInstance_returnsExpectedMapImplementation(Class<?> inputClass, Class<?> expectedClass) {
        // when
        Object result = mapFactory.newInstance(inputClass, mockJsonObject, mockResolver);
        // then
        assertNotNull(result, "Result must not be null");
        assertTrue(expectedClass.isInstance(result), () -> "Result should be an instance of " + expectedClass.getSimpleName() + " for input class " + (inputClass == null ? "null" : inputClass.getName()));
    }

    /**
     * Verifies that the factory throws the correct exception for unsupported
     * input classes or a {@code null} argument.
     *
     * @param inputClass       the class supplied to {@code newInstance}
     * @param expectedException the type of exception we expect
     */
    @ParameterizedTest(name = "{index} => inputClass={0}, expectedException={1}")
    @MethodSource("provideClassesForException")
    void newInstance_throwsExpectedException(Class<?> inputClass, Class<? extends Throwable> expectedException) {
        // when / then
        Throwable thrown = assertThrows(expectedException, () -> mapFactory.newInstance(inputClass, mockJsonObject, mockResolver));
        // additional sanity check on the message for JsonIoException
        if (thrown instanceof JsonIoException) {
            assertTrue(thrown.getMessage().contains("MapFactory handed Class for which it was not expecting"), "Exception message should indicate unexpected class");
        }
    }
}
