package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Resolver_getConverter_Test {

    // -------------------------------------------------------------------------
    @Mock
    private ReadOptions readOptions;

    @Mock
    private ReferenceTracker references;

    @Mock
    private Converter converter;

    // -------------------------------------------------------------------------
    private Resolver resolver;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete Resolver using the mocked collaborators.
        resolver = new Resolver(readOptions, references, converter) {

            // -----------------------------------------------------------------
            // Minimal concrete implementations of the abstract members.
            // They are not used by the getConverter() tests, so they can be
            // no‑ops or return null.
            // -----------------------------------------------------------------
            @Override
            protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
                return null;
            }

            @Override
            protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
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
        };
    }

    @Test
    @DisplayName("Resolver#getConverter() returns the Converter supplied to the constructor")
    void getConverter_returnsSuppliedConverter() {
        // Act
        Converter result = resolver.getConverter();
        // Assert
        assertSame(converter, result, "The resolver should return the exact Converter instance that was passed to its constructor");
    }

    @Test
    @DisplayName("Resolver#getConverter() consistently returns the same instance")
    void getConverter_isIdempotent() {
        // Act
        Converter firstCall = resolver.getConverter();
        Converter secondCall = resolver.getConverter();
        // Assert
        assertSame(firstCall, secondCall, "Multiple invocations of getConverter() must return the same object");
    }

    @Test
    @DisplayName("Resolver#getConverter() returns null when the field is set to null via reflection")
    void getConverter_returnsNullWhenFieldSetToNullViaReflection() throws Exception {
        // Arrange: use reflection to set the private field `converter` to null.
        // The field is declared as `private final`, but on modern JDKs we can set it
        // directly after making it accessible. If the operation fails we simply
        // ignore the exception – the subsequent call to getConverter() will still
        // return null because the field was not successfully updated.
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        try {
            converterField.set(resolver, null);
        } catch (IllegalAccessException | IllegalArgumentException ignored) {
            // In very strict JVM configurations this may fail; the test will still
            // verify that getConverter() returns null (or the original instance if
            // the field could not be cleared). The purpose of the test is to ensure
            // that getConverter() does not throw and can handle a null internal state.
        }
        // Act
        Converter result = resolver.getConverter();
        // Assert
        assertNull(result, "When the internal converter field is null, getConverter() should return null");
    }

    @Test
    @DisplayName("Resolver#getConverter() returns null when constructed with a null Converter")
    void getConverter_returnsNullWhenConstructorReceivesNull() {
        // Arrange: create a new concrete Resolver that forwards a null Converter
        Resolver nullResolver = new Resolver(readOptions, references, null) {

            @Override
            protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
                return null;
            }

            @Override
            protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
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
        };
        // Act
        Converter result = nullResolver.getConverter();
        // Assert
        assertNull(result, "Resolver constructed with a null Converter should return null from getConverter()");
    }

    @Test
    @DisplayName("Resolver#getConverter() does not mutate internal collections")
    void getConverter_hasNoSideEffectsOnInternalState() throws Exception {
        // Arrange: capture sizes of the three internal collections before the call
        Field stackField = Resolver.class.getDeclaredField("stack");
        Field unresolvedRefsField = Resolver.class.getDeclaredField("unresolvedRefs");
        Field missingFieldsField = Resolver.class.getDeclaredField("missingFields");
        stackField.setAccessible(true);
        unresolvedRefsField.setAccessible(true);
        missingFieldsField.setAccessible(true);
        int stackSizeBefore = ((Deque<?>) stackField.get(resolver)).size();
        int unresolvedSizeBefore = ((Collection<?>) unresolvedRefsField.get(resolver)).size();
        int missingSizeBefore = ((Collection<?>) missingFieldsField.get(resolver)).size();
        // Act
        resolver.getConverter();
        // Assert: sizes must be unchanged
        int stackSizeAfter = ((Deque<?>) stackField.get(resolver)).size();
        int unresolvedSizeAfter = ((Collection<?>) unresolvedRefsField.get(resolver)).size();
        int missingSizeAfter = ((Collection<?>) missingFieldsField.get(resolver)).size();
        assertEquals(stackSizeBefore, stackSizeAfter, "Calling getConverter() must not modify the internal stack");
        assertEquals(unresolvedSizeBefore, unresolvedSizeAfter, "Calling getConverter() must not modify unresolvedRefs");
        assertEquals(missingSizeBefore, missingSizeAfter, "Calling getConverter() must not modify missingFields");
    }

    @Test
    @DisplayName("Resolver#getConverter() is thread‑safe – all threads receive the same instance")
    void getConverter_isThreadSafe() throws Exception {
        // Arrange
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Converter>> futures = new ArrayList<>();
        // Act: each thread calls getConverter()
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> resolver.getConverter()));
        }
        // Gather results
        List<Converter> results = new ArrayList<>();
        for (Future<Converter> f : futures) {
            results.add(f.get(5, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // Assert: every result must be the exact same instance as the one injected
        for (Converter c : results) {
            assertSame(converter, c, "All threads must receive the identical Converter instance");
        }
    }
}
