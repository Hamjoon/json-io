package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class Unsafe_allocateInstance_Test {

    /**
     * The instance created by the real constructor – may be {@code null} if Unsafe is unavailable.
     */
    private static Unsafe realUnsafe;

    /**
     * A fresh instance used for the “exception‑injection” tests.
     */
    private Unsafe testUnsafe;

    /**
     * Simple POJO used for the successful allocation test.
     */
    static class Dummy {

        private Dummy() {
            /* private ctor – should not be called by Unsafe */
        }
    }

    /**
     * Target class used throughout the test matrix.
     */
    static class TestTarget {

        private TestTarget() {
            /* private ctor – should not be called by Unsafe */
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        try {
            // may throw JsonIoException
            realUnsafe = new Unsafe();
        } catch (Throwable t) {
            // If the environment does not provide sun.misc.Unsafe we simply keep the reference null.
            realUnsafe = null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh Unsafe instance for the tests that manipulate its private fields.
        // If the real constructor fails we fall back to a mock‑construction that does not touch
        // the unavailable sun.misc.Unsafe class.
        if (realUnsafe != null) {
            // real constructor – should succeed
            testUnsafe = new Unsafe();
        } else {
            // Mock the constructor path – we only need an object we can inject a Method into.
            testUnsafe = Mockito.mock(Unsafe.class, Mockito.CALLS_REAL_METHODS);
            // Set the mandatory private fields to dummy values so that allocateInstance() can be called.
            Field sunUnsafeField = Unsafe.class.getDeclaredField("sunUnsafe");
            sunUnsafeField.setAccessible(true);
            sunUnsafeField.set(testUnsafe, new Object());
            Field methodField = Unsafe.class.getDeclaredField("allocateInstance");
            methodField.setAccessible(true);
            // a harmless Method placeholder – will be replaced in the individual tests
            methodField.set(testUnsafe, Object.class.getMethod("toString"));
        }
    }

    @AfterEach
    void teardownAfterEach() {
        testUnsafe = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        realUnsafe = null;
    }

    /**
     * Convenience method to replace the private {@code allocateInstance} field with the supplied {@code Method}.
     */
    private void setAllocateInstanceMethod(Method method) throws Exception {
        Field methodField = Unsafe.class.getDeclaredField("allocateInstance");
        methodField.setAccessible(true);
        methodField.set(testUnsafe, method);
    }

    @Test
    void allocateInstance_successfulCreation() {
        assumeTrue(realUnsafe != null, "sun.misc.Unsafe not available – skipping real allocation test");
        Dummy instance = (Dummy) realUnsafe.allocateInstance(Dummy.class);
        assertNotNull(instance, "Unsafe.allocateInstance should return a non‑null instance");
        assertTrue(instance instanceof Dummy, "Returned object must be of the requested type");
    }

    @Test
    void allocateInstance_throwsJsonIoException_onIllegalAccess() throws Exception {
        // Replace the internal Method with a mock that throws IllegalAccessException
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(new IllegalAccessException("mocked illegal access"));
        Field methodField = Unsafe.class.getDeclaredField("allocateInstance");
        methodField.setAccessible(true);
        methodField.set(testUnsafe, mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(String.class));
        assertTrue(ex.getMessage().contains("Unable to create instance of class"));
        assertTrue(ex.getCause() instanceof IllegalAccessException);
    }

    @Test
    void allocateInstance_throwsJsonIoException_onInvocationTargetException() throws Exception {
        // Create a cause exception that should be wrapped
        NullPointerException cause = new NullPointerException("inner cause");
        InvocationTargetException ite = new InvocationTargetException(cause);
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(ite);
        Field methodField = Unsafe.class.getDeclaredField("allocateInstance");
        methodField.setAccessible(true);
        methodField.set(testUnsafe, mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(Integer.class));
        assertTrue(ex.getMessage().contains("Unable to create instance of class"));
        // The JsonIoException should wrap the original cause (the NullPointerException)
        assertSame(cause, ex.getCause(), "The cause of the JsonIoException must be the original exception");
    }

    /**
     * Successful allocation when the underlying method returns {@code null}.
     */
    @Test
    void allocateInstance_successfulCreation_nullReturn() throws Exception {
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenReturn(// simulate sunUnsafe.allocateInstance returning null
        null);
        setAllocateInstanceMethod(mockedMethod);
        Object result = testUnsafe.allocateInstance(TestTarget.class);
        assertNull(result, "allocateInstance should propagate a null return value");
    }

    /**
     * IllegalArgumentException should be wrapped in JsonIoException.
     */
    @Test
    void allocateInstance_throwsJsonIoException_onIllegalArgumentException() throws Exception {
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(new IllegalArgumentException("mocked illegal argument"));
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(TestTarget.class));
        assertTrue(ex.getMessage().contains("Unable to create instance of class"));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    /**
     * IllegalArgumentException with {@code null} class argument.
     */
    @Test
    void allocateInstance_throwsJsonIoException_onIllegalArgumentException_nullClass() throws Exception {
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(new IllegalArgumentException("mocked illegal argument"));
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(null));
        assertTrue(ex.getMessage().contains("class: null"));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    /**
     * IllegalArgumentException when a primitive class is supplied (int.class).
     */
    @Test
    void allocateInstance_throwsJsonIoException_onIllegalArgumentException_primitiveClass() throws Exception {
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(new IllegalArgumentException("primitive not allowed"));
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(int.class));
        assertTrue(ex.getMessage().contains("class: int"));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    /**
     * IllegalAccessException when a primitive class is supplied (boolean.class).
     */
    @Test
    void allocateInstance_throwsJsonIoException_onIllegalAccessException_primitiveClass() throws Exception {
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(new IllegalAccessException("primitive illegal access"));
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(boolean.class));
        assertTrue(ex.getMessage().contains("class: boolean"));
        assertTrue(ex.getCause() instanceof IllegalAccessException);
    }

    /**
     * InvocationTargetException with a non‑null RuntimeException cause.
     */
    @Test
    void allocateInstance_throwsJsonIoException_onInvocationTargetException_withCause() throws Exception {
        RuntimeException cause = new RuntimeException("inner cause");
        InvocationTargetException ite = new InvocationTargetException(cause);
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(ite);
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(TestTarget.class));
        assertTrue(ex.getMessage().contains("class: com.cedarsoftware.io.Unsafe_allocateInstance_Test$TestTarget"));
        assertSame(cause, ex.getCause(), "Cause should be the original RuntimeException");
    }

    /**
     * InvocationTargetException without a cause – the exception itself should be wrapped.
     */
    @Test
    void allocateInstance_throwsJsonIoException_onInvocationTargetException_withoutCause() throws Exception {
        InvocationTargetException ite = new InvocationTargetException(null);
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(ite);
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(TestTarget.class));
        assertTrue(ex.getMessage().contains("class: com.cedarsoftware.io.Unsafe_allocateInstance_Test$TestTarget"));
        assertSame(ite, ex.getCause(), "Cause should be the InvocationTargetException itself");
    }

    /**
     * InvocationTargetException without cause and a {@code null} class argument.
     */
    @Test
    void allocateInstance_throwsJsonIoException_onInvocationTargetException_withoutCause_nullClass() throws Exception {
        InvocationTargetException ite = new InvocationTargetException(null);
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(ite);
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(null));
        assertTrue(ex.getMessage().contains("class: null"));
        assertSame(ite, ex.getCause(), "Cause should be the InvocationTargetException itself");
    }

    /**
     * InvocationTargetException whose cause is an Error (AssertionError).
     */
    @Test
    void allocateInstance_throwsJsonIoException_onInvocationTargetException_causeIsError() throws Exception {
        AssertionError cause = new AssertionError("assertion failed");
        InvocationTargetException ite = new InvocationTargetException(cause);
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(ite);
        setAllocateInstanceMethod(mockedMethod);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> testUnsafe.allocateInstance(TestTarget.class));
        assertTrue(ex.getMessage().contains("class: com.cedarsoftware.io.Unsafe_allocateInstance_Test$TestTarget"));
        assertSame(cause, ex.getCause(), "Cause should be the original AssertionError");
    }

    /**
     * When {@code sunUnsafe} is {@code null}, a NullPointerException is expected before any wrapping.
     */
    @Test
    void allocateInstance_nullSunUnsafe_throwsNPE() throws Exception {
        // Set sunUnsafe to null, keep a valid Method placeholder
        Field sunUnsafeField = Unsafe.class.getDeclaredField("sunUnsafe");
        sunUnsafeField.setAccessible(true);
        sunUnsafeField.set(testUnsafe, null);
        // Ensure allocateInstance method is a harmless placeholder
        Method placeholder = Object.class.getMethod("toString");
        setAllocateInstanceMethod(placeholder);
        assertThrows(NullPointerException.class, () -> testUnsafe.allocateInstance(TestTarget.class), "Calling allocateInstance with a null sunUnsafe should throw NullPointerException");
    }

    /**
     * When the {@code allocateInstance} Method field is {@code null}, a NullPointerException is expected.
     */
    @Test
    void allocateInstance_nullAllocateInstanceMethod_throwsNPE() throws Exception {
        // Set allocateInstance Method to null, keep sunUnsafe non‑null
        Field sunUnsafeField = Unsafe.class.getDeclaredField("sunUnsafe");
        sunUnsafeField.setAccessible(true);
        sunUnsafeField.set(testUnsafe, new Object());
        Field methodField = Unsafe.class.getDeclaredField("allocateInstance");
        methodField.setAccessible(true);
        methodField.set(testUnsafe, null);
        assertThrows(NullPointerException.class, () -> testUnsafe.allocateInstance(TestTarget.class), "Calling allocateInstance with a null Method should throw NullPointerException");
    }

    /**
     * An unchecked RuntimeException thrown by the reflected method should propagate unchanged.
     */
    @Test
    void allocateInstance_unexpectedRuntimeException_propagates() throws Exception {
        RuntimeException boom = new RuntimeException("boom");
        Method mockedMethod = Mockito.mock(Method.class);
        Mockito.when(mockedMethod.invoke(Mockito.any(), Mockito.any())).thenThrow(boom);
        setAllocateInstanceMethod(mockedMethod);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> testUnsafe.allocateInstance(TestTarget.class));
        assertSame(boom, ex, "The original RuntimeException should propagate unchanged");
    }
}
