package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Unsafe_allocateInstance_1_SBTest {

    // Simple class whose constructor we can detect if it runs
    public static class TestClass {
        static boolean constructorCalled = false;
        int value = 0;

        public TestClass() {
            constructorCalled = true;
            value = 42; // would be set only if constructor runs
        }
    }

    @Test
    public void testAllocateInstance() throws Exception {
        // Reset static flag in case other tests have run before this one
        TestClass.constructorCalled = false;

        Unsafe unsafe = new Unsafe();

        // ---- Successful allocation without invoking the constructor ----
        TestClass instance = (TestClass) unsafe.allocateInstance(TestClass.class);
        assertNotNull("allocateInstance should return a non‑null object", instance);
        // The constructor should NOT have been called
        assertFalse("Constructor must not have been executed", TestClass.constructorCalled);
        // The field should retain its default value (0), not the value set in the constructor (42)
        assertEquals("Field 'value' should be the default (0) because constructor was bypassed",
                     0, instance.value);

        // ---- Passing a null class should result in a JsonIoException ----
        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException when allocating instance of null class");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the null class name
            assertThat(e.getMessage(), Matchers.containsString("Unable to create instance of class: null"));
        }
    }
}
