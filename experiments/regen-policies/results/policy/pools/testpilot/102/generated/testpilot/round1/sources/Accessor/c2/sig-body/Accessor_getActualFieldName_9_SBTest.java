package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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
        Accessor publicAccessor = new Accessor(publicFld);
        assertEquals("publicField", publicAccessor.getActualFieldName());

        // --- test a private field ------------------------------------------------
        Field privateFld = Sample.class.getDeclaredField("privateField");
        Accessor privateAccessor = new Accessor(privateFld);
        assertEquals("privateField", privateAccessor.getActualFieldName());
    }
}
