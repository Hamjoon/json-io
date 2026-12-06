package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /* ----------------------------------------------------------------------
     * Helper classes used by the tests
     * ---------------------------------------------------------------------- */
    public static class SimpleBean {
        public int value;

        public int getValue() {
            return value;
        }
    }

    public static class CustomBean {
        public String name;

        public String retrieveName() {
            return name;
        }
    }

    public static class UpperCaseBean {
        public String URL;

        public String getURL() {
            return URL;
        }
    }

    /* ----------------------------------------------------------------------
     * Test that the default getter name ("get"+CapitalizedField) is used when
     * no non‑standard getter mapping is supplied.
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildAccessorUsesDefaultGetter() throws Exception {
        // Arrange
        Field field = SimpleBean.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, emptyMap, "uniqValue");

        // Assert
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be the default getter", "getValue", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", "uniqValue", accessor.getUniqueFieldName());

        // Verify that the accessor can actually retrieve the field value via the getter
        SimpleBean bean = new SimpleBean();
        bean.value = 123;
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Retrieved value must match bean's field", 123, retrieved);
    }

    /* ----------------------------------------------------------------------
     * Test that a custom (non‑standard) getter name supplied via the
     * nonStandardGetters map is honoured.
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildAccessorUsesNonStandardGetter() throws Exception {
        // Arrange
        Field field = CustomBean.class.getDeclaredField("name");

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "retrieveName");

        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(CustomBean.class, fieldMap);

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "uniqName");

        // Assert
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must be the custom getter", "retrieveName", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", "uniqName", accessor.getUniqueFieldName());

        // Verify that the accessor correctly invokes the custom getter
        CustomBean bean = new CustomBean();
        bean.name = "testValue";
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Retrieved value must match bean's field via custom getter", "testValue", retrieved);
    }

    /* ----------------------------------------------------------------------
     * Ensure that a null nonStandardGetters argument behaves like an empty map
     * (i.e., the default getter is used).
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildAccessorWithNullNonStandardMap() throws Exception {
        Field field = SimpleBean.class.getDeclaredField("value");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, null, "nullMap");

        assertTrue(accessor.isMethod());
        assertEquals("getValue", accessor.getFieldOrMethodName());
        assertEquals("nullMap", accessor.getUniqueFieldName());
    }

    /* ----------------------------------------------------------------------
     * Directly test the private static createGetterName method via reflection.
     * This also checks proper handling of field names that already start with
     * an uppercase character.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateGetterNameViaReflection() throws Exception {
        Method createGetter = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        createGetter.setAccessible(true);

        // Normal lower‑case field name
        String getter1 = (String) createGetter.invoke(null, "sample");
        assertEquals("getSample", getter1);

        // Field name that starts with an uppercase letter (e.g., URL)
        String getter2 = (String) createGetter.invoke(null, "URL");
        assertEquals("getURL", getter2);
    }

    /* ----------------------------------------------------------------------
     * Verify that the generated accessor correctly reports its declaring class
     * and field type, confirming that Accessor.createMethodAccessor populated
     * the metadata as expected.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAccessorMetadata() throws Exception {
        Field field = UpperCaseBean.class.getDeclaredField("URL");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, new HashMap<>(), "metaTest");

        assertTrue(accessor.isMethod());
        assertEquals("getURL", accessor.getFieldOrMethodName());
        assertEquals(UpperCaseBean.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getFieldType());
    }
}
