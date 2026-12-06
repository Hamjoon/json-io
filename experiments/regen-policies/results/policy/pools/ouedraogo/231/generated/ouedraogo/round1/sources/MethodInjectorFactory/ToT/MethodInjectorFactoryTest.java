package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /* ----------------------------------------------------------------------
     * Helper classes used by the tests
     * ---------------------------------------------------------------------- */
    public static class Sample {
        private int value = 0;

        public void setValue(int v) {
            this.value = v;
        }

        // custom setter used when a non‑standard mapping is supplied
        public void setCustom(int v) {
            // store double the supplied value so we can see that the custom method ran
            this.value = v * 2;
        }

        public int getValue() {
            return value;
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for the private static createSetterName method
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateSetterName_simpleField() throws Exception {
        Method m = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "field");
        assertEquals("setField", result);
    }

    @Test
    public void testCreateSetterName_singleCharacter() throws Exception {
        Method m = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "x");
        assertEquals("setX", result);
    }

    @Test
    public void testCreateSetterName_alreadyCapitalized() throws Exception {
        Method m = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "Name");
        assertEquals("setName", result);
    }

    /* ----------------------------------------------------------------------
     * Tests for createInjector – default (standard) setter name
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_usesDefaultSetter() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        String uniqueName = "default-uid";

        Injector injector = factory.createInjector(field, emptyMap, uniqueName);

        // sanity checks on the injector itself
        assertNotNull(injector);
        assertEquals(uniqueName, injector.getUniqueFieldName());

        // use the injector to set a value and verify that the standard setter was called
        Sample instance = new Sample();
        injector.inject(instance, 123);
        assertEquals(123, instance.getValue());
    }

    /* ----------------------------------------------------------------------
     * Tests for createInjector – custom method mapping supplied via nonStandardNames
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_usesCustomMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getDeclaredField("value");

        // Build a non‑standard mapping: Sample.class -> ("value" -> "setCustom")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "setCustom");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(Sample.class, fieldMap);

        String uniqueName = "custom-uid";

        Injector injector = factory.createInjector(field, classMap, uniqueName);

        // verify the injector carries the unique name we passed
        assertNotNull(injector);
        assertEquals(uniqueName, injector.getUniqueFieldName());

        // invoke the injector – the custom setter doubles the supplied value
        Sample instance = new Sample();
        injector.inject(instance, 7);
        assertEquals(14, instance.getValue()); // 7 * 2 because setCustom doubles it
    }

    /* ----------------------------------------------------------------------
     * Edge case: field name that starts with an underscore
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_fieldNameWithUnderscore() throws Exception {
        // a tiny class whose field name starts with '_' and follows JavaBean conventions
        class UnderscoreSample {
            private String _name;

            public void set_name(String n) {   // note the method name matches default setter generation
                this._name = n;
            }

            public String get_name() {
                return _name;
            }
        }

        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = UnderscoreSample.class.getDeclaredField("_name");
        Injector injector = factory.createInjector(field, Collections.emptyMap(), "uid-underscore");

        UnderscoreSample instance = new UnderscoreSample();
        injector.inject(instance, "hello");
        assertEquals("hello", instance.get_name());
    }

    /* ----------------------------------------------------------------------
     * Verify that a null mapping entry is safely ignored and the default setter is used
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_nullMappingEntryFallsBackToDefault() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getDeclaredField("value");

        // Create a map that contains the class but maps the field name to null
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", null);
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(Sample.class, fieldMap);

        Injector injector = factory.createInjector(field, classMap, "uid-null-mapping");

        Sample instance = new Sample();
        injector.inject(instance, 55);
        assertEquals(55, instance.getValue()); // default setter must have been used
    }
}
