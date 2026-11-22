package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EmptyNavigableSetFactory_newInstance_Test {

    private EmptyNavigableSetFactory factory;

    @Mock
    private Resolver // not used by the method, but required for signature
    resolverMock;

    @Mock
    private JsonObject // not used by the method, but required for signature
    jsonObjectMock;

    @BeforeEach
    void setupBeforeEach() {
        factory = new EmptyNavigableSetFactory();
        // Mockito will automatically initialise the @Mock fields.
    }

    /**
     * Supplies the argument combinations described in the JSON test cases.
     *
     * <ul>
     *   <li>Standard non‑null class, non‑null JsonObject, {@code null} resolver.</li>
     *   <li>All arguments {@code null}.</li>
     *   <li>Different class type with a mocked Resolver.</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterised test
     */
    Stream<Arguments> returnValueProvider() {
        return Stream.of(// case 1 – typical call
        Arguments.of(String.class, new JsonObject(), null), // case 2 – everything null
        Arguments.of(null, null, null), // case 3 – different class + mocked resolver
        Arguments.of(ArrayList.class, new JsonObject(), resolverMock));
    }

    @Test
    void newInstance_returnsEmptyNavigableSet() {
        // GIVEN
        // any class, not used by the implementation
        Class<?> dummyClass = Object.class;
        // WHEN
        Object result = factory.newInstance(dummyClass, jsonObjectMock, resolverMock);
        // THEN
        assertTrue(result instanceof NavigableSet, "Result should be a NavigableSet");
        @SuppressWarnings("unchecked")
        NavigableSet<Object> set = (NavigableSet<Object>) result;
        assertTrue(set.isEmpty(), "Set should be empty");
        assertEquals(0, set.size(), "Size must be zero");
    }

    @Test
    void newInstance_returnsImmutableSet() {
        // GIVEN
        Class<?> dummyClass = Object.class;
        // WHEN
        Object result = factory.newInstance(dummyClass, jsonObjectMock, resolverMock);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> set = (NavigableSet<Object>) result;
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> set.add(new Object()), "Empty set must be immutable (add should throw)");
        assertThrows(UnsupportedOperationException.class, () -> set.remove(new Object()), "Empty set must be immutable (remove should throw)");
    }

    @Test
    void newInstance_returnsSingletonInstance() {
        // GIVEN
        Class<?> dummyClass = Object.class;
        // WHEN
        Object first = factory.newInstance(dummyClass, jsonObjectMock, resolverMock);
        Object second = factory.newInstance(dummyClass, jsonObjectMock, resolverMock);
        // THEN
        assertSame(first, second, "Collections.emptyNavigableSet() should return the same singleton instance");
        // Additionally verify that the returned instance is exactly the one from Collections
        assertSame(Collections.emptyNavigableSet(), first, "Returned set should be Collections.emptyNavigableSet()");
    }

    /**
     * Parameterised test that exercises the factory with a variety of argument
     * combinations (including {@code null} values) as described in the supplied
     * JSON test case group “Return value correctness”.
     */
    @ParameterizedTest(name = "[{index}] c={0}, jObj={1}, resolver={2}")
    @MethodSource("returnValueProvider")
    void newInstance_returnsEmptyNavigableSet_givenVariousInputs(Class<?> c, JsonObject jObj, Resolver resolver) {
        // WHEN
        Object result = factory.newInstance(c, jObj, resolver);
        // THEN – the result must be the canonical empty NavigableSet
        assertTrue(result instanceof NavigableSet, "Result should be a NavigableSet regardless of input arguments");
        @SuppressWarnings("unchecked")
        NavigableSet<Object> set = (NavigableSet<Object>) result;
        assertTrue(set.isEmpty(), "Returned set must be empty");
        assertEquals(0, set.size(), "Returned set size must be zero");
        assertSame(Collections.emptyNavigableSet(), set, "Factory must return the singleton instance from Collections");
    }
}
