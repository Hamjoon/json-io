package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used by the tests.
     * ----------------------------------------------------------------------- */
    public static class Target {
        private int value;
        private String name;

        public void setValue(int v) {
            this.value = v;
        }

        public void customSetName(String n) {
            this.name = n;
        }

        // getters used for verification
        public int getValue() {
            return value;
        }

        public String getName() {
            return name;
        }
    }

    public static class Other {
        private int value;

        public void setValue(int v) {
            this.value = v;
        }

        public int getValue() {
            return value;
        }
    }

    /** -----------------------------------------------------------------------
     *  Test that the default setter name (set + capitalised field name) is used
     *  when no custom mapping is supplied.
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_UsesDefaultSetter() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field valueField = Target.class.getDeclaredField("value");

        // No custom mappings – empty map
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

        Injector injector = factory.createInjector(valueField, emptyMap, "uid-1");

        // Verify that the injector reports the unique name we passed
        assertEquals("uid-1", injector.getUniqueFieldName());

        // Verify that the injector calls the expected setter method.
        // The default name for field "value" is "setValue".
        // We can confirm this indirectly by performing an injection.
        Target target = new Target();
        injector.inject(target, 42);
        assertEquals(42, target.getValue());
    }

    /** -----------------------------------------------------------------------
     *  Test that a custom method name supplied via the nonStandardNames map
     *  is honoured.
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_UsesCustomMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field nameField = Target.class.getDeclaredField("name");

        // Build a custom mapping: for Target.class, field "name" -> "customSetName"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");
        Map<Class<?>, Map<String, String>> customMap = new HashMap<>();
        customMap.put(Target.class, fieldMap);

        Injector injector = factory.createInjector(nameField, customMap, "uid-2");

        // Perform injection and verify that the custom method was used.
        Target target = new Target();
        injector.inject(target, "Alice");
        assertEquals("Alice", target.getName());
    }

    /** -----------------------------------------------------------------------
     *  Test that a mapping for a different class does NOT affect the injector
     *  created for another class.
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_IgnoresMappingForOtherClass() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field otherValueField = Other.class.getDeclaredField("value");

        // Mapping exists, but for Target.class – should be ignored for Other.class
        Map<String, String> targetFieldMap = new HashMap<>();
        targetFieldMap.put("value", "nonExistentSetter");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Target.class, targetFieldMap);

        Injector injector = factory.createInjector(otherValueField, map, "uid-3");

        // Because the mapping is ignored, the default setter name "setValue" must be used.
        Other other = new Other();
        injector.inject(other, 99);
        assertEquals(99, other.getValue());
    }

    /** -----------------------------------------------------------------------
     *  Test that a null mapping map is treated the same as an empty map.
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_NullMappingMapFallsBackToDefault() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field valueField = Target.class.getDeclaredField("value");

        // Pass null as the mapping map
        Injector injector = factory.createInjector(valueField, null, "uid-4");

        Target target = new Target();
        injector.inject(target, 7);
        assertEquals(7, target.getValue());
    }

    /** -----------------------------------------------------------------------
     *  Test the private static createSetterName logic indirectly via a field whose
     *  name starts with an uppercase character and a single‑character field.
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_FieldNameEdgeCases() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Single‑character field name
        class SingleChar {
            private int x;

            public void setX(int v) {
                this.x = v;
            }

            public int getX() {
                return x;
            }
        }

        // Field name already starts with an uppercase letter
        class UpperCaseField {
            private String URL;

            public void setURL(String url) {
                this.URL = url;
            }

            public String getURL() {
                return URL;
            }
        }

        // --- single character field ---
        Field xField = SingleChar.class.getDeclaredField("x");
        Injector injectorX = factory.createInjector(xField, Collections.emptyMap(), "uid-x");
        SingleChar sc = new SingleChar();
        injectorX.inject(sc, 123);
        assertEquals(123, sc.getX());

        // --- uppercase field name ---
        Field urlField = UpperCaseField.class.getDeclaredField("URL");
        Injector injectorURL = factory.createInjector(urlField, Collections.emptyMap(), "uid-url");
        UpperCaseField uc = new UpperCaseField();
        injectorURL.inject(uc, "http://example.com");
        assertEquals("http://example.com", uc.getURL());
    }
}
