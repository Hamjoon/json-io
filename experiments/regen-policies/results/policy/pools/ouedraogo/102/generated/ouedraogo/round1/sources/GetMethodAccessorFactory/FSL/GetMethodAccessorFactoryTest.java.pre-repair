package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /*** Helper classes used for reflection ***/

    // Simple POJO with a conventional getter (getCount)
    public static class ConventionalGetter {
        private int count;

        public ConventionalGetter(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }
    }

    // POJO that uses a non‑standard getter name (obtainValue)
    public static class NonStandardGetter {
        private String value;

        public NonStandardGetter(String value) {
            this.value = value;
        }

        public String obtainValue() {
            return value;
        }
    }

    // POJO whose field name already starts with an uppercase letter
    public static class UpperCaseField {
        private String URL;

        public UpperCaseField(String URL) {
            this.URL = URL;
        }

        public String getURL() {
            return URL;
        }
    }

    /*** Tests ***/

    @Test
    public void buildAccessor_usesDefaultGetterName_whenNoNonStandardMapping() throws Exception {
        // Arrange
        Field field = ConventionalGetter.class.getDeclaredField("count");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>(); // empty map
        String uniqueName = "unique-default";

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueName);

        // Assert
        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be the conventional getter", "getCount", accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be preserved", uniqueName, accessor.getUniqueFieldName());

        ConventionalGetter instance = new ConventionalGetter(42);
        Object result = accessor.retrieve(instance);
        assertEquals("retrieve() should invoke the getter and return the field value", 42, result);
    }

    @Test
    public void buildAccessor_usesNonStandardGetter_whenMappingProvided() throws Exception {
        // Arrange
        Field field = NonStandardGetter.class.getDeclaredField("value");

        // Build the non‑standard getter map:
        //   Class -> (fieldName -> customGetterName)
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "obtainValue");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(NonStandardGetter.class, fieldMap);

        String uniqueName = "unique-nonstandard";

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueName);

        // Assert
        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals("Method name should be the custom getter from the map", "obtainValue", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());

        NonStandardGetter instance = new NonStandardGetter("hello");
        Object result = accessor.retrieve(instance);
        assertEquals("retrieve() should call the custom getter", "hello", result);
    }

    @Test
    public void buildAccessor_fallsBackToDefault_whenClassNotInMap() throws Exception {
        // Arrange
        Field field = ConventionalGetter.class.getDeclaredField("count");

        // Map contains a different class, not the one we are testing.
        Map<String, String> dummyMap = new HashMap<>();
        dummyMap.put("dummy", "dummyMethod");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(NonStandardGetter.class, dummyMap); // irrelevant entry

        String uniqueName = "unique-fallback";

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueName);

        // Assert
        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals("Should fall back to the conventional getter name", "getCount", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());

        ConventionalGetter instance = new ConventionalGetter(7);
        assertEquals(7, accessor.retrieve(instance));
    }

    @Test
    public void createGetterName_handlesUpperCaseFirstLetter() throws Exception {
        // This test exercises the private static createGetterName method indirectly
        // by using a field whose name already starts with an uppercase character.

        Field field = UpperCaseField.class.getDeclaredField("URL");
        // No non‑standard mapping – we expect the default naming logic to produce "getURL"
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        String uniqueName = "unique-uppercase";

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);

        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals("Expected getter name to preserve the original uppercase letters", "getURL", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());

        UpperCaseField instance = new UpperCaseField("http://example.com");
        Object result = accessor.retrieve(instance);
        assertEquals("http://example.com", result);
    }

    @Test
    public void accessor_exposesCorrectMetadata() throws Exception {
        // Arrange
        Field field = ConventionalGetter.class.getDeclaredField("count");
        Map<Class<?>, Map<String, String>> empty = new HashMap<>();
        String uniqueName = "meta-test";

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Accessor accessor = factory.buildAccessor(field, empty, uniqueName);

        // Assert metadata
        assertEquals("Declaring class should be the class that owns the field", ConventionalGetter.class, accessor.getDeclaringClass());
        assertEquals("Field type should be the type of the underlying field", int.class, accessor.getFieldType());
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be the getter", "getCount", accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be the one supplied", uniqueName, accessor.getUniqueFieldName());
    }
}
