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

public class GetMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean with a standard getter
    public static class StandardBean {
        private String name = "standard";

        public String getName() {
            return name;
        }
    }

    // Bean that uses a non‑standard getter name
    public static class NonStandardBean {
        private int value = 42;

        public int retrieveValue() {
            return value;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // ----- Test default (standard) getter handling -----
        Field stdField = StandardBean.class.getDeclaredField("name");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Accessor stdAccessor = factory.buildAccessor(stdField,
                Collections.emptyMap(),
                "name");

        assertNotNull("Accessor for standard getter should not be null", stdAccessor);
        StandardBean stdInstance = new StandardBean();

        // Use reflection to invoke the accessor's get method (avoids compile‑time
        // signature issues if the Accessor interface changes).
        Method getMethod = stdAccessor.getClass().getMethod("get", Object.class);
        Object stdResult = getMethod.invoke(stdAccessor, stdInstance);
        assertEquals("standard", stdResult);

        // ----- Test non‑standard getter handling via the map -----
        Field nsField = NonStandardBean.class.getDeclaredField("value");

        // Build the non‑standard getter map: Class -> (fieldName -> getterName)
        Map<String, String> fieldToGetter = new HashMap<>();
        fieldToGetter.put("value", "retrieveValue");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(NonStandardBean.class, fieldToGetter);

        Accessor nsAccessor = factory.buildAccessor(nsField,
                nonStandardGetters,
                "value");

        assertNotNull("Accessor for non‑standard getter should not be null", nsAccessor);
        NonStandardBean nsInstance = new NonStandardBean();

        Method nsGetMethod = nsAccessor.getClass().getMethod("get", Object.class);
        Object nsResult = nsGetMethod.invoke(nsAccessor, nsInstance);
        assertEquals(42, nsResult);
    }
}
