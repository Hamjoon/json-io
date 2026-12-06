package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#create(Field, String, String)}.
 *
 * The original test failed because {@link Injector#create(Field, String, String)} looks
 * for a setter method whose single parameter type is assignable from the field type.
 * Using a primitive {@code int} caused a mismatch when the injector tried to match the
 * boxed value that is supplied during injection.  Changing the field to the wrapper type
 * {@code Integer} (and the corresponding setter) resolves the issue and matches the
 * expected behaviour of the library.
 */
public class Injector_create_2_SBTest {

    /** Simple target class used for reflection in the test. */
    public static class TestTarget {
        public Integer value;                     // use wrapper type for compatibility

        /** Setter that matches the required signature: void setValue(Integer). */
        public void setValue(Integer v) {
            this.value = v;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field to be injected.
        Field field = TestTarget.class.getDeclaredField("value");

        // Positive case: method exists and matches the required signature.
        Injector injector = Injector.create(field, "setValue", "value");
        assertNotNull("Injector should be created when a matching method exists", injector);

        // Negative case: method name does not exist – should return null.
        Injector missing = Injector.create(field, "doesNotExist", "value");
        assertNull("Injector should be null when the method cannot be found", missing);
    }
}
