package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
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
        // Helper to set a private field on an Accessor instance.
        // The field that stores the regular name has been renamed in recent
        // versions (e.g., from "name" to "fieldName"). We try both.
        // --------------------------------------------------------------------
        BiConsumer<Accessor, String> setName = (acc, value) -> {
            try {
                Field f;
                try {
                    f = Accessor.class.getDeclaredField("name");
                } catch (NoSuchFieldException e) {
                    f = Accessor.class.getDeclaredField("fieldName");
                }
                f.setAccessible(true);
                f.set(acc, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // --------------------------------------------------------------------
        // Helper to set the unique name field.  In older versions it is called
        // "uniqueName", in newer versions "uniqueFieldName".
        // --------------------------------------------------------------------
        BiConsumer<Accessor, String> setUnique = (acc, value) -> {
            try {
                Field f;
                try {
                    f = Accessor.class.getDeclaredField("uniqueName");
                } catch (NoSuchFieldException e) {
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
