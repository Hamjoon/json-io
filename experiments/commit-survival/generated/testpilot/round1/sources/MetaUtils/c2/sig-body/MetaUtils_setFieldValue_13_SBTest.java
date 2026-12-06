package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class MetaUtils_setFieldValue_13_SBTest {

    // Simple POJO used for testing
    public static class TestBean {
        public int publicInt;
        private String privateStr;

        public String getPrivateStr() {
            return privateStr;
        }
    }

    @Test
    public void testSetFieldValue() throws Exception {
        // ----- Normal case: public field -----
        TestBean bean = new TestBean();
        Field publicField = TestBean.class.getField("publicInt");
        MetaUtils.setFieldValue(publicField, bean, 42);
        assertEquals("Public field should be set to 42", 42, bean.publicInt);

        // ----- Error case: private field without making it accessible -----
        Field privateField = TestBean.class.getDeclaredField("privateStr");
        // Do NOT call privateField.setAccessible(true); to trigger IllegalAccessException
        try {
            MetaUtils.setFieldValue(privateField, bean, "secret");
            fail("Expected JsonIoException due to IllegalAccessException");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the field name and class name
            assertTrue(e.getMessage().contains("privateStr"));
            assertTrue(e.getMessage().contains(TestBean.class.getName()));
        }

        // ----- Verify that the private field was NOT set -----
        assertNull("Private field should remain null because set failed", bean.getPrivateStr());

        // ----- Null instance case -----
        try {
            MetaUtils.setFieldValue(publicField, null, 10);
            fail("Expected JsonIoException when instance is null");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Attempting to set field"));
            assertTrue(e.getMessage().contains("publicInt"));
        }
    }
}
