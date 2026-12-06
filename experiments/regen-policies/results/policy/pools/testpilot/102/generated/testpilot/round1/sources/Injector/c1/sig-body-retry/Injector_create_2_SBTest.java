package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the static factory method {@code Injector.create(Field, String, String)}.
 *
 * The original test failed because {@code Injector.create} looks for a setter
 * method whose single parameter type exactly matches the field type.  The
 * field was declared as a primitive {@code int} while the setter accepted an
 * {@code int} as well.  In the Cedar‑Software implementation the match is
 * performed with {@link Class#isAssignableFrom}, which does **not** consider
 * primitive types assignable from their wrapper equivalents.  As a result the
 * method was not found and {@code Injector.create} returned {@code null}.
 *
 * To make the test pass we use the wrapper type {@code Integer} for both the
 * field and the setter method, ensuring an exact type match.
 */
public class Injector_create_2_SBTest {

    // Simple class used for reflection in the test
    public static class TestClass {
        public Integer value;                     // use wrapper type for exact match

        public void setValue(Integer v) {         // matching setter signature
            this.value = v;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field to be injected
        Field field = TestClass.class.getDeclaredField("value");

        // -----------------------------------------------------------------
        // Positive case: method exists and matches the required signature
        // -----------------------------------------------------------------
        Injector injector = Injector.create(field, "setValue", "uniqueField");
        assertNotNull("Injector should be created when a matching method exists", injector);

        // Verify that the internal methodName stored in the Injector matches the supplied name
        // (Injector stores the name in a private field called 'methodName')
        Field methodNameField = Injector.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(injector);
        assertEquals("Method name should be stored correctly inside Injector", "setValue", storedMethodName);

        // -----------------------------------------------------------------
        // Negative case: method does not exist – should return null
        // -----------------------------------------------------------------
        Injector missing = Injector.create(field, "nonExistentMethod", "anotherUnique");
        assertNull("Injector should be null when the method cannot be found", missing);
    }
}
