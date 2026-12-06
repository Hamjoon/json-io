package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 *
 * The test creates {@link Accessor} instances without invoking any constructor
 * (using {@link Unsafe#allocateInstance(Class)}) and then sets the private
 * fields that {@code getUniqueFieldName()} depends on. This approach works
 * regardless of the actual constructor signatures of {@code Accessor}.
 */
public class Accessor_getUniqueFieldName_10_STest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // --------------------------------------------------------------------
        // Obtain Unsafe instance (required to allocate an object without calling a ctor)
        // --------------------------------------------------------------------
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);

        // --------------------------------------------------------------------
        // Helper to set a private field on an Accessor instance
        // --------------------------------------------------------------------
        java.util.function.BiConsumer<Accessor, String> setName = (acc, value) -> {
            try {
                Field f = Accessor.class.getDeclaredField("name");
                f.setAccessible(true);
                f.set(acc, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.BiConsumer<Accessor, String> setUnique = (acc, value) -> {
            try {
                // The field is called either "uniqueName" or "uniqueFieldName" in different versions.
                Field f;
                try {
                    f = Accessor.class.getDeclaredField("uniqueName");
                } catch (NoSuchFieldException nsfe) {
                    f = Accessor.class.getDeclaredField("uniqueFieldName");
                }
                f.setAccessible(true);
                f.set(acc, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // --------------------------------------------------------------------
        // 1) Accessor with a non‑null unique name – should return that value.
        // --------------------------------------------------------------------
        Accessor withUnique = (Accessor) unsafe.allocateInstance(Accessor.class);
        setName.accept(withUnique, "regularName");
        setUnique.accept(withUnique, "myUniqueName");

        assertEquals("myUniqueName", withUnique.getUniqueFieldName());

        // --------------------------------------------------------------------
        // 2) Accessor with a null unique name – should fall back to the regular name.
        // --------------------------------------------------------------------
        Accessor withoutUnique = (Accessor) unsafe.allocateInstance(Accessor.class);
        setName.accept(withoutUnique, "fallbackName");
        setUnique.accept(withoutUnique, null);

        assertEquals("fallbackName", withoutUnique.getUniqueFieldName());
    }
}
