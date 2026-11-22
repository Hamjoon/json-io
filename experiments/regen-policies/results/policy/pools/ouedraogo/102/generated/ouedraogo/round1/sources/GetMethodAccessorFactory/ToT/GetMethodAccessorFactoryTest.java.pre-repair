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

    /** --------------------------------------------------------------
     *  Helper classes used throughout the test suite
     *  -------------------------------------------------------------- */
    public static class StandardBean {
        private int count = 42;

        public int getCount() {
            return count;
        }
    }

    public static class NonStandardBean {
        private String name = "Cedar";

        // non‑standard getter name on purpose
        public String fetchName() {
            return name;
        }
    }

    /** --------------------------------------------------------------
     *  Test 1 – buildAccessor() with a normal JavaBean getter.
     *
     *  Verifies that:
     *   • The factory creates a method‑based Accessor (isMethod()==true)
     *   • The generated method name follows the conventional “getX”
     *   • The Accessor can retrieve the correct value from an instance
     *   • The unique field name is preserved.
     *  -------------------------------------------------------------- */
    @Test
    public void testBuildAccessorWithStandardGetter() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = StandardBean.class.getDeclaredField("count");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniqueCount";

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert
        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor must be method based", accessor.isMethod());
        assertEquals("Method name must be conventional getter", "getCount", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", uniqueFieldName, accessor.getUniqueFieldName());

        StandardBean bean = new StandardBean();
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Accessor should retrieve the field value via getter", 42, retrieved);
    }

    /** --------------------------------------------------------------
     *  Test 2 – buildAccessor() with a non‑standard getter supplied via
     *  the nonStandardGetters map.
     *
     *  The map key is the bean class, the inner map key is the field name,
     *  and the inner map value is the custom getter name.
     *
     *  Verifies that:
     *   • The factory looks up the custom getter correctly.
     *   • The resulting Accessor uses the custom method name.
     *   • Retrieval works as expected.
     *  -------------------------------------------------------------- */
    @Test
    public void testBuildAccessorWithCustomGetterViaNonStandardMap() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = NonStandardBean.class.getDeclaredField("name");

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "fetchName");          // custom getter for field "name"

        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(NonStandardBean.class, fieldMap);

        String uniqueFieldName = "uniqueName";

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert
        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor must be method based", accessor.isMethod());
        assertEquals("Method name must be the custom getter from the map", "fetchName", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", uniqueFieldName, accessor.getUniqueFieldName());

        NonStandardBean bean = new NonStandardBean();
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Accessor should retrieve the field value via custom getter", "Cedar", retrieved);
    }

    /** --------------------------------------------------------------
     *  Test 3 – createGetterName() edge cases.
     *
     *  Since createGetterName is private static, we reach it via reflection.
     *  The test covers:
     *   • Normal lower‑case field name.
     *   • Field name consisting of a single character.
     *   • Field name that already starts with an uppercase letter.
     *  -------------------------------------------------------------- */
    @Test
    public void testCreateGetterNameEdgeCases() throws Exception {
        // Access the private static method
        java.lang.reflect.Method m = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);

        // 1. Normal lower‑case field name
        String result1 = (String) m.invoke(null, "value");
        assertEquals("getValue", result1);

        // 2. Single‑character field name
        String result2 = (String) m.invoke(null, "x");
        assertEquals("getX", result2);

        // 3. Field name that already starts with an uppercase letter
        String result3 = (String) m.invoke(null, "URL");
        assertEquals("getURL", result3);
    }

    /** --------------------------------------------------------------
     *  Test 4 – buildAccessor() when the expected getter method does NOT exist.
     *
     *  The AccessorFactory implementation ultimately calls
     *  Accessor.createMethodAccessor which throws an IllegalArgumentException
     *  if the method cannot be found.  We verify that the exception propagates.
     *  -------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testBuildAccessorWithMissingGetterThrowsException() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Class with a field but no getter at all
        class NoGetter {
            private int hidden = 5;
        }

        Field field = NoGetter.class.getDeclaredField("hidden");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();

        // Act – should throw IllegalArgumentException because "getHidden" does not exist
        factory.buildAccessor(field, nonStandardGetters, "uniqueHidden");
    }
}
