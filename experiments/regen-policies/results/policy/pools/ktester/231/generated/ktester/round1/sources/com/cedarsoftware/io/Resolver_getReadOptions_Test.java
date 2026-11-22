package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_getReadOptions_Test {

    // ----- Mocks -------------------------------------------------------------
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    // ----- System under test -------------------------------------------------
    private Resolver resolverUnderTest;

    /**
     * Minimal concrete subclass of {@link Resolver}.  All abstract methods are
     * implemented with no‑op behavior because the tests focus only on the
     * {@code getReadOptions()} method.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final java.lang.reflect.Type compType) {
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
        public void traverseFields(final JsonObject jsonObj) {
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
    }

    /**
     * Subclass that exposes a protected helper to set the {@code readOptions}
     * field. The helper uses reflection because the field is private in the
     * superclass.
     */
    private static class SubclassWithSetter extends Resolver {

        SubclassWithSetter(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        protected void setReadOptions(ReadOptions ro) {
            try {
                Field f = Resolver.class.getDeclaredField("readOptions");
                f.setAccessible(true);
                f.set(this, ro);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        // abstract methods – no‑op implementations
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

    /**
     * A very small concrete {@link ReadOptions} implementation that contains a mutable
     * field. This allows us to verify that {@code getReadOptions()} returns the
     * actual stored instance (no copy is made).
     */
//     private static class MutableReadOptions implements ReadOptions {

        public boolean flag = false;

        // -----------------------------------------------------------------
        // Methods required by the ReadOptions interface – simple stubs are
        // sufficient for the purposes of these tests.
        // -----------------------------------------------------------------
        @Override
        public Object getCustomOption(String name) {
            return null;
        }

//         @Override
//         public ConverterOptions getConverterOptions() {
//             return null;
//         }

        @Override
        public ClassLoader getClassLoader() {
            return null;
        }

//         @Override
//         public Class<?> getMapClass() {
//             return null;
//         }

//         @Override
//         public Class<?> getCollectionClass() {
//             return null;
//         }

//         @Override
//         public Class<?> getArrayClass() {
//             return null;
//         }

//         @Override
//         public Class<?> getEnumClass() {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete resolver with the mocked dependencies.
        resolverUnderTest = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @Test
    void getReadOptions_returnsSameInstanceProvidedInConstructor() {
        // Act
        ReadOptions returned = resolverUnderTest.getReadOptions();
        // Assert
        assertSame(mockReadOptions, returned, "Resolver#getReadOptions should return the exact ReadOptions instance supplied to the constructor.");
    }

    @Test
    void getReadOptions_multipleCalls_returnIdenticalReference() {
        // Act
        ReadOptions firstCall = resolverUnderTest.getReadOptions();
        ReadOptions secondCall = resolverUnderTest.getReadOptions();
        // Assert
        assertSame(firstCall, secondCall, "Multiple invocations of Resolver#getReadOptions must return the same object reference.");
    }

    @Test
    void defaultBehavior_whenFieldNeverInitialised_returnsNull() {
        // Create a resolver with a null ReadOptions passed to the constructor.
        Resolver resolver = new TestResolver(null, mockReferenceTracker, mockConverter);
        assertNull(resolver.getReadOptions(), "If the Resolver is constructed without a ReadOptions, getReadOptions() should return null.");
    }

    @Test
    void reflectionInjection_returnsInjectedInstance() throws Exception {
        // Arrange: inject a mock ReadOptions via reflection.
        ReadOptions injected = mock(ReadOptions.class);
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverUnderTest, injected);
        // Act
        ReadOptions result = resolverUnderTest.getReadOptions();
        // Assert
        assertSame(injected, result, "After reflective injection, getReadOptions() must return the injected instance.");
    }

    @Test
    void reflectionInjection_multipleCalls_consistentReference() throws Exception {
        // Arrange
        ReadOptions injected = mock(ReadOptions.class);
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverUnderTest, injected);
        // Act & Assert
        ReadOptions first = resolverUnderTest.getReadOptions();
        ReadOptions second = resolverUnderTest.getReadOptions();
        assertSame(first, second, "Repeated calls after injection must return the same reference.");
    }

    @Test
    void reflectionReassignment_returnsNewInstance() throws Exception {
        // Arrange: first injection
        ReadOptions first = mock(ReadOptions.class);
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverUnderTest, first);
        assertSame(first, resolverUnderTest.getReadOptions(), "Initial injection should be visible.");
        // Act: second injection
        ReadOptions second = mock(ReadOptions.class);
        f.set(resolverUnderTest, second);
        // Assert
        assertSame(second, resolverUnderTest.getReadOptions(), "After re‑assignment, getReadOptions() must return the newly injected instance.");
    }

    @Test
    void reflectionResetToNull_returnsNull() throws Exception {
        // Arrange: inject a non‑null instance first.
        ReadOptions injected = mock(ReadOptions.class);
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverUnderTest, injected);
        assertNotNull(resolverUnderTest.getReadOptions(), "Pre‑condition: field should be non‑null.");
        // Act: set the field to null.
        f.set(resolverUnderTest, null);
        // Assert
        assertNull(resolverUnderTest.getReadOptions(), "After resetting the field to null, getReadOptions() should return null.");
    }

    @Test
    void reflectionReassignment_multipleCalls_consistentNewReference() throws Exception {
        // Arrange: inject first instance, then replace with second.
        ReadOptions first = mock(ReadOptions.class);
        ReadOptions second = mock(ReadOptions.class);
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverUnderTest, first);
        f.set(resolverUnderTest, second);
        // Act & Assert: call several times, all must be the second instance.
        for (int i = 0; i < 3; i++) {
            assertSame(second, resolverUnderTest.getReadOptions(), "Each call after re‑assignment must return the newly injected reference.");
        }
    }

    @Test
    void subclassVisibility_usingProtectedHelper_returnsInjectedInstance() {
        // Use the subclass that exposes a protected setter.
        SubclassWithSetter subclass = new SubclassWithSetter(null, mockReferenceTracker, mockConverter);
        ReadOptions injected = mock(ReadOptions.class);
        subclass.setReadOptions(injected);
        assertSame(injected, subclass.getReadOptions(), "Subclass helper should correctly assign the private field and getReadOptions() must return it.");
    }

    @Test
    void returnedReferenceIsMutable_noDefensiveCopy() throws Exception {
        // Arrange: use a concrete mutable ReadOptions implementation.
        MutableReadOptions mutable = new MutableReadOptions();
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverUnderTest, mutable);
        // Act: obtain the reference and mutate it.
        ReadOptions returned = resolverUnderTest.getReadOptions();
        assertTrue(returned instanceof MutableReadOptions, "Returned instance should be our mutable subclass.");
        // mutate
        ((MutableReadOptions) returned).flag = true;
        // Assert: subsequent call sees the mutation.
        ReadOptions secondCall = resolverUnderTest.getReadOptions();
        assertTrue(((MutableReadOptions) secondCall).flag, "Mutation performed on the returned object must be visible on subsequent calls, proving no copy is made.");
    }
}