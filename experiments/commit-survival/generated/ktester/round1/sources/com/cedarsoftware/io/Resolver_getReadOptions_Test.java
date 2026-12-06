package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.reflect.Injector;

@ExtendWith(MockitoExtension.class)
class Resolver_getReadOptions_Test {

    // ----------------------------------------------------------------------
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    private Resolver resolverUnderTest;

    // ----------------------------------------------------------------------
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs) {
            // no‑op for testing
        }

        @Override
        protected void cleanup() {
            // no‑op for testing
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Class<?> compType) {
            // no‑op for testing
            return null;
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // no‑op for testing
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op for testing
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op for testing
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the @Mock fields automatically.
        // Build the concrete Resolver instance that will be used in each test.
        resolverUnderTest = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    // ----------------------------------------------------------------------
    private static void injectReadOptions(Resolver resolver, ReadOptions ro) throws Exception {
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolver, ro);
    }

    // ----------------------------------------------------------------------
    private static Stream<Arguments> basicReturnBehaviorProvider() {
        return Stream.of(// case 1 – never assigned (null)
        Arguments.of(null, "null", "When a newly constructed Resolver has never been assigned a ReadOptions instance, getReadOptions() should return null."), // case 2 – injected via reflection
        Arguments.of(mock(ReadOptions.class), "injected", "After a ReadOptions object is injected via reflection, getReadOptions() must return the exact same instance."), // case 3 – mutation visibility (same reference across calls)
        Arguments.of(mock(ReadOptions.class), "mutated", "The object returned by getReadOptions() is the internal field reference; mutating it should be observable on subsequent calls."));
    }

    // ----------------------------------------------------------------------
    @Test
    void getReadOptions_returnsReadOptionsProvidedToConstructor() {
        // Act
        ReadOptions returned = resolverUnderTest.getReadOptions();
        // Assert
        assertSame(mockReadOptions, returned, "Resolver#getReadOptions() should return the same ReadOptions instance supplied via the constructor.");
    }

    @Test
    void getReadOptions_isNotNull_whenConstructorSuppliedNonNullReadOptions() {
        // Arrange – already arranged in @BeforeEach
        // Act
        ReadOptions returned = resolverUnderTest.getReadOptions();
        // Assert
        assertNotNull(returned, "Resolver#getReadOptions() must never return null when a non‑null ReadOptions was supplied.");
    }

    @Test
    void getReadOptions_returnsDifferentInstanceWhenResolverCreatedWithDifferentReadOptions() {
        // Arrange – create a second mock ReadOptions and a new Resolver
        ReadOptions anotherReadOptions = mock(ReadOptions.class);
        Resolver anotherResolver = new TestResolver(anotherReadOptions, mockReferenceTracker, mockConverter);
        // Act
        ReadOptions first = resolverUnderTest.getReadOptions();
        ReadOptions second = anotherResolver.getReadOptions();
        // Assert
        assertNotSame(first, second, "Each Resolver instance should expose the ReadOptions it was constructed with.");
        assertSame(anotherReadOptions, second, "The second Resolver must return its own ReadOptions instance.");
    }

    /**
     * Executes the three scenarios described in the JSON test cases for the
     * {@code Resolver#getReadOptions()} basic behavior.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicReturnBehaviorProvider")
    void getReadOptions_basicReturnBehavior(ReadOptions injectedInstance, String scenario, String description) throws Exception {
        // Arrange ---------------------------------------------------------
        // Build a Resolver with a *null* ReadOptions to start from a clean state.
        Resolver resolver = new TestResolver(null, mockReferenceTracker, mockConverter);
        // Act & Assert ----------------------------------------------------
        switch(scenario) {
            case "null":
                // No injection performed – expect null.
                assertNull(resolver.getReadOptions(), "Resolver#getReadOptions() should return null when no ReadOptions has been set.");
                break;
            case "injected":
                // Inject the supplied instance via reflection and verify reference equality.
                injectReadOptions(resolver, injectedInstance);
                assertSame(injectedInstance, resolver.getReadOptions(), "Resolver#getReadOptions() must return the exact instance injected via reflection.");
                break;
            case "mutated":
                // Inject a real ReadOptions instance, mutate it, and verify the mutation is visible.
                injectReadOptions(resolver, injectedInstance);
                ReadOptions firstCall = resolver.getReadOptions();
                // Attempt to mutate a boolean field if one exists.
                Field[] fields = injectedInstance.getClass().getDeclaredFields();
                boolean mutated = false;
                for (Field field : fields) {
                    if (field.getType() == boolean.class) {
                        field.setAccessible(true);
                        boolean current = field.getBoolean(injectedInstance);
                        field.setBoolean(injectedInstance, !current);
                        mutated = true;
                        break;
                    }
                }
                // If no boolean field exists we simply rely on reference equality.
                ReadOptions secondCall = resolver.getReadOptions();
                assertSame(firstCall, secondCall, "Resolver#getReadOptions() should return the same internal reference on subsequent calls.");
                if (mutated) {
                    // Verify that the mutation persisted.
                    boolean flagAfter = (boolean) fields[0].get(secondCall);
                    assertNotEquals(firstCall, secondCall, "Mutation should be observable (field value changed).");
                }
                break;
            default:
                fail("Unexpected scenario: " + scenario);
        }
    }

    // ----------------------------------------------------------------------
    @Test
    void getReadOptions_distinctInstancesIsolation() throws Exception {
        // Arrange – two resolvers with different ReadOptions injected via reflection
        ReadOptions roA = mock(ReadOptions.class);
        ReadOptions roB = mock(ReadOptions.class);
        Resolver resolverA = new TestResolver(null, mockReferenceTracker, mockConverter);
        Resolver resolverB = new TestResolver(null, mockReferenceTracker, mockConverter);
        injectReadOptions(resolverA, roA);
        injectReadOptions(resolverB, roB);
        // Act
        ReadOptions resultA = resolverA.getReadOptions();
        ReadOptions resultB = resolverB.getReadOptions();
        // Assert
        assertSame(roA, resultA, "Resolver A should return its own injected ReadOptions.");
        assertSame(roB, resultB, "Resolver B should return its own injected ReadOptions.");
        assertNotSame(resultA, resultB, "ReadOptions instances must not be shared between Resolver instances.");
    }
}