package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#retrieve(Object)}.
 */
public class Accessor_retrieve_3_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String instanceField = "instanceValue";
        private static String staticField = "staticValue";

        public String getInstanceField() {
            return instanceField;
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // ----- instance field accessor -----
        Field instanceFld = TestBean.class.getDeclaredField("instanceField");
        // The Accessor API requires the 'forceAccess' flag for private members.
        Accessor instanceAccessor = Accessor.create(instanceFld, true);
        TestBean bean = new TestBean();
        Object instanceResult = instanceAccessor.retrieve(bean);
        assertEquals("instanceValue", instanceResult);

        // ----- static field accessor -----
        Field staticFld = TestBean.class.getDeclaredField("staticField");
        Accessor staticAccessor = Accessor.create(staticFld, true);
        // For static members the argument is ignored; passing null is conventional.
        Object staticResult = staticAccessor.retrieve(null);
        assertEquals("staticValue", staticResult);

        // ----- method accessor (getter) -----
        Method getter = TestBean.class.getDeclaredMethod("getInstanceField");
        Accessor methodAccessor = Accessor.create(getter, true);
        Object methodResult = methodAccessor.retrieve(bean);
        assertEquals("instanceValue", methodResult);
    }
}
