package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /* ---------------------------------------------------------
     * Helper bean classes used by the tests
     * --------------------------------------------------------- */
    public static class StandardBean {
        private int value = 42;

        public int getValue() {
            return value;
        }
    }

    public static class NonStandardBean {
        private String text = "hello";

        public String fetchText() {
            return text;
        }
    }

    public static class MissingGetterBean {
        private long id = 123L;
        // No getter method at all
    }

    public static class UpperCaseFieldBean {
        private String URL = "http://example.com";

        public String getURL() {
            return URL;
        }
    }

    /* ---------------------------------------------------------
     * 1.  Test that the factory builds an accessor that uses the
     *     conventional getter name when no non‑standard mapping is
     *     supplied.
     * --------------------------------------------------------- */
    @Test
    public void testBuildAccessorUsesStandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = StandardBean.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> nonStandard = Collections.emptyMap();
        String uniqueFieldName = "valueUnique";

        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueFieldName);

        // The accessor must represent a method accessor (not a field accessor)
        assertTrue("Accessor should be a method accessor", accessor.isMethod());

        // The method name should be the conventional getter: getValue
        assertEquals("getValue", accessor.getFieldOrMethodName());

        // The retrieve() call must return the actual field value from a bean instance
        StandardBean bean = new StandardBean();
        assertEquals(42, accessor.retrieve(bean));
    }

    /* ---------------------------------------------------------
     * 2.  Test that the factory respects a non‑standard getter name
     *     supplied via the nonStandardGetters map.
     * --------------------------------------------------------- */
    @Test
    public void testBuildAccessorUsesNonStandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = NonStandardBean.class.getDeclaredField("text");

        // Build the non‑standard getters map: Class -> (fieldName -> methodName)
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("text", "fetchText");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(NonStandardBean.class, fieldMap);

        String uniqueFieldName = "textUnique";

        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueFieldName);

        assertTrue("Accessor should be a method accessor", accessor.isMethod());
        assertEquals("fetchText", accessor.getFieldOrMethodName());

        NonStandardBean bean = new NonStandardBean();
        assertEquals("hello", accessor.retrieve(bean));
    }

    /* ---------------------------------------------------------
     * 3.  Edge case – the field name starts with an uppercase character.
     *     The generated getter name must keep the second character as‑is.
     * --------------------------------------------------------- */
    @Test
    public void testCreateGetterNameWithUpperCaseField() throws Exception {
        // Use reflection to invoke the private static method createGetterName
        java.lang.reflect.Method m = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);

        String result = (String) m.invoke(null, "URL");
        assertEquals("getURL", result);
    }

    /* ---------------------------------------------------------
     * 4.  Verify that a missing getter method leads to an exception
     *     from Accessor.createMethodAccessor (wrapped in a RuntimeException).
     * --------------------------------------------------------- */
    @Test(expected = RuntimeException.class)
    public void testBuildAccessorThrowsWhenGetterMissing() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = MissingGetterBean.class.getDeclaredField("id");
        Map<Class<?>, Map<String, String>> nonStandard = Collections.emptyMap();
        String uniqueFieldName = "idUnique";

        // This should fail because there is no method named "getId"
        factory.buildAccessor(field, nonStandard, uniqueFieldName);
    }

    /* ---------------------------------------------------------
     * 5.  Null argument validation – passing a null Field should
     *     result in a NullPointerException (as the implementation
     *     dereferences the field immediately).
     * --------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testBuildAccessorNullField() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // field is null → NPE expected
        factory.buildAccessor(null, Collections.emptyMap(), "anyName");
    }

    /* ---------------------------------------------------------
     * 6.  Null nonStandardGetters map – the factory should behave as
     *     if an empty map was supplied (i.e., use the standard getter).
     * --------------------------------------------------------- */
    @Test
    public void testBuildAccessorNullNonStandardMap() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = StandardBean.class.getDeclaredField("value");
        // Pass null for the map
        Accessor accessor = factory.buildAccessor(field, null, "valueUnique");

        assertTrue(accessor.isMethod());
        assertEquals("getValue", accessor.getFieldOrMethodName());

        StandardBean bean = new StandardBean();
        assertEquals(42, accessor.retrieve(bean));
    }
}
