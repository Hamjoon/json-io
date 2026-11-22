package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GetMethodAccessorFactoryTest {

    /**
     * Simple bean used for reflection tests.
     */
    public static class TestBean {
        private int value = 42;
        private String name = "default";

        public int getValue() {
            return value;
        }

        public void setValue(int v) {
            this.value = v;
        }

        public String getName() {
            return name;
        }

        // non‑standard getter used in one test case
        public String fetchName() {
            return name;
        }
    }

    /**
     * Helper to obtain a {@link Field} instance from {@link TestBean}.
     */
    private static Field getField(String fieldName) throws NoSuchFieldException {
        return TestBean.class.getDeclaredField(fieldName);
    }

    @Test
    public void testCreateGetterNameStandardCases() throws Exception {
        // Use reflection to call the private static method createGetterName
        Method createGetterName = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        createGetterName.setAccessible(true);

        // single‑character field name
        String result1 = (String) createGetterName.invoke(null, "x");
        assertEquals("getX", result1);

        // already capitalised first character
        String result2 = (String) createGetterName.invoke(null, "Name");
        assertEquals("getName", result2);

        // normal lower‑case field name
        String result3 = (String) createGetterName.invoke(null, "value");
        assertEquals("getValue", result3);
    }

    @Test
    public void testBuildAccessorUsesStandardGetterWhenNoOverride() throws Exception {
        AccessorFactory factory = new GetMethodAccessorFactory();

        Field field = getField("value");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniqueValue";

        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // The accessor should be method based and use the standard "getValue" name
        assertTrue("Accessor should be method based", accessor.isMethod());
        assertThat(accessor.getFieldOrMethodName(), is("getValue"));
        assertThat(accessor.getUniqueFieldName(), is(uniqueFieldName));

        // Retrieve the value from a bean instance
        TestBean bean = new TestBean();
        bean.setValue(123);
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Accessor should retrieve the correct value", 123, retrieved);
    }

    @Test
    public void testBuildAccessorUsesNonStandardGetterWhenProvided() throws Exception {
        AccessorFactory factory = new GetMethodAccessorFactory();

        Field field = getField("name");
        // Map: TestBean.class -> { "name" -> "fetchName" }
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "fetchName");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(TestBean.class, fieldMap);

        String uniqueFieldName = "uniqueName";

        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // The accessor should be method based and use the overridden name "fetchName"
        assertTrue("Accessor should be method based", accessor.isMethod());
        assertThat(accessor.getFieldOrMethodName(), is("fetchName"));
        assertThat(accessor.getUniqueFieldName(), is(uniqueFieldName));

        // Verify that retrieve invokes the non‑standard getter
        TestBean bean = new TestBean();
        bean.name = "custom";
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Accessor should retrieve the value via fetchName", "custom", retrieved);
    }

    @Test
    public void testUniqueFieldNamePropagation() throws Exception {
        AccessorFactory factory = new GetMethodAccessorFactory();

        Field field = getField("value");
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

        String uniqueFieldName = "myUniqueId-123";
        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueFieldName);

        assertEquals("Unique field name must be preserved", uniqueFieldName, accessor.getUniqueFieldName());
    }

    @Test
    public void testBuildAccessorHandlesNullNonStandardMapGracefully() throws Exception {
        AccessorFactory factory = new GetMethodAccessorFactory();

        Field field = getField("value");
        // Passing null should be treated like an empty map – the default getter is used
        Accessor accessor = factory.buildAccessor(field, null, "uid");

        assertTrue(accessor.isMethod());
        assertEquals("getValue", accessor.getFieldOrMethodName());
    }
}
