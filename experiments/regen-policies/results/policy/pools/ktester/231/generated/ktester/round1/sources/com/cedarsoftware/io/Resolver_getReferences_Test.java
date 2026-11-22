package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_getReferences_Test {

    /**
     * The class under test.
     */
    private Resolver resolver;

    /**
     * Mocked collaborators required by the Resolver constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * Simple concrete subclass of the abstract {@link Resolver}.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // -----------------------------------------------------------------
        // Minimal stub implementations of the abstract API – they are not
        // exercised by the tests for getReferences().
        // -----------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default initialise the resolver with a non‑null ReferenceTracker.
        // Individual test methods may replace this instance with a different one
        // (e.g. null) depending on the scenario they want to verify.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental test leakage.
        resolver = null;
    }

    @Test
    @DisplayName("getReferences() returns the ReferenceTracker supplied via constructor")
    void getReferencesReturnsConstructorArgument() {
        // Act
        ReferenceTracker result = resolver.getReferences();
        // Assert
        assertSame(mockReferenceTracker, result, "Resolver#getReferences() should return the ReferenceTracker instance passed to the constructor");
    }

    @Test
    @DisplayName("getReferences() consistently returns the same instance")
    void getReferencesIsConsistentAcrossCalls() {
        // Act
        ReferenceTracker firstCall = resolver.getReferences();
        ReferenceTracker secondCall = resolver.getReferences();
        // Assert
        assertSame(firstCall, secondCall, "Multiple invocations of Resolver#getReferences() must return the identical ReferenceTracker object");
    }

    @Test
    @DisplayName("Resolver works with a real (non‑mock) ReferenceTracker")
    void getReferencesWorksWithRealReferenceTracker() {
        // Arrange – use a mock ReferenceTracker as a stand‑in for a concrete instance.
        // The test only verifies that the same instance is returned, so a mock is sufficient.
        ReferenceTracker realTracker = mock(ReferenceTracker.class);
        Resolver realResolver = new TestResolver(mockReadOptions, realTracker, mockConverter);
        // Act
        ReferenceTracker returned = realResolver.getReferences();
        // Assert
        assertSame(realTracker, returned, "When a concrete ReferenceTracker is supplied, getReferences() should return that exact instance");
    }

    @Test
    @DisplayName("Default behavior – getReferences() returns null when the field is never initialised")
    void getReferencesReturnsNullWhenNeverInitialised() {
        // Arrange: create a resolver with a null ReferenceTracker (simulating
        // the situation where the private field `references` is never set).
        resolver = new TestResolver(mockReadOptions, null, mockConverter);
        // Act
        ReferenceTracker result = resolver.getReferences();
        // Assert
        assertNull(result, "If the Resolver is constructed without a ReferenceTracker, getReferences() should return null");
    }

    @Test
    @DisplayName("Resolver returns the same non‑null ReferenceTracker that was injected via reflection")
    void getReferencesReturnsInjectedReferenceTracker() throws Exception {
        // Arrange: start with a resolver whose `references` field is null.
        resolver = new TestResolver(mockReadOptions, null, mockConverter);
        assertNull(resolver.getReferences(), "Pre‑condition: references field should be null before injection");
        // Create a fresh mock ReferenceTracker to inject.
        ReferenceTracker injectedTracker = mock(ReferenceTracker.class);
        // Use reflection to set the private `references` field.
        Field refField = Resolver.class.getDeclaredField("references");
        refField.setAccessible(true);
        refField.set(resolver, injectedTracker);
        // Act
        ReferenceTracker result = resolver.getReferences();
        // Assert
        assertSame(injectedTracker, result, "After reflective injection, getReferences() must return the exact injected ReferenceTracker instance");
    }

    @Test
    @DisplayName("Resolver works with a mock (non‑null) ReferenceTracker")
    void getReferencesWorksWithMockReferenceTracker() {
        // Arrange – use a Mockito mock as the concrete ReferenceTracker
        ReferenceTracker mockTracker = mock(ReferenceTracker.class);
        Resolver realResolver = new TestResolver(mockReadOptions, mockTracker, mockConverter);
        // Act
        ReferenceTracker returned = realResolver.getReferences();
        // Assert
        assertSame(mockTracker, returned, "When a concrete ReferenceTracker is supplied, getReferences() should return that exact instance");
    }
}
