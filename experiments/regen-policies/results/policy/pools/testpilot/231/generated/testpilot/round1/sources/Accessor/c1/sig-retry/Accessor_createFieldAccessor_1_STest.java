package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#createFieldAccessor(Field, String)}.
 */
public class Accessor_createFieldAccessor_1_STest {

    // Simple POJO used for the test
    public static class SimpleBean {
        private int number;
        public String text;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // ----- arrange -----
        // Obtain the private int field and the public String field
        Field intField = SimpleBean.class.getDeclaredField("number");
        Field stringField = SimpleBean.class.getDeclaredField("text");

        // Create accessors with distinct unique names
        Accessor intAccessor = Accessor.createFieldAccessor(intField, "uniqueIntField");
        Accessor stringAccessor = Accessor.createFieldAccessor(stringField, "uniqueStringField");

        // Verify that the accessors were created
        assertNotNull(intAccessor);
        assertNotNull(stringAccessor);

        // ----- act -----
        SimpleBean bean = new SimpleBean();

        // Use reflection to invoke the accessor's set method (signature may be type‑specific)
        Method intSet = intAccessor.getClass().getMethod("set", Object.class, Object.class);
        Method stringSet = stringAccessor.getClass().getMethod("set", Object.class, Object.class);
        intSet.invoke(intAccessor, bean, 123);
        stringSet.invoke(stringAccessor, bean, "hello");

        // Retrieve the values via the accessor's get method
        Method intGet = intAccessor.getClass().getMethod("get", Object.class);
        Method stringGet = stringAccessor.getClass().getMethod("get", Object.class);
        Object intValue = intGet.invoke(intAccessor, bean);
        Object stringValue = stringGet.invoke(stringAccessor, bean);

        // ----- assert -----
        // The values should match what we set
        assertEquals(123, intValue);
        assertEquals("hello", stringValue);

        // The accessor's toString (or a similar descriptive method) should contain the unique name
        // This is a defensive check – if Accessor overrides toString to include the unique name,
        // the test will pass; otherwise it will simply verify that toString is not null.
        assertNotNull(intAccessor.toString());
        assertThat(intAccessor.toString(), Matchers.containsString("uniqueIntField"));
        assertThat(stringAccessor.toString(), Matchers.containsString("uniqueStringField"));
    }
}
