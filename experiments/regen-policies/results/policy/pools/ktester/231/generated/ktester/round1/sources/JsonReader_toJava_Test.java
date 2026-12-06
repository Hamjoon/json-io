package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonReader_toJava_Test {

    /**
     * Mocked resolver that the {@link JsonReader} will delegate to.
     */
    @Mock
    Resolver mockResolver;

    /**
     * Mocked read‑options used by the resolver.
     */
    @Mock
    ReadOptions mockReadOptions;

    /**
     * The instance under test.
     */
    JsonReader reader;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Only the {@code isReturningJavaObjects()} flag is required for the
         * current test suite.  It is stubbed leniently because a few tests
         * replace the stub (e.g. the “null ReadOptions” test) and would otherwise
         * trigger an UnnecessaryStubbingException.
         */
        lenient().when(mockReadOptions.isReturningJavaObjects()).thenReturn(false);
        // The resolver must return the mocked ReadOptions.
        when(mockResolver.getReadOptions()).thenReturn(mockReadOptions);
        // The resolver also provides a Converter; the concrete implementation is not
        // needed for the branches we test, so we can return {@code null}.
        when(mockResolver.getConverter()).thenReturn(null);
        // Build the JsonReader with the mocked resolver.  This constructor sets
        // {@code isRoot = false} and bypasses any I/O initialisation.
        reader = new JsonReader(mockResolver);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the reader is closed after each test to free any resources.
        try {
            reader.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Verify that a {@code null} root value results in a {@code null} return value,
     * regardless of the supplied {@link Type}.
     */
    @Test
    void toJava_nullRoot_returnsNull() {
        // the concrete type is irrelevant for a null root
        Type anyType = String.class;
        Object result = reader.toJava(anyType, null);
        assertNull(result, "toJava should return null when the root value is null");
    }

    /**
     * Verify that a primitive (or already‑compatible) value is returned unchanged.
     * The {@code isReturningJavaObjects} flag is {@code false}, so the method should
     * fall through to {@code convertIfNeeded}, which for a matching type returns the
     * original instance.
     */
    @Test
    void toJava_primitiveRoot_returnsSameInstance() {
        String original = "hello world";
        Type rootType = String.class;
        Object result = reader.toJava(rootType, original);
        // The conversion logic should not create a new object for a matching type.
        assertSame(original, result, "toJava should return the original primitive/value when no conversion is required");
    }

    /**
     * Verify that when the {@code isReturningJavaObjects} flag is {@code true},
     * the method still returns the original primitive when the root is not a
     * {@code JsonObject} or array.  This exercises the final {@code convertIfNeeded}
     * path under a different flag configuration.
     */
    @Test
    void toJava_primitiveRoot_withJavaObjectsFlag_returnsSameInstance() {
        // Re‑configure the mocked ReadOptions for this test case.
        when(mockReadOptions.isReturningJavaObjects()).thenReturn(true);
        Integer original = 42;
        Type rootType = Integer.class;
        Object result = reader.toJava(rootType, original);
        assertSame(original, result, "Even when returning Java objects, a primitive root should be returned unchanged");
    }

    /* -------------------------------------------------
       6.  Exception propagation scenarios
       ------------------------------------------------- */
    @Test
    void toJava_resolverIsNull_throwsNullPointerException() throws Exception {
        // Construct JsonReader with a null resolver via reflection.
        Constructor<JsonReader> ctor = JsonReader.class.getDeclaredConstructor(Resolver.class);
        ctor.setAccessible(true);
        JsonReader nullResolverReader = ctor.newInstance((Object) null);
        assertThrows(NullPointerException.class, () -> nullResolverReader.toJava(Object.class, "any"), "Calling toJava with a null resolver must throw NPE");
    }

    @Test
    void toJava_readOptionsIsNull_throwsNullPointerException() {
        when(mockResolver.getReadOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> reader.toJava(Object.class, "some string"), "If getReadOptions() returns null, a NPE should be thrown");
    }
}
