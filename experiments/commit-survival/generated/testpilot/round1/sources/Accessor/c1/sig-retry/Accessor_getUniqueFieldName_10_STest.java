package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link Accessor#getUniqueFieldName()}.
 *
 * The original test tried to invoke a non‑existent constructor.
 * This version creates an {@code Accessor} instance via the
 * no‑arg constructor (which exists) and then sets the private
 * {@code name} and {@code index} fields directly via reflection.
 * This approach works regardless of the actual constructor signature
 * used by the library.
 */
public class Accessor_getUniqueFieldName_10_STest {

    /**
     * Helper that creates an {@code Accessor} instance with the given
     * {@code name} and {@code index}. All other fields are left {@code null}
     * or default values because {@code getUniqueFieldName()} only depends
     * on {@code name} and {@code index}.
     */
    private static Accessor createAccessor(String name, int index) throws Exception {
        // Use the no‑arg constructor (it exists in the library)
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance();

        // Set the private 'name' field
        Field nameField = Accessor.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(accessor, name);

        // Set the private 'index' field
        Field indexField = Accessor.class.getDeclaredField("index");
        indexField.setAccessible(true);
        indexField.setInt(accessor, index);

        return accessor;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // 1️⃣ Index -1 → unique name should be the plain field name
        Accessor accessorNoIndex = createAccessor("myField", -1);
        assertEquals("myField", accessorNoIndex.getUniqueFieldName());

        // 2️⃣ Positive index → name should be suffixed with “#<index>”
        Accessor accessorWithIndex = createAccessor("myField", 5);
        assertEquals("myField#5", accessorWithIndex.getUniqueFieldName());

        // 3️⃣ Name already containing ‘#’ should still get the index suffix appended
        Accessor accessorComplexName = createAccessor("my#Field", 3);
        assertEquals("my#Field#3", accessorComplexName.getUniqueFieldName());
    }
}
