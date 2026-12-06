package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#create(Field, String, String)}.
 */
public class Injector_create_2_SBTest {

    // Simple target class used for reflection in the test.
    public static class TestTarget {
        public int value;

        // Method that matches the expected signature: void methodName(FieldType)
        public void setValue(int v) {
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
