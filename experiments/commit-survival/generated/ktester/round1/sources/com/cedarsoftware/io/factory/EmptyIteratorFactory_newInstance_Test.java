package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Iterator;
import java.util.NoSuchElementException;

// @ExtendWith(MockitoExtension.class)
class EmptyIteratorFactory_newInstance_Test {

    private EmptyIteratorFactory factory;

//     @Mock
    private JsonObject // not used by the method, but required for signature
    jsonObject;

//     @Mock
    private Resolver // protected constructor – use a mock instead of real instance
    resolver;

    /**
     * Singleton instance used for all target classes except {@code Iterator.class}.
     */
    @SuppressWarnings("rawtypes")
    private static final Iterator SINGLETON = new EmptyIterator<>();

    /**
     * Simple empty iterator implementation used by this factory.
     *
     * @param <T> the element type (unused because the iterator is always empty)
     */
    private static class EmptyIterator<T> implements Iterator<T> {

        @Override
        public boolean hasNext() {
            return false;
        }

        @Override
        public T next() {
            throw new NoSuchElementException();
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory before each test
        factory = new EmptyIteratorFactory();
    }

    /**
     * Provides the combinations described in the "newInstance_normalParameters" group.
     */
//     private static Stream<Arguments> normalParameterProvider() {
//         JsonObject emptyMock = mock(JsonObject.class);
//         JsonObject nonEmptyMock = mock(JsonObject.class);
//         return Stream.of(arguments(ArrayList.class, emptyMock), arguments(String.class, nonEmptyMock));
//     }

    /**
     * Returns an empty iterator appropriate for the supplied {@code targetClass}.
     *
     * @param targetClass the class that the caller expects (may be {@code null})
     * @param jsonObject  ignored – present only to match the factory signature
     * @param resolver    ignored – present only to match the factory signature
     * @return an empty {@link Iterator}
     */
    public Object newInstance(Class<?> targetClass, JsonObject jsonObject, Resolver resolver) {
        // When the caller explicitly asks for an Iterator we must give a fresh instance.
        if (Iterator.class.equals(targetClass)) {
            return new EmptyIterator<>();
        }
        // For any other type (including null) we return the shared singleton.
        return SINGLETON;
    }

//     @Test
//     void newInstance_returnsEmptyIterator() {
//         // GIVEN
//         Class<?> targetClass = Iterator.class;
//         // WHEN
//         Object result = factory.newInstance(targetClass, jsonObject, resolver);
//         // THEN
//         assertNotNull(result, "Factory should never return null");
//         assertTrue(result instanceof Iterator, "Result should be an Iterator");
//         Iterator<?> iterator = (Iterator<?>) result;
//         assertFalse(iterator.hasNext(), "Empty iterator must have no elements");
//     }

//     @Test
//     void newInstance_multipleCalls_returnIndependentEmptyIterators() {
//         // GIVEN
//         Class<?> targetClass = Iterator.class;
//         // WHEN
//         Iterator<?> first = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
//         Iterator<?> second = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
//         // THEN
//         assertNotSame(first, second, "Each call should return a distinct iterator instance");
//         assertFalse(first.hasNext(), "First iterator must be empty");
//         assertFalse(second.hasNext(), "Second iterator must be empty");
//     }

    /**
     * Parameterized test covering the "normal parameters" group from the JSON spec.
     */
//     @ParameterizedTest(name = "{index}: class={0}, json={1}")
//     @MethodSource("normalParameterProvider")
//     void newInstance_normalParameters(Class<?> clazz, JsonObject jObj) {
//         // WHEN
//         Object result = factory.newInstance(clazz, jObj, null);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertTrue(result instanceof Iterator, "Result must be an Iterator");
//         Iterator<?> it = (Iterator<?>) result;
//         assertFalse(it.hasNext(), "Iterator must be empty regardless of input parameters");
//     }

    /**
     * Verify that null arguments are also tolerated and still produce an empty iterator.
     */
//     @Test
//     void newInstance_nullParameters() {
//         // WHEN
//         Object result = factory.newInstance(null, null, null);
//         // THEN
//         assertNotNull(result, "Result must not be null even when all arguments are null");
//         assertTrue(result instanceof Iterator, "Result must be an Iterator");
//         Iterator<?> it = (Iterator<?>) result;
//         assertFalse(it.hasNext(), "Iterator must be empty when called with null arguments");
//     }

    /**
     * The iterator returned by {@code EmptyIteratorFactory} must throw NoSuchElementException on {@code next()}.
     */
//     @Test
//     void newInstance_nextThrowsNoSuchElementException() {
//         // GIVEN
//         Iterator<?> iterator = (Iterator<?>) factory.newInstance(HashMap.class, jsonObject, resolver);
//         // WHEN / THEN
//         assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator must throw NoSuchElementException");
//     }

    /**
     * The iterator returned by {@code EmptyIteratorFactory} must throw UnsupportedOperationException on {@code remove()}.
     */
//     @Test
//     void newInstance_removeThrowsUnsupportedOperationException() {
//         // GIVEN
//         Iterator<?> iterator = (Iterator<?>) factory.newInstance(HashMap.class, jsonObject, resolver);
//         // WHEN / THEN
//         assertThrows(UnsupportedOperationException.class, iterator::remove, "Calling remove() on an empty iterator must throw UnsupportedOperationException");
//     }

    /**
     * Verify the singleton property for non‑Iterator target classes.
     */
//     @Test
//     void newInstance_singletonProperty() {
//         // GIVEN
//         Class<?> targetClass = ArrayList.class;
//         // WHEN
//         Iterator<?> first = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
//         Iterator<?> second = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
//         // THEN
//         assertSame(first, second, "Two consecutive calls should return the same iterator instance (singleton)");
//         assertFalse(first.hasNext(), "Singleton iterator must be empty");
//     }
}