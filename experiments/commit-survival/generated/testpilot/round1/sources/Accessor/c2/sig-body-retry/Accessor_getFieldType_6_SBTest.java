package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link Accessor#getFieldType()} method.
 */
public class Accessor_getFieldType_6_SBTest {

    /** Simple class with fields of different declared types. */
    static class Sample {
        public int intField;
        private String strField;
        protected List<String> listField;
    }

    /**
     * Helper that creates an {@link Accessor} instance using the public constructor
     * required by the current {@code Accessor} implementation.
     *
     * @param field the field to wrap
     * @return a new {@code Accessor} for the given field
     */
    private static Accessor createAccessor(Field field) {
        // The Accessor constructor expects:
        //   Field field,
        //   MethodHandle getter,
        //   String name,
        //   String declaringClass,
        //   boolean isStatic,
        //   boolean isFinal
        // For the purpose of this test we can safely pass {@code null} for the
        // MethodHandle (the accessor will compute it lazily if needed) and
        // appropriate values for the remaining arguments.
        return new Accessor(
                field,
                null,                                 // MethodHandle (not needed for getFieldType)
                field.getName(),
                field.getDeclaringClass().getName(),
                java.lang.reflect.Modifier.isStatic(field.getModifiers()),
                java.lang.reflect.Modifier.isFinal(field.getModifiers()));
    }

    @Test
    public void testGetFieldType() throws Exception {
        // ----- int primitive field -----
        Field intField = Sample.class.getField("intField"); // public field
        Accessor intAccessor = createAccessor(intField);
        assertEquals("Field type for intField should be int.class",
                int.class, intAccessor.getFieldType());

        // ----- private String field -----
        Field strField = Sample.class.getDeclaredField("strField"); // private field
        Accessor strAccessor = createAccessor(strField);
        assertEquals("Field type for strField should be String.class",
                String.class, strAccessor.getFieldType());

        // ----- protected generic List field -----
        Field listField = Sample.class.getDeclaredField("listField"); // protected field
        Accessor listAccessor = createAccessor(listField);
        assertEquals("Field type for listField should be List.class",
                List.class, listAccessor.getFieldType());
    }
}
