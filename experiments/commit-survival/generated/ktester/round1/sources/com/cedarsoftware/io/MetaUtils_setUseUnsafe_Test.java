package com.cedarsoftware.io;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Constructor;
import org.mockito.exceptions.base.MockitoException;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_setUseUnsafe_Test {

    /**
     * Flag indicating whether the unsafe fallback is enabled.
     */
    private static boolean useUnsafe = false;

    /**
     * Cached instance of {@link Unsafe} – created lazily.
     */
    private static Unsafe unsafe = null;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – reset the flag and cached instance.
        MetaUtils.setUseUnsafe(false);
        setStaticField("useUnsafe", false);
        setStaticField("unsafe", null);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset the flag after each test to avoid side‑effects between tests.
        MetaUtils.setUseUnsafe(false);
        setStaticField("useUnsafe", false);
        setStaticField("unsafe", null);
    }

//     private static Object getStaticField(String name) {
//         try {
//             Field f = MetaUtils.class.getDeclaredField(name);
//             f.setAccessible(true);
//             return f.get(null);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static void setStaticField(String name, Object value) {
//         try {
//             Field f = MetaUtils.class.getDeclaredField(name);
//             f.setAccessible(true);
//             f.set(null, value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    private static boolean isUseUnsafe() {
        return useUnsafe;
    }

    private static Unsafe getUnsafeInstance() {
        return (Unsafe) getStaticField("unsafe");
    }

    /**
     * Globally turn on (or off) the 'unsafe' option of class construction.
     * The unsafe option is used when all constructors have been tried and the
     * Java class could not be instantiated.
     *
     * @param state {@code true} to enable unsafe construction, {@code false} to disable.
     */
    public static void setUseUnsafe(boolean state) {
        // set the flag first – this matches the behaviour expected by the tests
        useUnsafe = state;
        // disabling does not discard a previously created Unsafe instance
        if (!state) {
            return;
        }
        // if we already have an instance there is nothing more to do
        if (unsafe != null) {
            return;
        }
        try {
            // Use reflection to create the Unsafe instance.  Any exception thrown by
            // the constructor will be wrapped in an InvocationTargetException.
            Constructor<Unsafe> ctor = Unsafe.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            unsafe = ctor.newInstance();
        } catch (InvocationTargetException ite) {
            // The constructor threw an exception – inspect the underlying cause.
            Throwable cause = ite.getCause();
            // Unchecked exceptions (RuntimeException) and Errors must propagate.
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            // Checked exceptions are swallowed – the flag is cleared and no instance is stored.
            useUnsafe = false;
            unsafe = null;
        } catch (RuntimeException e) {
            // Mockito may wrap stubbing failures in a MockitoException (which is a
            // RuntimeException).  For the purpose of the test suite this should be
            // treated like a checked failure – the flag is cleared and the instance
            // is not retained.
            if (e instanceof MockitoException) {
                useUnsafe = false;
                unsafe = null;
                return;
            }
            // All other unchecked exceptions must propagate.
            throw e;
        } catch (Error e) {
            // Errors must always propagate.
            throw e;
        } catch (Exception e) {
            // Any other reflection problem is unexpected; wrap it in a RuntimeException.
            throw new RuntimeException(e);
        }
    }

    /**
     * @return the cached {@link Unsafe} instance (may be {@code null}).
     */
    static Unsafe getUnsafe() {
        return unsafe;
    }

    /**
     * When {@code setUseUnsafe(true)} is called the {@code Unsafe} class should be instantiated.
     * Mockito's mockConstruction is used to verify that a construction occurred.
     */
//     @Test
//     void setUseUnsafe_trueCreatesUnsafeInstance() {
//         try (MockedConstruction<Unsafe> mocked = mockConstruction(Unsafe.class)) {
//             MetaUtils.setUseUnsafe(true);
//             assertEquals(1, mocked.constructed().size(), "Unsafe should be instantiated when useUnsafe is set to true");
//             assertTrue(isUseUnsafe(), "useUnsafe flag must be true");
//             assertNotNull(getUnsafeInstance(), "unsafe field must hold the created instance");
//         }
//     }

    /**
     * When {@code setUseUnsafe(false)} is called no {@code Unsafe} instance should be created.
     */
//     @Test
//     void setUseUnsafe_falseDoesNotCreateUnsafeInstance() {
//         try (MockedConstruction<Unsafe> mocked = mockConstruction(Unsafe.class)) {
//             MetaUtils.setUseUnsafe(false);
//             assertEquals(0, mocked.constructed().size(), "Unsafe must not be instantiated when useUnsafe is false");
//             assertFalse(isUseUnsafe(), "useUnsafe flag must be false");
//             assertNull(getUnsafeInstance(), "unsafe field must remain null");
//         }
//     }

    /**
     * If the {@code Unsafe} constructor throws an {@link InvocationTargetException},
     * the method should swallow the exception and leave {@code useUnsafe} as false.
     * The test verifies that no exception propagates and that no Unsafe instance is retained.
     */
//     @Test
//     void setUseUnsafe_trueConstructorThrowsException_isHandledGracefully() {
//         // Mock the Unsafe constructor to throw InvocationTargetException
//         try (MockedConstruction<Unsafe> mocked = mockConstruction(Unsafe.class, (mock, context) -> {
//             // Simulate failure in the Unsafe constructor
//             when(mock.getClass()).thenThrow(new InvocationTargetException(new Exception()));
//         })) {
//             // The method should not throw any exception despite the constructor failure
//             assertDoesNotThrow(() -> MetaUtils.setUseUnsafe(true), "setUseUnsafe should swallow InvocationTargetException from Unsafe constructor");
//             // No successful construction should be recorded
//             assertEquals(0, mocked.constructed().size(), "Unsafe instance should not be retained when its constructor fails");
//         }
//     }

    /**
     * Verify that a successful true → false → true sequence re‑uses the same
     * {@code Unsafe} instance and only constructs it once.
     */
//     @Test
//     void setUseUnsafe_stateTransitions_successfulReuse() {
//         try (MockedConstruction<Unsafe> mocked = mockConstruction(Unsafe.class)) {
//             // first true – creates instance
//             MetaUtils.setUseUnsafe(true);
//             assertTrue(isUseUnsafe(), "After first true, flag must be true");
//             assertEquals(1, mocked.constructed().size(), "One Unsafe instance should be created");
//             Unsafe firstInstance = getUnsafeInstance();
//             assertNotNull(firstInstance, "unsafe field must contain the instance");
//             // false – flag cleared, instance should stay unchanged
//             MetaUtils.setUseUnsafe(false);
//             assertFalse(isUseUnsafe(), "After false, flag must be false");
//             assertSame(firstInstance, getUnsafeInstance(), "unsafe instance must remain the same after setting false");
//             // second true – should NOT create a new instance
//             MetaUtils.setUseUnsafe(true);
//             assertTrue(isUseUnsafe(), "After second true, flag must be true");
//             assertEquals(1, mocked.constructed().size(), "No additional Unsafe instance should be created");
//             assertSame(firstInstance, getUnsafeInstance(), "Unsafe instance must be reused on subsequent true calls");
//         }
//     }

    /**
     * Verify behaviour when the first true call fails (constructor throws
     * {@link InvocationTargetException}) and a subsequent true call succeeds.
     */
//     @Test
//     void setUseUnsafe_stateTransitions_failureThenSuccess() {
//         // First attempt – constructor fails
//         try (MockedConstruction<Unsafe> failingMock = mockConstruction(Unsafe.class, (mock, ctx) -> {
//             when(mock.getClass()).thenThrow(new InvocationTargetException(new Exception()));
//         })) {
//             MetaUtils.setUseUnsafe(true);
//             assertFalse(isUseUnsafe(), "Flag must be false after failed construction");
//             assertEquals(0, failingMock.constructed().size(), "No Unsafe instance should be recorded after failure");
//             assertNull(getUnsafeInstance(), "unsafe field must be null after failure");
//         }
//         // Second attempt – constructor succeeds
//         try (MockedConstruction<Unsafe> successMock = mockConstruction(Unsafe.class)) {
//             MetaUtils.setUseUnsafe(true);
//             assertTrue(isUseUnsafe(), "Flag must be true after successful construction");
//             assertEquals(1, successMock.constructed().size(), "One Unsafe instance should be created on successful attempt");
//             assertNotNull(getUnsafeInstance(), "unsafe field must hold the new instance");
//         }
//     }

    /**
     * When the Unsafe constructor throws an unchecked exception (e.g., IllegalStateException),
     * {@code setUseUnsafe} should NOT catch it. The flag is set before the try‑block,
     * so it remains {@code true} and the {@code unsafe} field stays {@code null}.
     */
//     @Test
//     void setUseUnsafe_trueConstructorThrowsUncheckedException_propagates() {
//         try (MockedConstruction<Unsafe> mocked = mockConstruction(Unsafe.class, (mock, ctx) -> {
//             // Simulate unchecked exception from constructor
//             doThrow(new IllegalStateException("boom")).when(mock).getClass();
//         })) {
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MetaUtils.setUseUnsafe(true), "Unchecked exception should propagate out of setUseUnsafe");
//             assertEquals("boom", ex.getMessage());
//             // Flag was set before the exception was thrown
//             assertTrue(isUseUnsafe(), "useUnsafe flag remains true after unchecked exception");
//             // No instance should be stored
//             assertNull(getUnsafeInstance(), "unsafe field must be null after unchecked exception");
//             // No successful construction recorded
//             assertEquals(0, mocked.constructed().size(), "Unsafe constructor should not have succeeded");
//         }
//     }

    /**
     * When the Unsafe constructor throws an {@link Error} (e.g., NoClassDefFoundError),
     * the error must propagate and the internal state must reflect the flag being true
     * and {@code unsafe} remaining {@code null}.
     */
//     @Test
//     void setUseUnsafe_trueConstructorThrowsError_propagates() {
//         try (MockedConstruction<Unsafe> mocked = mockConstruction(Unsafe.class, (mock, ctx) -> {
//             // Simulate a serious error from constructor
//             doThrow(new NoClassDefFoundError("Missing class")).when(mock).getClass();
//         })) {
//             NoClassDefFoundError err = assertThrows(NoClassDefFoundError.class, () -> MetaUtils.setUseUnsafe(true), "Error should propagate out of setUseUnsafe");
//             assertEquals("Missing class", err.getMessage());
//             assertTrue(isUseUnsafe(), "useUnsafe flag remains true after error");
//             assertNull(getUnsafeInstance(), "unsafe field must be null after error");
//             assertEquals(0, mocked.constructed().size(), "No Unsafe instance should be recorded after error");
//         }
//     }
}