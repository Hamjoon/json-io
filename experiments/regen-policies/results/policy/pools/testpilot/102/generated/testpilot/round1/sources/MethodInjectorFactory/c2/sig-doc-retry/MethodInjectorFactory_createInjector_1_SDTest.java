package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MethodInjectorFactory_createInjector_1_SDTest {

    /**
     * Verifies that {@link MethodInjectorFactory#createInjector(java.lang.reflect.Field, java.util.Map, String)}
     * correctly selects a custom method name when supplied via the {@code nonStandardNames} map
     * and falls back to the conventional JavaBean setter name when no custom mapping exists.
     */
    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // 1.  Custom‑method‑name scenario
        // -----------------------------------------------------------------
        // Class with a private field "value" and a non‑standard setter "customSetValue".
        // Declared as a static nested class so that reflection works reliably.
        class CustomClass {
            private String value;

            // non‑standard setter
            public void customSetValue(String v) {
                this.value = v;
            }

            // standard setter (should NOT be used for this test)
            public void setValue(String v) {
                this.value = "WRONG:" + v;
            }
        }

        // Obtain the field to be injected.
        Field customField = CustomClass.class.getDeclaredField("value");

        // Build a non‑standard name map that tells the factory to use "customSetValue".
        Map<String, String> fieldToMethod = new HashMap<>();
        fieldToMethod.put("value", "customSetValue");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(CustomClass.class, fieldToMethod);

        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Create the injector.
        Injector customInjector = factory.createInjector(customField, nonStandardNames, "custom-uid");

        assertNotNull("Injector should not be null for custom mapping", customInjector);

        // Use the injector to set a value.
        CustomClass customInstance = new CustomClass();
        customInjector.inject(customInstance, "hello");

        // Verify that the custom setter was invoked (i.e., the field holds the exact value).
        Field valueField = CustomClass.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertThat("Custom setter should have been used", valueField.get(customInstance), is("hello"));

        // -----------------------------------------------------------------
        // 2.  Default‑setter scenario (no custom mapping)
        // -----------------------------------------------------------------
        // Class with a private field "age" and a conventional JavaBean setter "setAge".
        class DefaultClass {
            private int age;

            public void setAge(int a) {
                this.age = a;
            }
        }

        Field defaultField = DefaultClass.class.getDeclaredField("age");

        // Empty map – no custom names supplied.
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

        Injector defaultInjector = factory.createInjector(defaultField, emptyMap, "default-uid");

        assertNotNull("Injector should not be null for default mapping", defaultInjector);

        // Use the injector to set a value.
        DefaultClass defaultInstance = new DefaultClass();
        defaultInjector.inject(defaultInstance, 42);

        // Verify that the default setter was invoked.
        Field ageField = DefaultClass.class.getDeclaredField("age");
        ageField.setAccessible(true);
        assertThat("Default setter should have been used", ageField.getInt(defaultInstance), is(42));
    }
}
