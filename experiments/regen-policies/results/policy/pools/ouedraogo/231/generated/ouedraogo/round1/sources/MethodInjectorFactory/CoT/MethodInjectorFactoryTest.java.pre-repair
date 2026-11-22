package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MethodInjectorFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only for testing
     * ----------------------------------------------------------------------- */
    private static class SimpleBean {
        private String name;
        private int count;
    }

    /** -----------------------------------------------------------------------
     *  1.  List of public methods (including inherited default methods)
     * ----------------------------------------------------------------------- */
    // From InjectorFactory (inherited)
    //   Injector createInjector(Field field,
    //                           Map<Class<?>, Map<String, String>> nonStandardNames,
    //                           String uniqueName);
    //   default String getMapping(Map<Class<?>, Map<String, String>> classToMapping,
    //                             Class<?> c,
    //                             String fieldName);
    //
    // From MethodInjectorFactory (declared)
    //   public Injector createInjector(Field field,
    //                                 Map<Class<?>, Map<String, String>> nonStandardNames,
    //                                 String uniqueName);

    /** -----------------------------------------------------------------------
     *  2.  Basic functionality tests for createInjector()
     * ----------------------------------------------------------------------- */

    @Test
    public void testCreateInjector_usesCustomMappingWhenPresent() throws Exception {
        // arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = SimpleBean.class.getDeclaredField("name");

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");                 // custom method name for field 'name'

        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(SimpleBean.class, fieldMap);

        String uniqueName = "u1";

        // act
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // assert
        // The Injector created via Injector.create(Field, String, String) stores the method name
        // as its display name (and also as its logical name).  We verify that the custom name
        // is the one the injector reports.
        assertNotNull(injector);
        assertThat(injector.getDisplayName(), is("customSetName"));
        assertThat(injector.getName(), is("customSetName"));
        assertThat(injector.getUniqueFieldName(), is(uniqueName));
    }

    @Test
    public void testCreateInjector_usesDefaultSetterWhenNoCustomMapping() throws Exception {
        // arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = SimpleBean.class.getDeclaredField("count");   // field name "count"

        // empty mapping – no custom name for this field
        Map<Class<?>, Map<String, String>> nonStandardNames = Collections.emptyMap();

        String uniqueName = "u2";

        // act
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // assert
        assertNotNull(injector);
        // default setter should be "setCount"
        assertThat(injector.getDisplayName(), is("setCount"));
        assertThat(injector.getName(), is("setCount"));
        assertThat(injector.getUniqueFieldName(), is(uniqueName));
    }

    @Test
    public void testCreateInjector_worksWhenMappingIsNull() throws Exception {
        // arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = SimpleBean.class.getDeclaredField("name");

        // Passing null for the mapping map – the factory should treat it as empty
        String uniqueName = "u3";

        // act
        Injector injector = factory.createInjector(field, null, uniqueName);

        // assert
        assertNotNull(injector);
        // default setter should be "setName"
        assertThat(injector.getDisplayName(), is("setName"));
        assertThat(injector.getName(), is("setName"));
        assertThat(injector.getUniqueFieldName(), is(uniqueName));
    }

    @Test(expected = NullPointerException.class)
    public void testCreateInjector_throwsWhenFieldIsNull() {
        // arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // act
        factory.createInjector(null, Collections.emptyMap(), "any");
        // assert – expecting NullPointerException
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testCreateSetterNameHandlesSingleCharacterField() throws Exception {
        // The private static method createSetterName is not visible, so we reach it via reflection.
        // This test ensures that a single‑character field name is transformed correctly.
        String fieldName = "x";

        // Use reflection to invoke the private static method
        java.lang.reflect.Method method = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);
        String setterName = (String) method.invoke(null, fieldName);

        assertThat(setterName, is("setX"));
    }

    @Test
    public void testCreateSetterNamePreservesUppercaseFirstLetter() throws Exception {
        // Field name already starts with an uppercase letter.
        String fieldName = "Url";

        java.lang.reflect.Method method = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);
        String setterName = (String) method.invoke(null, fieldName);

        // Expected: "setUrl" (only the first character is upper‑cased again, which leaves it unchanged)
        assertThat(setterName, is("setUrl"));
    }

    @Test
    public void testGetMapping_DefaultImplementationHandlesMissingEntries() {
        // The default method getMapping is defined in InjectorFactory.
        // We verify that when there is no entry for the class or field, it returns null.
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<Class<?>, Map<String, String>> mappings = new HashMap<>();
        // No entry for SimpleBean at all
        String result = factory.getMapping(mappings, SimpleBean.class, "nonExistingField");

        assertNull(result);
    }

    @Test
    public void testGetMapping_ReturnsCorrectValueWhenPresent() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");

        Map<Class<?>, Map<String, String>> mappings = new HashMap<>();
        mappings.put(SimpleBean.class, fieldMap);

        String result = factory.getMapping(mappings, SimpleBean.class, "name");

        assertThat(result, is("customSetName"));
    }

    /** -----------------------------------------------------------------------
     *  4.  Integration style test – verify that the Injector can actually inject a value
     * ----------------------------------------------------------------------- */
    @Test
    public void testInjectorInjectsValueUsingGeneratedSetter() throws Exception {
        // This test goes a step further: after obtaining the Injector, we call inject()
        // and verify that the underlying object's field has been set.
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = SimpleBean.class.getDeclaredField("name");

        Injector injector = factory.createInjector(field, Collections.emptyMap(), "injectTest");

        SimpleBean bean = new SimpleBean();

        // Use the injector to set the value
        injector.inject(bean, "testValue");

        // Verify that the private field now holds the injected value.
        field.setAccessible(true);
        Object actual = field.get(bean);
        assertThat(actual, is((Object) "testValue"));
    }
}
