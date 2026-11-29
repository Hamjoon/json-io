package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Unsafe_allocateInstance_1_STest {

    // A simple class whose constructor should NOT be executed when allocateInstance is used.
    private static class TestClass {
        // This flag will be set to true if the constructor runs.
        static boolean constructorInvoked = false;

        // Instance fields with initializers – these are also set by the constructor.
        int intValue = 42;
        String stringValue = "initialized";

        public TestClass() {
            constructorInvoked = true;
        }
    }

    @Test
    public void testAllocateInstance() throws Exception {
        // Reset the flag in case other tests have run.
        TestClass.constructorInvoked = false;

        // Obtain an Unsafe instance – the library provides a static accessor.
        // The correct accessor method in the current version of the library is
        // getUnsafeInstance(), not getUnsafe().
        Unsafe unsafe = Unsafe.getUnsafeInstance();

        // Allocate an instance without invoking the constructor.
        Object raw = unsafe.allocateInstance(TestClass.class);
        assertNotNull("allocateInstance returned null", raw);
        assertTrue("Returned object is not an instance of TestClass", raw instanceof TestClass);

        TestClass instance = (TestClass) raw;

        // The constructor must not have been called.
        assertFalse("Constructor was invoked during allocateInstance", TestClass.constructorInvoked);

        // Field initializers are also skipped, so they should hold default values.
        assertEquals("int field should have default value 0", 0, instance.intValue);
        assertNull("String field should be null by default", instance.stringValue);
    }
}
