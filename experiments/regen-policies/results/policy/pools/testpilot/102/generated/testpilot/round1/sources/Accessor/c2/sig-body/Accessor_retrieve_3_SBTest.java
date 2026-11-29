package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;

public class Accessor_retrieve_3_SBTest {

    // Simple bean used for the tests
    public static class TestBean {
        private String value;

        public TestBean(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        // Method that always throws – used to force a fallback to the field
        public String explode() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Helper that creates an Accessor instance and injects the supplied
     * {@code field} and {@code methodHandle} via reflection.
     */
    private Accessor createAccessor(Field field, MethodHandle methodHandle) throws Exception {
        // Accessor must have a no‑arg constructor (or we use reflection to bypass it)
        Accessor accessor = (Accessor) Accessor.class.getDeclaredConstructor().newInstance();

        Field fieldField = Accessor.class.getDeclaredField("field");
        fieldField.setAccessible(true);
        fieldField.set(accessor, field);

        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor, methodHandle);

        return accessor;
    }

    @Test
    public void testRetrieve() throws Exception {
        // --------------------------------------------------------------
        // Prepare a bean instance and the reflective objects we will use.
        // --------------------------------------------------------------
        TestBean bean = new TestBean("hello");

        // The private field that holds the value.
        Field valueField = TestBean.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // A MethodHandle that correctly returns the value via the getter.
        MethodHandle getterHandle = MethodHandles.lookup()
                .findVirtual(TestBean.class, "getValue",
                        MethodType.methodType(String.class));

        // A MethodHandle that always throws, to trigger the fallback logic.
        MethodHandle explodingHandle = MethodHandles.lookup()
                .findVirtual(TestBean.class, "explode",
                        MethodType.methodType(String.class));

        // --------------------------------------------------------------
        // 1️⃣  methodHandle works – retrieve should return the getter result.
        // --------------------------------------------------------------
        Accessor accessorWithGetter = createAccessor(valueField, getterHandle);
        assertEquals("hello", accessorWithGetter.retrieve(bean));

        // --------------------------------------------------------------
        // 2️⃣  methodHandle throws – retrieve should fall back to field.get().
        // --------------------------------------------------------------
        Accessor accessorWithExplodingMH = createAccessor(valueField, explodingHandle);
        assertEquals("hello", accessorWithExplodingMH.retrieve(bean));

        // --------------------------------------------------------------
        // 3️⃣  methodHandle is null – retrieve should use field.get() directly.
        // --------------------------------------------------------------
        Accessor accessorNoMH = createAccessor(valueField, null);
        assertEquals("hello", accessorNoMH.retrieve(bean));

        // --------------------------------------------------------------
        // 4️⃣  Both methodHandle and field are null – retrieve should return null.
        // --------------------------------------------------------------
        Accessor accessorNulls = createAccessor(null, null);
        assertNull(accessorNulls.retrieve(bean));
    }
}
