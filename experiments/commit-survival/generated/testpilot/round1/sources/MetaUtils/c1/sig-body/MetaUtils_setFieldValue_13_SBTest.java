package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class MetaUtils_setFieldValue_13_SBTest {

    // Simple class with fields of different visibility
    public static class Sample {
        public int publicInt;
        private String privateStr = "initial";
        // Getter for verification of private field
        public String getPrivateStr() {
            return privateStr;
        }
    }

    @Test
    public void testSetFieldValue() throws Exception {
        // 1. Successful setting of a public field
        Sample obj = new Sample();
        Field pubField = Sample.class.getField("publicInt"); // public field
        MetaUtils.setFieldValue(pubField, obj, 42);
        assertEquals("Public field should be set to 42", 42, obj.publicInt);

        // 2. Attempt to set a private field without making it accessible -> should wrap IllegalAccessException
        Field privField = Sample.class.getDeclaredField("privateStr"); // private field
        try {
            MetaUtils.setFieldValue(privField, obj, "changed");
            fail("Expected JsonIoException due to IllegalAccessException on private field");
        } catch (JsonIoException e) {
            // Verify that the cause is IllegalAccessException
            assertTrue("Cause should be IllegalAccessException", e.getCause() instanceof IllegalAccessException);
            // Original value must remain unchanged
            assertEquals("Private field value should remain unchanged", "initial", obj.getPrivateStr());
        }

        // 3. Attempt to set a field on a null instance -> should throw JsonIoException with specific message
        try {
            MetaUtils.setFieldValue(pubField, null, 99);
            fail("Expected JsonIoException when instance is null");
        } catch (JsonIoException e) {
            assertTrue("Message should mention null object", e.getMessage().contains("null object"));
        }
    }
}
