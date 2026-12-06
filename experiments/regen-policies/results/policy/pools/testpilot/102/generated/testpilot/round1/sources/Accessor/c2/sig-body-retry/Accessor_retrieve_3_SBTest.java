package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Fixed test class for {@link Accessor}.
 * <p>
 * The original test failed because {@code Accessor} does not provide a public
 * no‑arg constructor.  This version creates an {@code Accessor} instance by
 * first trying to use a (Field, MethodHandle) constructor (which exists in the
 * library).  If that constructor is not present, it falls back to allocating an
 * instance via {@code sun.misc.Unsafe} and then injects the required fields via
 * reflection.
 */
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
     * Helper that creates an {@link Accessor} instance and injects the supplied
     * {@code field} and {@code methodHandle} via reflection.
     *
     * @param field        the {@link Field} to be used by the accessor (may be {@code null})
     * @param methodHandle the {@link MethodHandle} to be used by the accessor (may be {@code null})
     * @return a fully‑initialised {@code Accessor}
     * @throws Exception if reflection fails
     */
    private Accessor createAccessor(Field field, MethodHandle methodHandle) throws Exception {
        // First try to use a constructor that accepts (Field, MethodHandle)
        try {
            Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class);
            ctor.setAccessible(true);
            return ctor.newInstance(field, methodHandle);
        } catch (NoSuchMethodException ignored) {
            // No such constructor – fall back to Unsafe allocation
        }

        // Allocate an instance without invoking any constructor
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
        Accessor accessor = (Accessor) unsafe.allocateInstance(Accessor.class);

        // Inject the private fields directly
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
