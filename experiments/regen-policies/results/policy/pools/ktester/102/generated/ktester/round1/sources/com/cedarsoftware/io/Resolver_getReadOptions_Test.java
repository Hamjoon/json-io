package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

@ExtendWith(MockitoExtension.class)
class Resolver_getReadOptions_Test {

    // ----- Mocks for dependencies ------------------------------------------------
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    // ----- System under test ----------------------------------------------------
    private Resolver resolver;

    /**
     * Minimal concrete implementation of the abstract {@link Resolver}
     * required for testing the {@code getReadOptions()} method.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op for test
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /**
     * Simple concrete implementation of {@link ReadOptions} that adds a mutable field.
     * This allows us to verify that {@code getReadOptions()} returns the internal
     * reference rather than a copy.
     */
//     private static class TestReadOptions implements ReadOptions {

        // No methods are required for the current tests; they can be left empty.
        public int mutableValue = 0;

        /**
         * The {@link ReadOptions} interface defines a {@code getCustomOption(String)} method.
         * For the purposes of these tests we simply return {@code null}.
         */
        @Override
        public Object getCustomOption(String name) {
            return null;
        }

        /**
         * The {@link ReadOptions} interface also defines a {@code getConverterOptions()} method.
         * For the purposes of these tests we simply return {@code null}.
         */
        @Override
        public ConverterOptions getConverterOptions() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a resolver instance with mocked dependencies.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to the system under test.
        resolver = null;
    }

    // ----- Tests ----------------------------------------------------------------
    @Test
    void getReadOptions_returnsTheInstanceProvidedInConstructor() {
        // Act
        ReadOptions result = resolver.getReadOptions();
        // Assert
        assertSame(mockReadOptions, result, "Resolver#getReadOptions should return the same ReadOptions instance supplied to the constructor.");
    }

    @Test
    void getReadOptions_returnsNullWhenConstructedWithNullReadOptions() {
        // Arrange
        Resolver resolverWithNull = new TestResolver(null, mockReferenceTracker, mockConverter);
        // Act
        ReadOptions result = resolverWithNull.getReadOptions();
        // Assert
        assertNull(result, "Resolver#getReadOptions should return null when the Resolver was constructed with a null ReadOptions.");
    }

    @Test
    void getReadOptions_reflectionInjection_returnsInjectedInstance() throws Exception {
        // Arrange: create a fresh resolver with a null ReadOptions
        Resolver resolverWithNull = new TestResolver(null, mockReferenceTracker, mockConverter);
        TestReadOptions injected = new TestReadOptions();
        // Use reflection to set the private field 'readOptions'
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverWithNull, injected);
        // Act
        ReadOptions result = resolverWithNull.getReadOptions();
        // Assert
        assertSame(injected, result, "After injecting a ReadOptions instance via reflection, getReadOptions() must return that exact instance.");
    }

    @Test
    void getReadOptions_mutableInstanceReflectsExternalModification() throws Exception {
        // Arrange: inject a mutable TestReadOptions instance
        Resolver resolverWithNull = new TestResolver(null, mockReferenceTracker, mockConverter);
        TestReadOptions injected = new TestReadOptions();
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverWithNull, injected);
        // Act: obtain the instance, mutate it, then obtain it again
        ReadOptions first = resolverWithNull.getReadOptions();
        // external mutation
        ((TestReadOptions) first).mutableValue = 42;
        ReadOptions second = resolverWithNull.getReadOptions();
        // Assert: the mutation is visible through the second reference
        assertEquals(42, ((TestReadOptions) second).mutableValue, "The object returned by getReadOptions() should be the internal reference; external mutations must be reflected.");
    }

    @Test
    void getReadOptions_idempotentMultipleCallsReturnSameInstance() throws Exception {
        // Arrange: inject a concrete ReadOptions instance
        Resolver resolverWithNull = new TestResolver(null, mockReferenceTracker, mockConverter);
        TestReadOptions injected = new TestReadOptions();
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverWithNull, injected);
        // Act: call getReadOptions() several times
        ReadOptions first = resolverWithNull.getReadOptions();
        ReadOptions second = resolverWithNull.getReadOptions();
        ReadOptions third = resolverWithNull.getReadOptions();
        // Assert: all calls return the exact same reference
        assertSame(first, second, "Repeated calls to getReadOptions() must return the same instance.");
        assertSame(second, third, "Repeated calls to getReadOptions() must return the same instance.");
    }
}