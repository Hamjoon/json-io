package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    // Simple class used only for reflection in the test.
    private static class Sample {
        public int publicField;
        private String privateField;
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // --- test a public field -------------------------------------------------
        Field publicFld = Sample.class.getDeclaredField("publicField");
        // Accessor constructor: (Field, MethodHandle, String name, String type, boolean isGetter, boolean isSetter)
        Accessor publicAccessor = new Accessor(publicFld, (MethodHandle) null,
                publicFld.getName(), null, false, false);
        assertEquals("publicField", publicAccessor.getActualFieldName());

        // --- test a private field ------------------------------------------------
        Field privateFld = Sample.class.getDeclaredField("privateField");
        Accessor privateAccessor = new Accessor(privateFld, (MethodHandle) null,
                privateFld.getName(), null, false, false);
        assertEquals("privateField", privateAccessor.getActualFieldName());
    }
}
