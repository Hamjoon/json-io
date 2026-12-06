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

    /* --------------------------------------------------------------
     * Helper classes used by the tests
     * -------------------------------------------------------------- */
    public static class BeanWithStandardGetter {
        private int count;

        public BeanWithStandardGetter() {}

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    public static class BeanWithCustomGetter {
        private String name;

        public BeanWithCustomGetter() {}

        // non‑standard getter name
        public String obtainName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    /* --------------------------------------------------------------
     * 1. List of public methods in GetMethodAccessorFactory
     * --------------------------------------------------------------
     * public Accessor buildAccessor(Field field,
     *                               Map<Class<?>, Map<String, String>> nonStandardGetters,
     *                               String uniqueFieldName)
     *
     * The class also inherits the default method from AccessorFactory:
     * public default String getPossibleMethodName(Map<Class<?>, Map<String, String>> nonStandardGetters,
     *                                            Class<?> clazz,
     *                                            String fieldName)
     * (not overridden in this class, but callable through an instance).
     */

    private final GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

    /* --------------------------------------------------------------
     * 2. Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testBuildAccessor_usesStandardGetterWhenNoCustomMapping() throws Exception {
        // arrange
        BeanWithStandardGetter bean = new BeanWithStandardGetter();
        bean.setCount(42);
        Field field = BeanWithStandardGetter.class.getDeclaredField("count");

        // act
        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "count");

        // assert
        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be the conventional getter", "getCount", accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be passed through", "count", accessor.getUniqueFieldName());

        // verify that the accessor actually reads the value via the getter
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Accessor.retrieve should return the value returned by the getter", 42, retrieved);
    }

    @Test
    public void testBuildAccessor_usesCustomGetterWhenMappingProvided() throws Exception {
        // arrange
        BeanWithCustomGetter bean = new BeanWithCustomGetter();
        bean.setName("Alice");
        Field field = BeanWithCustomGetter.class.getDeclaredField("name");

        // custom mapping: field "name" -> method "obtainName"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "obtainName");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(BeanWithCustomGetter.class, fieldMap);

        // act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "name");

        // assert
        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals("obtainName", accessor.getFieldOrMethodName());
        assertEquals("name", accessor.getUniqueFieldName());

        // verify getter execution
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Alice", retrieved);
    }

    @Test
    public void testBuildAccessor_nullNonStandardGettersTreatedAsEmpty() throws Exception {
        // arrange
        BeanWithStandardGetter bean = new BeanWithStandardGetter();
        bean.setCount(7);
        Field field = BeanWithStandardGetter.class.getDeclaredField("count");

        // act
        Accessor accessor = factory.buildAccessor(field, null, "count");

        // assert
        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals("getCount", accessor.getFieldOrMethodName());
        assertEquals(7, accessor.retrieve(bean));
    }

    @Test
    public void testBuildAccessor_nullUniqueFieldNameIsAccepted() throws Exception {
        // arrange
        BeanWithStandardGetter bean = new BeanWithStandardGetter();
        bean.setCount(3);
        Field field = BeanWithStandardGetter.class.getDeclaredField("count");

        // act
        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), null);

        // assert
        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals("getCount", accessor.getFieldOrMethodName());
        assertNull("Unique field name should be null as passed", accessor.getUniqueFieldName());
        assertEquals(3, accessor.retrieve(bean));
    }

    /* --------------------------------------------------------------
     * 3. Edge‑case / exception tests
     * -------------------------------------------------------------- */

    @Test(expected = RuntimeException.class)
    public void testBuildAccessor_throwsWhenMappedMethodDoesNotExist() throws Exception {
        // arrange: map points to a method that is not present on the class
        BeanWithStandardGetter bean = new BeanWithStandardGetter();
        Field field = BeanWithStandardGetter.class.getDeclaredField("count");

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("count", "nonExistentGetter");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(BeanWithStandardGetter.class, fieldMap);

        // act – should throw because Accessor.createMethodAccessor cannot find the method
        factory.buildAccessor(field, nonStandardGetters, "count");
    }

    @Test
    public void testGetPossibleMethodName_defaultImplementation() {
        // The default method is defined in AccessorFactory.
        // We'll verify that it returns the custom name when present
        // and null when not present.

        // arrange
        Map<String, String> inner = new HashMap<>();
        inner.put("value", "customGetter");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(BeanWithCustomGetter.class, inner);

        // act & assert
        String found = ((AccessorFactory) factory)
                .getPossibleMethodName(map, BeanWithCustomGetter.class, "value");
        assertEquals("customGetter", found);

        String notFound = ((AccessorFactory) factory)
                .getPossibleMethodName(map, BeanWithCustomGetter.class, "missing");
        assertNull(notFound);
    }

    /* --------------------------------------------------------------
     * 4. Verification of private helper (indirect) – createGetterName
     * -------------------------------------------------------------- */
    @Test
    public void testCreateGetterName_isUsedWhenNoCustomMapping() throws Exception {
        // The private static method is exercised indirectly by buildAccessor.
        // We'll confirm that a field named "active" results in "getActive".

        class SimpleBean {
            private boolean active;

            public boolean getActive() {
                return active;
            }

            public void setActive(boolean active) {
                this.active = active;
            }
        }

        SimpleBean bean = new SimpleBean();
        bean.setActive(true);
        Field field = SimpleBean.class.getDeclaredField("active");

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "active");
        assertEquals("getActive", accessor.getFieldOrMethodName());
        assertTrue((Boolean) accessor.retrieve(bean));
    }
}
