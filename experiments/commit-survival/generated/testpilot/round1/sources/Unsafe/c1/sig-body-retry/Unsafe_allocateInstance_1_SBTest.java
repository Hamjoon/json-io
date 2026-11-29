package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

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
        assertNotNull(instance, "allocateInstance should not return null");
        assertTrue(instance instanceof TestClass, "Instance should be of type TestClass");
        assertFalse(TestClass.constructorCalled, "Constructor should not have been executed");

        // Act & Assert – passing null should result in a JsonIoException with an appropriate message
        JsonIoException exception = assertThrows(JsonIoException.class, () -> unsafe.allocateInstance(null));
        assertThat(exception.getMessage(), containsString("Unable to create instance of class: null"));
    }
}
