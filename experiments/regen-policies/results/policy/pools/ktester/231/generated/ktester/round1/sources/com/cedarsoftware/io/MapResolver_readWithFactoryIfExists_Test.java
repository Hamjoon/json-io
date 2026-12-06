package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class MapResolver_readWithFactoryIfExists_Test {

    /**
     * Collaborators required by {@link MapResolver}.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * Instance of a concrete subclass that exposes the protected method under test.
     */
    private TestMapResolver resolver;

    /**
     * Helper subclass that makes the protected method public for testing.
     */
    private static class TestMapResolver extends MapResolver {

        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        /**
         * Expose the protected method as public for the test suite.
         */
        @Override
        public Object readWithFactoryIfExists(Object o, Type compType) {
            return super.readWithFactoryIfExists(o, compType);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the resolver with mocked collaborators before each test.
        resolver = new TestMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests.
        clearInvocations(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    static Stream<Arguments> alwaysReturnsNullProvider() {
        return Stream.of(Arguments.of(null, null, "Both arguments are null – method should simply return null."), Arguments.of(new java.util.HashMap<>(), null, "First argument is a concrete map instance, second argument is null – method must still return null."), Arguments.of(null, java.lang.String.class, "First argument is null, second argument is a valid Type (String.class) – method must return null."), Arguments.of(new java.util.TreeMap<>(), java.util.Map.Entry.class, "Both arguments are non‑null (a map instance and a Type) – method must still return null."));
    }

    static Stream<Arguments> additionalNullReturnsProvider() {
        return Stream.of(Arguments.of(new java.util.concurrent.ConcurrentHashMap<>(), null, "ConcurrentHashMap instance with null compType – method should still return null."), Arguments.of(java.util.Collections.emptyMap(), java.util.List.class, "An unmodifiable empty map with a unrelated Type (List.class) – method must return null."), Arguments.of(new java.util.HashMap<String, Integer>() {

            {
                put("a", 1);
                put("b", 2);
            }
        }, java.util.Map.Entry.class, "HashMap containing entries with compType set to Map.Entry – still returns null."), Arguments.of("just a string", java.lang.Integer.class, "Non‑map object (String) with an unrelated Type – method should ignore inputs and return null."), Arguments.of(new Object(), null, "Plain Object instance with null compType – method must still return null."), Arguments.of(null, java.util.concurrent.ConcurrentMap.class, "Null object with a concurrent map Type – method should return null."), Arguments.of(new java.util.HashMap<>(), java.util.Map[].class, "HashMap instance with an array Type (Map[].class) – method must return null."), Arguments.of(new java.util.HashMap<>(), int[].class, "HashMap instance with a primitive array Type (int[].class) – still returns null."), Arguments.of(new java.util.HashMap<>(), java.util.EnumSet.class, "HashMap instance with an unrelated collection Type (EnumSet.class) – method returns null."), Arguments.of(new java.util.HashMap<>(), java.util.Optional.class, "HashMap instance with Optional class as compType – method must still return null."));
    }

    @Test
    void readWithFactoryIfExists_returnsNull_whenInputIsNull() {
        // GIVEN
        Object input = null;
        // no component type information
        Type type = null;
        // WHEN
        Object result = resolver.readWithFactoryIfExists(input, type);
        // THEN
        assertNull(result, "Method should return null for null input and null type");
    }

    @Test
    void readWithFactoryIfExists_returnsNull_forNonNullInput() {
        // GIVEN
        // any map instance
        Object input = new java.util.HashMap<>();
        // arbitrary type
        Type type = String.class;
        // WHEN
        Object result = resolver.readWithFactoryIfExists(input, type);
        // THEN
        assertNull(result, "Current implementation always returns null");
    }

    @Test
    void readWithFactoryIfExists_doesNotInteractWithCollaborators() {
        // GIVEN
        Object input = new java.util.HashMap<>();
        Type type = Integer.class;
        // WHEN
        resolver.readWithFactoryIfExists(input, type);
        // THEN
        // The method should not touch any collaborator; verify zero interactions.
        verifyNoInteractions(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("alwaysReturnsNullProvider")
    void readWithFactoryIfExists_alwaysReturnsNull(Object input, Type type, String description) {
        // WHEN
        Object result = resolver.readWithFactoryIfExists(input, type);
        // THEN
        assertNull(result, description);
        verifyNoInteractions(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("additionalNullReturnsProvider")
    void readWithFactoryIfExists_additionalNullReturns(Object input, Type type, String description) {
        // WHEN
        Object result = resolver.readWithFactoryIfExists(input, type);
        // THEN
        assertNull(result, description);
        verifyNoInteractions(mockReadOptions, mockReferenceTracker, mockConverter);
    }
}
