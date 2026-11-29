package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Unsafe_allocateInstance_1_SDTest {

    /**
     * Simple class whose constructor will set a flag and throw an exception.
     * If {@code Unsafe.allocateInstance} works correctly, the constructor must NOT be executed.
     */
    static class TestClass {
        static boolean constructorCalled = false;
        int value = 42; // non‑default value to verify default initialization

        public TestClass() {
            constructorCalled = true;
            throw new RuntimeException("Constructor should not be invoked by allocateInstance");
        }
    }

    @Test
    public void testAllocateInstance() throws Exception {
        // Ensure the flag is cleared before the test
        TestClass.constructorCalled = false;

        // Obtain an instance of the wrapper Unsafe and allocate an object without invoking its constructor
        Unsafe unsafe = new Unsafe();                     // <-- obtain an Unsafe instance
        Object raw = unsafe.allocateInstance(TestClass.class);

        // Basic sanity checks
        assertNotNull("allocateInstance should return a non‑null object", raw);
        assertTrue("Returned object must be an instance of TestClass", raw instanceof TestClass);

        // Verify that the constructor was never called
        assertFalse("Constructor must not have been executed", TestClass.constructorCalled);

        // Verify that fields have their default values (i.e., not the value set in the field initializer)
        TestClass instance = (TestClass) raw;
        assertEquals("Field 'value' should be default‑initialized to 0", 0, instance.value);
    }
}
