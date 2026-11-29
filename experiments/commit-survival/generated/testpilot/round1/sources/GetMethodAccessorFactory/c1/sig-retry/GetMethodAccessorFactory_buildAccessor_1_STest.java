package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean with a standard getter
    public static class StandardBean {
        private final String name;

        public StandardBean(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    // Bean that uses a non‑standard getter name
    public static class NonStandardBean {
        private final int value;

        public NonStandardBean(int value) {
            this.value = value;
        }

        // note the unconventional name
        public int customGetter() {
            return value;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // ---- Test standard getter handling ----
        Field stdField = StandardBean.class.getDeclaredField("name");
        Accessor stdAccessor = factory.buildAccessor(stdField, Collections.emptyMap(), "name");
        StandardBean stdInstance = new StandardBean("Alice");
        // Cast the argument to Object to match the Accessor#get signature
        Object stdResult = stdAccessor.get((Object) stdInstance);
        assertEquals("Alice", stdResult);

        // ---- Test non‑standard getter handling via the map ----
        // Build the map: Class -> (fieldName -> getterMethodName)
        Map<Class<?>, Map<String, String>> nonStandardMap = new HashMap<>();
        Map<String, String> fieldToGetter = new HashMap<>();
        fieldToGetter.put("value", "customGetter"); // tell the factory to use customGetter for field "value"
        nonStandardMap.put(NonStandardBean.class, fieldToGetter);

        Field nsField = NonStandardBean.class.getDeclaredField("value");
        Accessor nsAccessor = factory.buildAccessor(nsField, nonStandardMap, "value");
        NonStandardBean nsInstance = new NonStandardBean(42);
        // Cast the argument to Object to match the Accessor#get signature
        Object nsResult = nsAccessor.get((Object) nsInstance);
        assertEquals(42, nsResult);
    }
}
