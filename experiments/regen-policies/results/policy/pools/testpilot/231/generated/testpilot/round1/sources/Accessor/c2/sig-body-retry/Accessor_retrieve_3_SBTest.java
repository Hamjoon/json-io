package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;

public class Accessor_retrieve_3_SBTest {

    // Helper class used for testing
    public static class TestBean {
        public int value;
        public int getValue() { return value; }
    }

    // Method that always throws an exception – used to simulate a failing MethodHandle
    public static Object throwingMethod() {
        throw new RuntimeException("MethodHandle failure");
    }

    @Test
    public void testRetrieve() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a test bean instance
        // --------------------------------------------------------------------
        TestBean bean = new TestBean();
        bean.value = 42;

        // --------------------------------------------------------------------
        // Create an Accessor instance and gain reflective access to its private fields
        // --------------------------------------------------------------------
        // Accessor does not have a no‑arg constructor; use the full‑argument constructor
        // with placeholder values – we will replace the internal fields via reflection.
        Accessor accessor = new Accessor(
                null,               // Field
                null,               // MethodHandle
                null,               // name
                null,               // type
                false,              // isGetter
                false);             // isSetter

        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        Field fieldField = Accessor.class.getDeclaredField("field");
        fieldField.setAccessible(true);

        // --------------------------------------------------------------------
        // Scenario 1: methodHandle present and works – should return the method result
        // --------------------------------------------------------------------
        MethodHandle goodMH = MethodHandles.lookup()
                .findVirtual(TestBean.class, "getValue", MethodType.methodType(int.class));
        Field valueField = TestBean.class.getDeclaredField("value");
        valueField.setAccessible(true);

        mhField.set(accessor, goodMH);
        fieldField.set(accessor, valueField);

        assertEquals("MethodHandle should return the bean's value",
                Integer.valueOf(42), accessor.retrieve(bean));

        // --------------------------------------------------------------------
        // Scenario 2: methodHandle present but throws – should fall back to field.get()
        // --------------------------------------------------------------------
        MethodHandle throwingMH = MethodHandles.lookup()
                .findStatic(Accessor_retrieve_3_SBTest.class, "throwingMethod",
                        MethodType.methodType(Object.class));
        mhField.set(accessor, throwingMH);
        // field is still the accessible 'value' field
        assertEquals("Fallback to field should yield the bean's value",
                Integer.valueOf(42), accessor.retrieve(bean));

        // --------------------------------------------------------------------
        // Scenario 3: methodHandle is null – should use field.get() directly
        // --------------------------------------------------------------------
        mhField.set(accessor, null);
        assertEquals("With null MethodHandle, field.get() should be used",
                Integer.valueOf(42), accessor.retrieve(bean));

        // --------------------------------------------------------------------
        // Scenario 4: both methodHandle and field access fail – should return null
        // --------------------------------------------------------------------
        // Make the field inaccessible to force IllegalAccessException
        valueField.setAccessible(false);
        // Also set a throwing MethodHandle to ensure it fails as well
        mhField.set(accessor, throwingMH);
        assertNull("When both accesses fail, retrieve should return null",
                accessor.retrieve(bean));
    }
}
