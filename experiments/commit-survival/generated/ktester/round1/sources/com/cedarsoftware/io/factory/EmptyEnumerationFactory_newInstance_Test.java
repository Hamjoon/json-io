package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Enumeration;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import com.cedarsoftware.io.reflect.Injector;

@ExtendWith(MockitoExtension.class)
class EmptyEnumerationFactory_newInstance_Test {

    @Mock
    JsonObject // not used by the method, but required by signature
    jsonObject;

    @Mock
    Resolver // not used by the method, but required by signature
    resolver;

    private EmptyEnumerationFactory factory;

    /**
     * Simple concrete {@link Resolver} implementation used for the tests.
     * It supplies the required constructor arguments (all {@code null} for simplicity)
     * and provides no‑op implementations of the abstract methods.
     */
//     private static class DummyResolver extends Resolver {

        DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void assignField(JsonObject jsonObject, Injector injector, Object target) {
            // No‑op – the factory under test never calls this method.
        }

        @Override
        public void traverseArray(JsonObject jsonObject) {
            // No‑op – not needed for these tests.
        }

        @Override
        public void traverseCollection(JsonObject jsonObject) {
            // No‑op – not needed for these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new EmptyEnumerationFactory();
    }

    /**
     * Supplies the argument matrix for {@link #newInstance_returnsEmptyEnumeration_forAllArgumentCombinations}.
     *
     * Each {@link Arguments} entry mirrors a test case from the JSON description.
     */
    private static Stream<Arguments> provideVariousArguments() {
        JsonObject emptyJson = new JsonObject();
        JsonObject populatedJson = new JsonObject();
        return Stream.of(// 1. All arguments null
        arguments(null, null, null), // 2. Non‑null class + empty JsonObject, resolver null
        arguments(String.class, emptyJson, null), // 3. All arguments non‑null (populated JsonObject, mock resolver)
        arguments(Integer.class, populatedJson, mockResolver()), // 4. Primitive type (int)
        arguments(int.class, null, null), // 5. Array class
        arguments(String[].class, emptyJson, mockResolver()), // 6. Interface type
        arguments(java.util.List.class, null, mockResolver()), // 7. Abstract class with populated JsonObject
        arguments(java.util.AbstractList.class, populatedJson, null), // 8. Enum type
        arguments(java.time.DayOfWeek.class, null, null), // 9. Concrete collection class with null args
        arguments(java.util.HashMap.class, null, null), // 10. Different non‑null resolver (mock) with null JsonObject
        arguments(String.class, null, mockResolver()), // 11. Object class with populated JsonObject and mock resolver
        arguments(Object.class, populatedJson, mockResolver()));
    }

    /**
     * Returns a fresh mock {@link Resolver}. The method exists solely to keep the
     * {@code provideVariousArguments} stream concise.
     */
    private static Resolver mockResolver() {
        return new DummyResolver();
    }

    @Test
    void newInstance_shouldReturnSingletonEmptyEnumeration() {
        // GIVEN
        Class<?> targetClass = Object.class;
        // WHEN
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotNull(result, "Factory should never return null");
        assertTrue(result instanceof Enumeration, "Result must be an Enumeration");
        Enumeration<?> enumeration = (Enumeration<?>) result;
        // The enumeration should be the same singleton instance used by Collections.emptyEnumeration()
        assertSame(Collections.emptyEnumeration(), enumeration, "Factory should return the Collections.emptyEnumeration singleton");
        // It must have no elements
        assertFalse(enumeration.hasMoreElements(), "Empty enumeration should have no elements");
        // Accessing nextElement should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, enumeration::nextElement, "Calling nextElement on an empty enumeration should throw NoSuchElementException");
    }

    /**
     * Verifies that the factory always returns the same empty {@link Enumeration} instance,
     * regardless of the supplied arguments.
     *
     * The test is parameterised with a wide range of class / JsonObject / Resolver combinations
     * taken from the supplied JSON test matrix.
     */
    @ParameterizedTest(name = "[{index}] c={0}, jObj={1}, resolver={2}")
    @MethodSource("provideVariousArguments")
    void newInstance_returnsEmptyEnumeration_forAllArgumentCombinations(Class<?> c, JsonObject jObj, Resolver resolver) {
        // WHEN
        Object result = factory.newInstance(c, jObj, resolver);
        // THEN – basic contract
        assertNotNull(result, "Factory must never return null");
        assertTrue(result instanceof Enumeration, "Result must be an Enumeration");
        Enumeration<?> enumeration = (Enumeration<?>) result;
        // The enumeration must be the well‑known singleton from Collections
        assertSame(Collections.emptyEnumeration(), enumeration, "Factory should return Collections.emptyEnumeration() singleton");
        // It must contain no elements
        assertFalse(enumeration.hasMoreElements(), "Empty enumeration should report no more elements");
        // And calling nextElement() must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, enumeration::nextElement, "Calling nextElement() on an empty enumeration should throw NoSuchElementException");
    }

    /**
     * Verifies that two successive calls with identical arguments return the exact same
     * {@link Enumeration} instance (the singleton from {@link Collections#emptyEnumeration()}).
     */
    @Test
    void newInstance_twoSuccessiveCallsReturnSameSingleton() {
        // GIVEN
        Class<?> targetClass = Object.class;
        JsonObject jObj = null;
        Resolver r = null;
        // WHEN – first call
        Object first = factory.newInstance(targetClass, jObj, r);
        // AND – second call
        Object second = factory.newInstance(targetClass, jObj, r);
        // THEN
        assertSame(first, second, "Two successive invocations with the same arguments must return the same instance");
    }

    /**
     * Confirms that the singleton is global – different argument combinations still yield the
     * same instance.
     */
    @Test
    void newInstance_differentArgumentCombinationsYieldSameSingleton() {
        // First combination
        Object resultA = factory.newInstance(String.class, null, null);
        // Second combination (different class, non‑null resolver)
        Object resultB = factory.newInstance(Integer.class, new JsonObject(), mockResolver());
        // Third combination (primitive type)
        Object resultC = factory.newInstance(int.class, null, null);
        // All must be the same singleton instance
        assertSame(resultA, resultB, "Different argument sets must still return the same singleton");
        assertSame(resultA, resultC, "Different argument sets must still return the same singleton");
    }
}