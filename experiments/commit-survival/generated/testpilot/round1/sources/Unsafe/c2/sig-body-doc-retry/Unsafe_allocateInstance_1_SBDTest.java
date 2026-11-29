package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Unsafe_allocateInstance_1_SBDTest {

    /** Simple class whose constructor should never be invoked by Unsafe.allocateInstance */
    public static class TestClass {
        static boolean constructorCalled = false;
        int intValue = 5;               // field initializer (should be ignored)
        String strValue = "init";       // field initializer (should be ignored)

        public TestClass() {
            constructorCalled = true;
            throw new AssertionError("Constructor should not be called");
        }
    }

    @Test
    public void testAllocateInstance() throws Exception {   // <-- added throws clause
        Unsafe unsafe = new Unsafe();

        // -----------------------------------------------------------------
        // 1. Allocate an instance without invoking the constructor
        // -----------------------------------------------------------------
        Object raw = unsafe.allocateInstance(TestClass.class);
        assertNotNull("allocateInstance returned null", raw);
        assertTrue("Returned object is not a TestClass", raw instanceof TestClass);

        // Verify that the constructor was never called
        assertFalse("Constructor was unexpectedly invoked", TestClass.constructorCalled);

        // Verify that field initializers were NOT executed (default values)
        TestClass instance = (TestClass) raw;
        assertEquals("int field should have default value 0", 0, instance.intValue);
        assertNull("String field should have default value null", instance.strValue);

        // -----------------------------------------------------------------
        // 2. Passing a null class should result in JsonIoException
        // -----------------------------------------------------------------
        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException when class argument is null");
        } catch (JsonIoException e) {
            // Expected path – optionally verify the message contains the class name placeholder
            assertTrue(e.getMessage().contains("null"));
        }
    }
}
