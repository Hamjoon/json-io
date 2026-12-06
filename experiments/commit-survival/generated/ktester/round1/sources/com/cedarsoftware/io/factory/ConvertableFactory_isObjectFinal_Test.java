package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;
import java.util.Collections;
// <-- added
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ConvertableFactory_isObjectFinal_Test {

    /**
     * Instance of the class under test.
     */
    private ConvertableFactory<?> factory;

    // Named subclass used in the next test
    static class MyFactory extends ConvertableFactory<Object> {

        MyFactory() {
            super(Object.class);
        }

        // No override of isObjectFinal()
        @Override
        public Class<? extends Object> getType() {
            return Object.class;
        }

        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return new Object();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The factory needs a concrete Class object; String.class is a harmless choice.
        factory = new ConvertableFactory<>(String.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary but keeps the pattern consistent.
        factory = null;
    }

    /* -------------------------------------------------------------
     *  Generic type variations
     * ------------------------------------------------------------- */
    static Collection<Class<?>> genericTypesProvider() {
        return Arrays.asList(String.class, Integer.class, Object.class);
    }

    @Test
    @DisplayName("isObjectFinal() should always return true")
    void testIsObjectFinalReturnsTrue() {
        // Given: a freshly created ConvertableFactory (handled in @BeforeEach)
        // When: the method under test is invoked
        boolean result = factory.isObjectFinal();
        // Then: it must return true
        assertTrue(result, "ConvertableFactory.isObjectFinal() should return true");
    }

    @ParameterizedTest(name = "ConvertableFactory<{0}>.isObjectFinal() returns true")
    @MethodSource("genericTypesProvider")
    void testIsObjectFinalWithVariousGenerics(Class<?> type) {
        // Given a factory instantiated with a different generic type
        ConvertableFactory<?> localFactory = new ConvertableFactory<>(type);
        // When
        boolean result = localFactory.isObjectFinal();
        // Then
        assertTrue(result, () -> "isObjectFinal() should return true for ConvertableFactory<" + type.getSimpleName() + ">");
    }

    /* -------------------------------------------------------------
     *  Subclassing – anonymous and named subclasses that do not
     *  override isObjectFinal().
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Anonymous subclass without override still returns true")
    void testAnonymousSubclass() {
        // Anonymous subclass extending ConvertableFactory<Object>
        ConvertableFactory<Object> anonFactory = new ConvertableFactory<Object>(Object.class) {
        };
        assertTrue(anonFactory.isObjectFinal(), "Anonymous subclass should inherit isObjectFinal() returning true");
    }

    @Test
    @DisplayName("Named subclass without override still returns true")
    void testNamedSubclass() {
        MyFactory myFactory = new MyFactory();
        assertTrue(myFactory.isObjectFinal(), "Named subclass should inherit isObjectFinal() returning true");
    }

    /* -------------------------------------------------------------
     *  Interaction with other methods – ensure they do not affect
     *  the result of isObjectFinal().
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Calling getType() before isObjectFinal() still returns true")
//     void testGetTypeBeforeIsObjectFinal() {
//         // Spy the real instance so we can stub abstract methods without losing the real isObjectFinal()
//         @SuppressWarnings("unchecked")
//         ConvertableFactory<String> spyFactory = (ConvertableFactory<String>) spy(new ConvertableFactory<>(String.class));
//         // Stub getType() – the actual implementation is irrelevant for this test
//         doReturn(String.class).when(spyFactory).getType();
//         // Call getType() first
//         Class<?> type = spyFactory.getType();
//         assertEquals(String.class, type, "Stubbed getType() should return String.class");
//         // Then verify isObjectFinal() still returns true
//         assertTrue(spyFactory.isObjectFinal(), "isObjectFinal() must remain true after getType() invocation");
//     }

//     @Test
//     @DisplayName("Calling newInstance() before isObjectFinal() still returns true")
//     void testNewInstanceBeforeIsObjectFinal() {
//         @SuppressWarnings("unchecked")
//         ConvertableFactory<String> spyFactory = (ConvertableFactory<String>) spy(new ConvertableFactory<>(String.class));
//         // Stub newInstance() to return a dummy object
//         doReturn("dummy").when(spyFactory).newInstance(any(Class.class), any(JsonObject.class), any(Resolver.class));
//         // Invoke newInstance()
//         Object instance = spyFactory.newInstance(String.class, mock(JsonObject.class), mock(Resolver.class));
//         assertEquals("dummy", instance, "Stubbed newInstance() should return the dummy string");
//         // Verify isObjectFinal() still returns true
//         assertTrue(spyFactory.isObjectFinal(), "isObjectFinal() must remain true after newInstance() invocation");
//     }

    /* -------------------------------------------------------------
     *  Null reference – invoking the method on a null reference must
     *  throw NullPointerException.
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Invoking isObjectFinal() on a null reference throws NPE")
    void testNullReference() {
        ConvertableFactory<?> nullFactory = null;
        assertThrows(NullPointerException.class, () -> nullFactory.isObjectFinal(), "Calling isObjectFinal() on a null reference should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Concurrent access – multiple threads calling isObjectFinal()
     *  simultaneously must all receive true without race conditions.
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Concurrent calls to isObjectFinal() all return true")
    void testConcurrentAccess() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            // Submit a bunch of callables that invoke isObjectFinal()
            List<Callable<Boolean>> tasks = Collections.nCopies(THREAD_COUNT, () -> factory.isObjectFinal());
            // Gather futures
            List<Future<Boolean>> futures = executor.invokeAll(tasks);
            // Verify each result is true
            for (Future<Boolean> f : futures) {
                assertTrue(f.get(), "Each concurrent invocation of isObjectFinal() must return true");
            }
        } finally {
            executor.shutdownNow();
        }
    }
}