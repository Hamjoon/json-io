package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactory_buildAccessor_1_SBTest {

    // Simple POJO used for the test
    public static class TestClass {
        private String myField;

        public String getMyField() {
            return myField;
        }

        // non‑standard getter name
        public String customGetter() {
            return myField;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // -----------------------------------------------------------------
        // 1) Default getter (no non‑standard mapping)
        // -----------------------------------------------------------------
        Field defaultField = TestClass.class.getDeclaredField("myField");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // no non‑standard getters map
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Accessor defaultAccessor = factory.buildAccessor(defaultField, emptyMap, "uniqueDefault");
        TestClass defaultInstance = new TestClass();

        // set the private field via reflection
        defaultField.setAccessible(true);
        defaultField.set(defaultInstance, "defaultValue");

        // accessor should invoke the standard getter (getMyField)
        Method getMethod = defaultAccessor.getClass().getMethod("get", Object.class);
        Object defaultResult = getMethod.invoke(defaultAccessor, defaultInstance);
        assertEquals("defaultValue", defaultResult);

        // -----------------------------------------------------------------
        // 2) Non‑standard getter (custom mapping supplied)
        // -----------------------------------------------------------------
        // Build a map that tells the factory to use "customGetter" for the field "myField"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myField", "customGetter");
        Map<Class<?>, Map<String, String>> nonStandardMap = new HashMap<>();
        nonStandardMap.put(TestClass.class, fieldMap);

        Accessor customAccessor = factory.buildAccessor(defaultField, nonStandardMap, "uniqueCustom");
        TestClass customInstance = new TestClass();

        // set the private field via reflection
        defaultField.set(customInstance, "customValue");

        // accessor should invoke the custom getter (customGetter)
        Method getMethodCustom = customAccessor.getClass().getMethod("get", Object.class);
        Object customResult = getMethodCustom.invoke(customAccessor, customInstance);
        assertEquals("customValue", customResult);
    }
}
