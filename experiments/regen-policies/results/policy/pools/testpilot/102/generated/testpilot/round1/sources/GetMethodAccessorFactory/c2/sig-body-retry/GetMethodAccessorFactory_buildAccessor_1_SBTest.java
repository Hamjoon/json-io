package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactory_buildAccessor_1_SBTest {

    // Simple POJO used for the test
    public static class Sample {
        private int value = 7;               // default value for the standard getter test

        public int getValue() {
            return value;                    // standard JavaBean getter
        }

        public int customGetter() {
            return 42;                       // non‑standard getter returns a distinct value
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // --------------------------------------------------------------------
        // 1) Verify that when no non‑standard getter is supplied the factory
        //    creates an accessor that uses the conventional "getX" method.
        // --------------------------------------------------------------------
        Field field = Sample.class.getDeclaredField("value");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // empty map → no non‑standard getter
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

        Accessor standardAccessor = factory.buildAccessor(field, emptyMap, "value");
        Sample standardInstance = new Sample();               // value = 7

        // Use reflection to call the accessor's get method – this works regardless of the exact signature
        Method accessorGet = Accessor.class.getMethod("get", Object.class);
        Object standardResult = accessorGet.invoke(standardAccessor, standardInstance);

        assertEquals("Accessor should invoke the standard getter (getValue)",
                     7, standardResult);

        // --------------------------------------------------------------------
        // 2) Verify that when a non‑standard getter is supplied the factory
        //    creates an accessor that uses the supplied method name.
        // --------------------------------------------------------------------
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customGetter");                 // map field → non‑standard method
        Map<Class<?>, Map<String, String>> nonStandardMap = new HashMap<>();
        nonStandardMap.put(Sample.class, fieldMap);

        Accessor customAccessor = factory.buildAccessor(field, nonStandardMap, "value");
        Sample customInstance = new Sample();                 // value = 7 (ignored by customGetter)

        Object customResult = accessorGet.invoke(customAccessor, customInstance);

        assertEquals("Accessor should invoke the non‑standard getter (customGetter)",
                     42, customResult);
    }
}
