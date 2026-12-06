package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
// added import for the nested interface
import com.cedarsoftware.io.JsonReader;

@ExtendWith(MockitoExtension.class)
class RecordFactory_isObjectFinal_Test {

    private RecordFactory recordFactory;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // RecordFactory has a private no‑arg constructor.
        // Use reflection to create an instance for testing.
        Constructor<RecordFactory> ctor = RecordFactory.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        recordFactory = ctor.newInstance();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference
        recordFactory = null;
    }

    @Test
    void testIsObjectFinalReturnsTrue() {
        // GIVEN: a RecordFactory instance (created in @BeforeEach)
        // WHEN: invoking isObjectFinal()
        boolean result = recordFactory.isObjectFinal();
        // THEN: the method should always return true
        assertTrue(result, "RecordFactory.isObjectFinal() should return true");
    }

    /* --------------------------------------------------------------
     *  Group: isObjectFinal_basic
     * -------------------------------------------------------------- */
    @Test
    void testIsObjectFinalBasic() throws Exception {
        // 1. Direct invocation on a new RecordFactory instance
        // GIVEN a fresh RecordFactory (provided by @BeforeEach)
        // WHEN the method is called directly
        boolean directResult = recordFactory.isObjectFinal();
        // THEN it must return true
        assertTrue(directResult, "Direct call should return true");
        // 2. Invocation through a JsonReader.ClassFactory reference (polymorphic call)
        // GIVEN the same instance cast to the interface type
        JsonReader.ClassFactory polymorphicRef = recordFactory;
        // WHEN the method is invoked via the interface
        boolean polymorphicResult = polymorphicRef.isObjectFinal();
        // THEN the result must still be true
        assertTrue(polymorphicResult, "Polymorphic call should return true");
        // 3. Multiple invocations on the same instance
        // GIVEN the same instance
        // WHEN the method is called repeatedly
        for (int i = 0; i < 5; i++) {
            assertTrue(recordFactory.isObjectFinal(), "Repeated call #" + (i + 1) + " should return true");
        }
        // 4. Reflective invocation of isObjectFinal()
        // GIVEN the Method object obtained via reflection
        Method reflectiveMethod = RecordFactory.class.getMethod("isObjectFinal");
        // WHEN the method is invoked reflectively
        Object reflectiveResult = reflectiveMethod.invoke(recordFactory);
        // THEN the returned value must be Boolean.TRUE
        assertTrue(reflectiveResult instanceof Boolean, "Reflective call should return a Boolean");
        assertTrue((Boolean) reflectiveResult, "Reflective call should return true");
    }

    /* --------------------------------------------------------------
     *  Group: isObjectFinal_null_instance
     * -------------------------------------------------------------- */
    @Test
    void testIsObjectFinalNullInstance() {
        // GIVEN a null RecordFactory reference
        RecordFactory nullFactory = null;
        // WHEN the method is invoked on the null reference
        // THEN a NullPointerException must be thrown
        assertThrows(NullPointerException.class, () -> nullFactory.isObjectFinal(), "Calling isObjectFinal() on a null reference should throw NullPointerException");
    }
}
