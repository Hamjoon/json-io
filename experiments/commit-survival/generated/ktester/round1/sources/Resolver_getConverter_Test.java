package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;
import java.lang.reflect.Field;
import com.cedarsoftware.io.reflect.Injector;

@ExtendWith(MockitoExtension.class)
class Resolver_getConverter_Test {

    /**
     * Mocked dependencies required by the {@link Resolver} constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    /**
     * The real {@link Converter} instance that will be passed to the resolver.
     */
    private Converter realConverter;

    /**
     * The concrete resolver instance used in the tests.
     */
    private Resolver resolverUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter – the no‑arg constructor uses default options.
//         realConverter = new Converter();
        // Build a minimal concrete Resolver via an anonymous subclass.
        resolverUnderTest = new Resolver(mockReadOptions, mockReferenceTracker, realConverter) {

            @Override
            public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs) {
                // No‑op for test – not needed.
            }

            @Override
            protected Object readWithFactoryIfExists(final Object o, final Class<?> compType) {
                return null;
            }

            @Override
            public void traverseFields(final JsonObject jsonObj) {
                // No‑op for test – not needed.
            }

            @Override
            protected void traverseCollection(final JsonObject jsonObj) {
                // No‑op for test – not needed.
            }

            @Override
            protected void traverseArray(final JsonObject jsonObj) {
                // No‑op for test – not needed.
            }
        };
        // No additional reflection setup is required for the tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references to help GC and avoid test interference.
        resolverUnderTest = null;
        realConverter = null;
    }

    /* --------------------------------------------------------------------- */
    private Resolver createResolver(Converter converter) {
        return new Resolver(mockReadOptions, mockReferenceTracker, converter) {

            @Override
            public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs) {
                // No‑op – not needed for these tests.
            }

            @Override
            protected Object readWithFactoryIfExists(final Object o, final Class<?> compType) {
                return null;
            }

            @Override
            public void traverseFields(final JsonObject jsonObj) {
                // No‑op – not needed for these tests.
            }

            @Override
            protected void traverseCollection(final JsonObject jsonObj) {
                // No‑op – not needed for these tests.
            }

            @Override
            protected void traverseArray(final JsonObject jsonObj) {
                // No‑op – not needed for these tests.
            }
        };
    }

//     @Test
//     void getConverter_returnsConverterProvidedInConstructor() {
//         // Arrange
//         Converter supplied = new Converter();
//         Resolver resolver = createResolver(supplied);
//         // Act
//         Converter result = resolver.getConverter();
//         // Assert
//         assertNotNull(result, "Resolver#getConverter() should never return null when a Converter is supplied");
//         assertSame(supplied, result, "Resolver#getConverter() must return the exact Converter instance supplied to the constructor");
//     }

//     @Test
//     void getConverter_multipleCallsReturnSameInstance() {
//         // Arrange
//         Converter supplied = new Converter();
//         Resolver resolver = createResolver(supplied);
//         // Act
//         Converter first = resolver.getConverter();
//         Converter second = resolver.getConverter();
//         // Assert
//         assertSame(first, second, "Multiple invocations of getConverter() should return the same instance");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void getConverter_returnsNullWhenNoConverterProvided() {
        // Arrange: create a resolver with a null converter.
        Resolver resolver = createResolver(null);
        // Act
        Converter result = resolver.getConverter();
        // Assert
        assertNull(result, "Resolver#getConverter() should return null when no Converter was supplied");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getConverter_returnsConverterInjectedViaReflection() throws Exception {
//         // Arrange: start with a resolver that has a null converter.
//         Resolver resolver = createResolver(null);
//         Converter injected = new Converter();
//         // Use reflection to set the private field 'converter'.
//         Field field = Resolver.class.getDeclaredField("converter");
//         field.setAccessible(true);
//         field.set(resolver, injected);
//         // Act
//         Converter result = resolver.getConverter();
//         // Assert
//         assertNotNull(result, "After reflection injection, getConverter() must not return null");
//         assertSame(injected, result, "The injected Converter instance should be returned");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getConverter_unchangedAfterOtherOperations() {
//         // Arrange
//         Converter supplied = new Converter();
//         Resolver resolver = createResolver(supplied);
//         // Perform a harmless operation – push a dummy JsonObject.
//         JsonObject dummy = mock(JsonObject.class);
//         // push is a protected method; it is accessible because this test class is in the same package.
//         resolver.push(dummy);
//         // Act
//         Converter afterPush = resolver.getConverter();
//         // Assert
//         assertSame(supplied, afterPush, "Calling other methods must not modify the Converter stored in the Resolver");
//     }
}