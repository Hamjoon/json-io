package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

class ThrowableFactory_isObjectFinal_Test {

    private ThrowableFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid any unintended state sharing.
        factory = new ThrowableFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly required but keeps the pattern consistent.
        factory = null;
    }

    @Test
    @DisplayName("isObjectFinal() should always return false")
    void testIsObjectFinalReturnsFalse() {
        // GIVEN: a fresh ThrowableFactory instance (created in @BeforeEach)
        // WHEN
        boolean result = factory.isObjectFinal();
        // THEN
        assertFalse(result, "ThrowableFactory.isObjectFinal() must return false");
    }

    @Test
    @DisplayName("Multiple calls to isObjectFinal() consistently return false")
    void testIsObjectFinalIdempotent() {
        // GIVEN: a fresh instance
        // WHEN / THEN: call several times and verify each result
        for (int i = 0; i < 5; i++) {
            assertFalse(factory.isObjectFinal(), "Call #" + (i + 1) + " of isObjectFinal() should return false");
        }
    }

    @Test
    @DisplayName("Two separate instances each return false")
    void testIsObjectFinalTwoSeparateInstances() {
        // GIVEN: two independent instances
        ThrowableFactory first = new ThrowableFactory();
        ThrowableFactory second = new ThrowableFactory();
        // WHEN / THEN
        assertFalse(first.isObjectFinal(), "First instance must return false from isObjectFinal()");
        assertFalse(second.isObjectFinal(), "Second instance must also return false from isObjectFinal()");
    }

    @Test
    @DisplayName("Instantiate ThrowableFactory via reflection and verify isObjectFinal()")
    void testIsObjectFinalReflectionInstantiation() throws Exception {
        // GIVEN: class object obtained via its fully‑qualified name
        Class<?> clazz = Class.forName("com.cedarsoftware.io.factory.ThrowableFactory");
        Constructor<?> ctor = clazz.getDeclaredConstructor();
        // in case the constructor is not public
        ctor.setAccessible(true);
        // WHEN: create a new instance reflectively
        Object instance = ctor.newInstance();
        // THEN: the method must still return false
        assertTrue(instance instanceof ThrowableFactory, "Reflectively created object should be an instance of ThrowableFactory");
        assertFalse(((ThrowableFactory) instance).isObjectFinal(), "isObjectFinal() must return false even when the object is created via reflection");
    }

    @Test
    @DisplayName("Invoke isObjectFinal() via reflection (Method.invoke)")
    void testIsObjectFinalReflectionInvocation() throws Exception {
        // GIVEN: a normal instance and the Method object for isObjectFinal()
        Method method = ThrowableFactory.class.getDeclaredMethod("isObjectFinal");
        // not strictly necessary as the method is public
        method.setAccessible(true);
        // WHEN: invoke the method reflectively
        Object result = method.invoke(factory);
        // THEN: the returned value must be false
        assertTrue(result instanceof Boolean, "Method should return a Boolean");
        assertFalse((Boolean) result, "Reflective invocation of isObjectFinal() must return false");
    }

    @Test
    @DisplayName("Calling isObjectFinal() through the JsonReader.ClassFactory interface")
    void testIsObjectFinalInterfaceCast() {
        // GIVEN: a reference typed as the interface
        com.cedarsoftware.io.JsonReader.ClassFactory iface = factory;
        // WHEN
        boolean result = iface.isObjectFinal();
        // THEN
        assertFalse(result, "Calling isObjectFinal() via the JsonReader.ClassFactory interface must return false");
    }
}
