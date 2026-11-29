package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Unsafe_allocateInstance_1_SBTest {

    // Simple class whose constructor sets a flag – we can verify the constructor was NOT invoked.
    public static class TestClass {
        static boolean constructorCalled = false;

        public TestClass() {
            constructorCalled = true;
        }

        // Reset flag for each test run
        static void reset() {
            constructorCalled = false;
        }
    }

    @Test
    public void testAllocateInstance() throws Exception {
        // Arrange
        Unsafe unsafe = new Unsafe();
        TestClass.reset();

        // Act – allocate without invoking the constructor
        Object instance = unsafe.allocateInstance(TestClass.class);

        // Assert – instance is created and constructor was NOT called
        assertNotNull("allocateInstance should not return null", instance);
        assertTrue("Instance should be of type TestClass", instance instanceof TestClass);
        assertFalse("Constructor should not have been executed", TestClass.constructorCalled);

        // Act & Assert – passing null should result in a JsonIoException with an appropriate message
        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException when clazz is null");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to create instance of class: null"));
        }
    }
}
