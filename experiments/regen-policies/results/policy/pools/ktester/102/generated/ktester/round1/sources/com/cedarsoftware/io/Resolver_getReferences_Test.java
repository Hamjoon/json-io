package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_getReferences_Test {

    /**
     * Mocked dependencies required by the Resolver constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * The concrete Resolver instance under test.
     */
    private Resolver resolverUnderTest;

    /**
     * Minimal concrete subclass of {@link Resolver} used solely for testing
     * {@link Resolver#getReferences()}. All abstract methods are implemented as
     * no‑ops or simple stubs because they are irrelevant for the behaviour under test.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, Converter converter) {
            // pass null for ReferenceTracker – it will stay null until we inject one via reflection
            super(readOptions, null, converter);
        }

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
            // no‑op
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
        // The protected cleanup method is inherited unchanged; we invoke it via reflection.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete Resolver using the mocked collaborators.
        // The constructor does not initialise the `references` field – it stays null.
        resolverUnderTest = new TestResolver(mockReadOptions, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // MockitoExtension already resets @Mock fields, but we clear the reference
        // to the resolver for completeness.
        resolverUnderTest = null;
    }

    /**
     * Sets the private {@code references} field of the supplied resolver.
     *
     * @param resolver the resolver instance
     * @param tracker  the {@link ReferenceTracker} to inject (may be {@code null})
     */
    private void setReferencesField(Resolver resolver, ReferenceTracker tracker) {
        try {
            Field f = Resolver.class.getDeclaredField("references");
            f.setAccessible(true);
            f.set(resolver, tracker);
        } catch (ReflectiveOperationException e) {
            fail("Unable to set private field 'references' via reflection", e);
        }
    }

    /**
     * Invokes the protected {@code cleanup()} method on the resolver via reflection.
     *
     * @param resolver the resolver instance
     */
    private void invokeCleanup(Resolver resolver) {
        try {
            Method m = Resolver.class.getDeclaredMethod("cleanup");
            m.setAccessible(true);
            m.invoke(resolver);
        } catch (ReflectiveOperationException e) {
            fail("Unable to invoke protected method 'cleanup' via reflection", e);
        }
    }

    @Test
    void getReferences_returnsReferenceTrackerProvidedInConstructor() {
        // Arrange – manually inject the mockReferenceTracker
        setReferencesField(resolverUnderTest, mockReferenceTracker);
        // Act
        ReferenceTracker returned = resolverUnderTest.getReferences();
        // Assert
        assertNotNull(returned, "Resolver.getReferences() must not return null");
        assertSame(mockReferenceTracker, returned, "Resolver.getReferences() should return the same ReferenceTracker instance supplied to the constructor");
    }

    @Test
    void getReferences_returnsSameInstanceOnMultipleCalls() {
        // Arrange – inject a tracker
        setReferencesField(resolverUnderTest, mockReferenceTracker);
        // Act
        ReferenceTracker firstCall = resolverUnderTest.getReferences();
        ReferenceTracker secondCall = resolverUnderTest.getReferences();
        // Assert
        assertSame(firstCall, secondCall, "Multiple invocations of getReferences() should return the identical ReferenceTracker instance");
    }

    @Test
    @DisplayName("Default behavior: getReferences() returns null when Resolver is freshly created")
    void defaultBehavior_returnsNull() {
        // Act
        ReferenceTracker result = resolverUnderTest.getReferences();
        // Assert
        assertNull(result, "A newly constructed Resolver should have a null ReferenceTracker");
    }

    @Test
    @DisplayName("Manual initialization via reflection makes getReferences() return the injected instance")
    void afterReflectionInitialization_returnsInjectedInstance() {
        // Arrange
        ReferenceTracker injected = mock(ReferenceTracker.class);
        setReferencesField(resolverUnderTest, injected);
        // Act
        ReferenceTracker result = resolverUnderTest.getReferences();
        // Assert
        assertNotNull(result, "Injected ReferenceTracker should be returned");
        assertSame(injected, result, "Returned instance must be the exact object injected via reflection");
    }

    @Test
    @DisplayName("Repeated calls return the same ReferenceTracker instance")
    void repeatedCallsReturnSameInstance() {
        // Arrange
        ReferenceTracker injected = mock(ReferenceTracker.class);
        setReferencesField(resolverUnderTest, injected);
        // Act
        ReferenceTracker first = resolverUnderTest.getReferences();
        ReferenceTracker second = resolverUnderTest.getReferences();
        // Assert
        assertSame(first, second, "Multiple invocations must return the identical ReferenceTracker object");
    }

    @Test
    @DisplayName("cleanup() resets the ReferenceTracker to null")
    void cleanupResetsReferencesToNull() {
        // Arrange
        ReferenceTracker injected = mock(ReferenceTracker.class);
        setReferencesField(resolverUnderTest, injected);
        assertNotNull(resolverUnderTest.getReferences(), "Pre‑condition: tracker must be non‑null before cleanup");
        // Act
        invokeCleanup(resolverUnderTest);
        // Assert
        assertNull(resolverUnderTest.getReferences(), "After invoking cleanup(), getReferences() should return null");
    }

    @Test
    @Disabled("Requires full JSON parsing infrastructure (JsonReader/ObjectResolver) which is beyond the scope of a pure unit test.")
    @DisplayName("Parsing JSON with @ref creates a non‑null ReferenceTracker containing tracked references")
    void parsingJsonWithReferenceCreatesTracker() {
        // This test is illustrative. In a real environment you would use the public API
        // (e.g., JsonIo.read or JsonReader.read) to parse a JSON string that contains
        // an @ref. After parsing, you would obtain the Resolver instance (or its
        // ReferenceTracker) and assert that it is non‑null and holds at least one entry.
        //
        // Example (pseudo‑code):
        //   String json = "{\"@type\":\"java.util.ArrayList\",\"@ref\":1}";
        //   List<?> result = JsonIo.read(json, List.class);
        //   Resolver resolver = ... // obtain the resolver used during parsing
        //   ReferenceTracker tracker = resolver.getReferences();
        //   assertNotNull(tracker);
        //   assertTrue(tracker.getTrackedObjects().size() >= 1);
        //
        // Because the concrete parsing classes are not part of this isolated test
        // suite, the test is disabled pending integration tests.
    }
}
