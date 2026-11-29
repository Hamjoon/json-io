package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    // Simple class used for reflection in the test
    public static class Sample {
        // public field – name should be returned unchanged
        public int publicField;

        // private field – name should also be returned unchanged
        private String privateField;

        // public getter – name should be the method name
        public int getPublicField() {
            return publicField;
        }

        // private getter – name should be the method name
        private String getPrivateField() {
            return privateField;
        }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Field based Accessor -----
        // public field
        Field publicFld = Sample.class.getField("publicField");
        Accessor publicFieldAcc = Accessor.create(publicFld);
        assertEquals("publicField", publicFieldAcc.getFieldOrMethodName());

        // private field (need to make it accessible for the Accessor factory)
        Field privateFld = Sample.class.getDeclaredField("privateField");
        privateFld.setAccessible(true);
        Accessor privateFieldAcc = Accessor.create(privateFld);
        assertEquals("privateField", privateFieldAcc.getFieldOrMethodName());

        // ----- Method based Accessor -----
        // public getter method
        Method publicGetter = Sample.class.getMethod("getPublicField");
        Accessor publicMethodAcc = Accessor.create(publicGetter);
        assertEquals("getPublicField", publicMethodAcc.getFieldOrMethodName());

        // private getter method
        Method privateGetter = Sample.class.getDeclaredMethod("getPrivateField");
        privateGetter.setAccessible(true);
        Accessor privateMethodAcc = Accessor.create(privateGetter);
        assertEquals("getPrivateField", privateMethodAcc.getFieldOrMethodName());
    }
}
