package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_getUniqueFieldName_10_STest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Access the non‑public constructor of Accessor
        java.lang.reflect.Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(
                String.class,               // name
                Class.class,                // type
                java.lang.reflect.Method.class, // getter
                java.lang.reflect.Method.class, // setter
                java.lang.reflect.Field.class,  // field
                int.class);                 // index
        ctor.setAccessible(true);

        // 1️⃣ Index -1 → unique name should be the plain field name
        Accessor accessorNoIndex = ctor.newInstance("myField", Object.class, null, null, null, -1);
        assertEquals("myField", accessorNoIndex.getUniqueFieldName());

        // 2️⃣ Positive index → name should be suffixed with “#<index>”
        Accessor accessorWithIndex = ctor.newInstance("myField", Object.class, null, null, null, 5);
        assertEquals("myField#5", accessorWithIndex.getUniqueFieldName());

        // 3️⃣ Name already containing ‘#’ should still get the index suffix appended
        Accessor accessorComplexName = ctor.newInstance("my#Field", Object.class, null, null, null, 3);
        assertEquals("my#Field#3", accessorComplexName.getUniqueFieldName());
    }
}
