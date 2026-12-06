package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonReader;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class RecordFactory_isObjectFinal_Test {

    /**
     * Instance of the class under test, created once for all tests.
     */
    private static RecordFactory recordFactory;

    @BeforeAll
    static void setupBeforeAll() {
        // RecordFactory has a public no‑arg constructor and no external dependencies,
        // so we can safely instantiate it here.
        recordFactory = new RecordFactory();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the reference to help the garbage collector (optional).
        recordFactory = null;
    }

    @Test
    void isObjectFinal_ShouldReturnTrue() {
        // given – the RecordFactory instance is already created in @BeforeAll
        // when
        boolean result = recordFactory.isObjectFinal();
        // then
        assertTrue(result, "RecordFactory.isObjectFinal() should always return true");
    }

    /**
     * Direct invocation on the concrete class.
     */
    @Test
    void isObjectFinal_DirectInvocation_ShouldReturnTrue() {
        // when
        boolean result = recordFactory.isObjectFinal();
        // then
        assertTrue(result, "RecordFactory.isObjectFinal() should always return true");
    }

    /**
     * Invocation through the JsonReader.ClassFactory interface reference.
     */
    @Test
    void isObjectFinal_InterfaceReference_ShouldReturnTrue() {
        // given
        // up‑cast
        JsonReader.ClassFactory factoryAsInterface = recordFactory;
        // when
        boolean result = factoryAsInterface.isObjectFinal();
        // then
        assertTrue(result, "Calling isObjectFinal() via the JsonReader.ClassFactory interface should return true");
    }

    /**
     * Reflective invocation using java.lang.reflect.Method.
     */
    @Test
    void isObjectFinal_ReflectiveInvocation_ShouldReturnTrue() throws Exception {
        // given
        Method method = RecordFactory.class.getDeclaredMethod("isObjectFinal");
        // not strictly necessary as the method is public, but kept for completeness
        method.setAccessible(true);
        // when
        Object invokeResult = method.invoke(recordFactory);
        // then
        assertTrue(invokeResult instanceof Boolean, "Reflective invoke should return a Boolean");
        assertTrue((Boolean) invokeResult, "Reflective call to isObjectFinal() should return true");
    }

    /**
     * Repeated calls on the same instance must consistently return true.
     */
    @Test
    void isObjectFinal_MultipleCalls_ShouldAlwaysReturnTrue() {
        // when / then
        for (int i = 0; i < 5; i++) {
            assertTrue(recordFactory.isObjectFinal(), "Call #" + (i + 1) + " of isObjectFinal() should return true");
        }
    }
}
