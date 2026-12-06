package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /** -----------------------------------------------------------------
     *  Helper classes used by the tests
     *  ----------------------------------------------------------------- */
    public static class SimpleBean {
        private int value = 42;

        public int getValue() {
            return value;
        }
    }

    public static class BeanWithCustomGetter {
        private String custom = "hello";

        public String obtainCustom() {
            return custom;
        }
    }

    /** -----------------------------------------------------------------
     *  1.  Test the public buildAccessor(...) method – normal (standard) getter
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_StandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SimpleBean.class.getDeclaredField("value");
        // no non‑standard getters supplied
        Map<Class<?>, Map<String, String>> nonStandard = Collections.emptyMap();

        Accessor accessor = factory.buildAccessor(field, nonStandard, "uniqueValue");

        // accessor must be a method accessor
        assertTrue("Accessor should be a method accessor", accessor.isMethod());

        // the generated method name should be the conventional getter name
        assertEquals("getValue", accessor.getFieldOrMethodName());

        // verify that the accessor actually retrieves the field value via the getter
        SimpleBean bean = new SimpleBean();
        assertEquals(42, accessor.retrieve(bean));
    }

    /** -----------------------------------------------------------------
     *  2.  Test the public buildAccessor(...) method – non‑standard getter supplied
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_NonStandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = BeanWithCustomGetter.class.getDeclaredField("custom");

        // map: BeanWithCustomGetter -> ( "custom" -> "obtainCustom" )
        Map<String, String> inner = new HashMap<>();
        inner.put("custom", "obtainCustom");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(BeanWithCustomGetter.class, inner);

        Accessor accessor = factory.buildAccessor(field, nonStandard, "uniqueCustom");

        assertTrue("Accessor should be a method accessor", accessor.isMethod());
        assertEquals("obtainCustom", accessor.getFieldOrMethodName());

        BeanWithCustomGetter bean = new BeanWithCustomGetter();
        assertEquals("hello", accessor.retrieve(bean));
    }

    /** -----------------------------------------------------------------
     *  3.  Test that a missing entry in the non‑standard map falls back to the
     *      conventional getter name.
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_NonStandardMapMissingFieldFallsBack() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SimpleBean.class.getDeclaredField("value");

        // map contains the class but not the specific field name
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(SimpleBean.class, Collections.emptyMap());

        Accessor accessor = factory.buildAccessor(field, nonStandard, "uniqueValue");

        assertEquals("getValue", accessor.getFieldOrMethodName());
    }

    /** -----------------------------------------------------------------
     *  4.  Directly test the private static createGetterName(...) helper via
     *      reflection – typical usage.
     *  ----------------------------------------------------------------- */
    @Test
    public void testCreateGetterName_Typical() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "age");
        assertEquals("getAge", result);
    }

    /** -----------------------------------------------------------------
     *  5.  Edge case – field name whose first character is already uppercase.
     *      The method should not duplicate the uppercase conversion.
     *  ----------------------------------------------------------------- */
    @Test
    public void testCreateGetterName_AlreadyUppercase() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "URL");
        assertEquals("getURL", result);
    }

    /** -----------------------------------------------------------------
     *  6.  Edge case – empty field name should throw StringIndexOutOfBoundsException
     *  ----------------------------------------------------------------- */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateGetterName_EmptyFieldName() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        // invoking with empty string triggers the exception
        m.invoke(null, "");
    }

    /** -----------------------------------------------------------------
     *  7.  Error scenario – passing a null Field to buildAccessor should raise
     *      a NullPointerException (field.getName() is dereferenced).
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testBuildAccessor_NullField() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        factory.buildAccessor(null, Collections.emptyMap(), "any");
    }

    /** -----------------------------------------------------------------
     *  8.  Verify that the unique field name supplied to buildAccessor is stored
     *      correctly inside the resulting Accessor.
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_UniqueFieldNamePreserved() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SimpleBean.class.getDeclaredField("value");
        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "myUniqueName");

        assertEquals("myUniqueName", accessor.getUniqueFieldName());
    }
}
