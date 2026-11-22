package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonReader;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StackTraceElementFactory_isObjectFinal_Test {

    private StackTraceElementFactory factory;

    /**
     * Functional interface used for the parameterised test – throws {@link Exception}
     * because reflection may raise checked exceptions.
     */
    @FunctionalInterface
    private interface CallableBoolean {

        boolean call() throws Exception;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        factory = new StackTraceElementFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up after each test if needed
        factory = null;
    }

    /**
     * Provides lambdas that invoke {@code isObjectFinal()} via different mechanisms.
     */
    private static Stream<Arguments> nonExceptionalCallProvider() {
        StackTraceElementFactory instance = new StackTraceElementFactory();
        JsonReader.ClassFactory iface = instance;
        StackTraceElementFactory anon = new StackTraceElementFactory() {
        };
        return Stream.of(Arguments.of("Direct call on instance", (CallableBoolean) instance::isObjectFinal), Arguments.of("Interface reference call", (CallableBoolean) iface::isObjectFinal), Arguments.of("Anonymous subclass call", (CallableBoolean) anon::isObjectFinal), Arguments.of("Reflection call", (CallableBoolean) () -> {
            Method m = StackTraceElementFactory.class.getMethod("isObjectFinal");
            return (Boolean) m.invoke(instance);
        }));
    }

    @Test
    @DisplayName("isObjectFinal should always return true")
    void isObjectFinal_returnsTrue() {
        // Given – factory is already instantiated in @BeforeEach
        // When
        boolean result = factory.isObjectFinal();
        // Then
        assertTrue(result, "StackTraceElementFactory.isObjectFinal() must return true");
    }

    @Test
    @DisplayName("Direct call on a newly created instance returns true")
    void directCall_newInstance_returnsTrue() {
        StackTraceElementFactory fresh = new StackTraceElementFactory();
        assertTrue(fresh.isObjectFinal(), "Direct invocation on a new instance must return true");
    }

    @Test
    @DisplayName("Interface reference call returns true")
    void interfaceReference_returnsTrue() {
        // up‑cast
        JsonReader.ClassFactory iface = new StackTraceElementFactory();
        assertTrue(iface.isObjectFinal(), "Calling via JsonReader.ClassFactory reference must return true");
    }

    @Test
    @DisplayName("Reflection invocation returns true")
    void reflectionInvocation_returnsTrue() throws Exception {
        Method m = StackTraceElementFactory.class.getMethod("isObjectFinal");
        Object result = m.invoke(factory);
        assertTrue((Boolean) result, "Reflection call must return true");
    }

    @Test
    @DisplayName("Multiple consecutive calls all return true")
    void multipleCalls_idempotent() {
        for (int i = 0; i < 3; i++) {
            assertTrue(factory.isObjectFinal(), "Call #" + (i + 1) + " should still return true");
        }
    }

    @Test
    @DisplayName("Anonymous subclass inherits true result")
    void anonymousSubclass_inheritsTrue() {
        StackTraceElementFactory anon = new StackTraceElementFactory() {
        };
        assertTrue(anon.isObjectFinal(), "Anonymous subclass must inherit true result from superclass");
    }

    @Test
    @DisplayName("Invoking via reflection on a null reference throws NPE")
    void nullInstance_reflection_throwsNPE() throws NoSuchMethodException {
        Method m = StackTraceElementFactory.class.getMethod("isObjectFinal");
        // The reflective call on a null target should throw InvocationTargetException
        // whose cause is a NullPointerException.
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(null), "Reflection invoke on null should wrap NPE in InvocationTargetException");
        Throwable cause = ite.getCause();
        assertNotNull(cause, "The cause of InvocationTargetException must not be null");
        assertTrue(cause instanceof NullPointerException, "The cause of InvocationTargetException must be NullPointerException");
        // For completeness we keep a reference of the expected type.
        NullPointerException npe = (NullPointerException) cause;
        assertNotNull(npe, "The extracted NullPointerException should not be null");
    }

    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("nonExceptionalCallProvider")
    @DisplayName("All non‑exceptional call styles must return true")
    void allCallStyles_returnTrue(String description, CallableBoolean call) throws Exception {
        assertTrue(call.call(), description);
    }
}
