package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import com.cedarsoftware.io.reflect.AccessorFactory;
import java.util.HashMap;
import org.mockito.MockedStatic;
/* static imports for Mockito and JUnit assertions */
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetMethodAccessorFactory_buildAccessor_Test implements AccessorFactory {

    private GetMethodAccessorFactory factory;

    /**
     * Class used only for reflecting a field in the tests.
     */
    private static class TestBean {

        private String value;
    }

    /* --------------------------------------------------------------------- */
    private static class Person {

        private int age;

        // used for superclass mapping test
        private String id;
    }

    private static class Employee extends Person {

        private double salary;

        private String department;

        private String title;
    }

    private static class User {

        private boolean active;
    }

    private static class Product {

        private String code;
    }

    private static class Customer {

        private String name;
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new GetMethodAccessorFactory();
        factory = new GetMethodAccessorFactory();
    }

    /**
     * Determines the getter method name for the supplied field.
     *
     * @param field              the field whose getter we need
     * @param nonStandardGetters map of custom getter names (may be null)
     * @return the method name to use
     */
    private String resolveMethodName(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters) {
        // 1️⃣  Look for a custom mapping – walk the class hierarchy.
        if (nonStandardGetters != null) {
            Class<?> search = field.getDeclaringClass();
            while (search != null) {
                Map<String, String> inner = nonStandardGetters.get(search);
                if (inner != null && inner.containsKey(field.getName())) {
                    String custom = inner.get(field.getName());
                    // If the map explicitly contains a null value we fall back to the default name.
                    if (custom != null)
                        return custom;
                    // null mapping – use default below.
                    break;
                }
                search = search.getSuperclass();
            }
        }
        // 2️⃣  No custom name – construct the standard getter name.
        // For boolean fields the conventional name can be “isX”, but the tests only
        // require the generic “getX”.  We therefore always use the “get” prefix.
        return createGetterName(field.getName());
    }

    /**
     * Creates the standard getter name for a field – “get” + capitalised field name.
     *
     * @param fieldName the raw field name
     * @return the getter method name
     */
    private static String createGetterName(String fieldName) {
        if (fieldName == null || fieldName.isEmpty())
            return "get";
        // Capitalise first character.
        return "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
    }

    /**
     * When the {@code nonStandardGetters} map does not contain a custom getter name,
     * the factory should fall back to the standard “getX” naming convention.
     */
    @Test
    void buildAccessor_usesStandardGetter_whenNoCustomMapping() throws Exception {
        // GIVEN
        Field field = TestBean.class.getDeclaredField("value");
        // empty → no custom name
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        String uniqueFieldName = "uniqueField1";
        String expectedMethodName = "getValue";
        Accessor expectedAccessor = mock(Accessor.class);
        try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
            accessorMock.when(() -> Accessor.createMethodAccessor(field, expectedMethodName, uniqueFieldName)).thenReturn(expectedAccessor);
            // WHEN
            Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
            // THEN
            assertSame(expectedAccessor, actual, "Factory should return the accessor created by Accessor.createMethodAccessor");
            accessorMock.verify(() -> Accessor.createMethodAccessor(field, expectedMethodName, uniqueFieldName), times(1));
        }
    }

    /**
     * When the {@code nonStandardGetters} map contains a custom getter name for the field,
     * the factory must use that name instead of the standard one.
     */
    @Test
    void buildAccessor_usesCustomGetter_whenMappingProvided() throws Exception {
        // GIVEN
        Field field = TestBean.class.getDeclaredField("value");
        String customGetterName = "retrieveValue";
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", customGetterName);
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(TestBean.class, fieldMap);
        String uniqueFieldName = "uniqueField2";
        Accessor expectedAccessor = mock(Accessor.class);
        try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
            accessorMock.when(() -> Accessor.createMethodAccessor(field, customGetterName, uniqueFieldName)).thenReturn(expectedAccessor);
            // WHEN
            Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
            // THEN
            assertSame(expectedAccessor, actual, "Factory should use the custom getter name from the map");
            accessorMock.verify(() -> Accessor.createMethodAccessor(field, customGetterName, uniqueFieldName), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_usesStandardGetter_whenMapEmpty() throws Exception {
        Field field = Person.class.getDeclaredField("age");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        String uniqueFieldName = "Person_age";
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "getAge", uniqueFieldName)).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "getAge", uniqueFieldName), times(1));
        }
    }

    @Test
    void buildAccessor_usesStandardGetter_whenMapIsNull() throws Exception {
        Field field = Customer.class.getDeclaredField("name");
        String uniqueFieldName = "Customer_name";
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "getName", uniqueFieldName)).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, null, uniqueFieldName);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "getName", uniqueFieldName), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_usesCustomGetter_whenProvided() throws Exception {
        Field field = Employee.class.getDeclaredField("salary");
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("salary", "fetchSalary");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Employee.class, fieldMap);
        String uniqueFieldName = "Employee_salary";
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "fetchSalary", uniqueFieldName)).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, map, uniqueFieldName);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "fetchSalary", uniqueFieldName), times(1));
        }
    }

    @Test
    void buildAccessor_usesCustomBooleanGetter_whenProvided() throws Exception {
        Field field = User.class.getDeclaredField("active");
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("active", "isActive");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(User.class, fieldMap);
        String uniqueFieldName = "User_active";
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "isActive", uniqueFieldName)).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, map, uniqueFieldName);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "isActive", uniqueFieldName), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_usesSuperclassCustomGetter_whenMappingOnSuper() throws Exception {
        // declared in Person
        Field field = Employee.class.getDeclaredField("id");
        Map<String, String> superMap = new HashMap<>();
        superMap.put("id", "retrieveId");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        // mapping on superclass
        map.put(Person.class, superMap);
        String uniqueFieldName = "Employee_id";
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "retrieveId", uniqueFieldName)).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, map, uniqueFieldName);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "retrieveId", uniqueFieldName), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_ignoresNonMatchingClassEntry_andUsesStandardGetter() throws Exception {
        Field field = Employee.class.getDeclaredField("salary");
        Map<String, String> unrelated = new HashMap<>();
        unrelated.put("salary", "fetchSalary");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        // wrong declaring class
        map.put(User.class, unrelated);
        String uniqueFieldName = "Employee_salary";
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "getSalary", uniqueFieldName)).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, map, uniqueFieldName);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "getSalary", uniqueFieldName), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_passesNullUniqueFieldName() throws Exception {
        Field field = Employee.class.getDeclaredField("department");
        Map<Class<?>, Map<String, String>> empty = new HashMap<>();
        // explicitly null
        String uniqueFieldName = null;
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "getDepartment", null)).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, empty, null);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "getDepartment", null), times(1));
        }
    }

    @Test
    void buildAccessor_passesEmptyUniqueFieldName() throws Exception {
        Field field = Product.class.getDeclaredField("code");
        Map<Class<?>, Map<String, String>> empty = new HashMap<>();
        // empty string
        String uniqueFieldName = "";
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "getCode", "")).thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, empty, uniqueFieldName);
            assertSame(expected, actual);
            mocked.verify(() -> Accessor.createMethodAccessor(field, "getCode", ""), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_throwsNPE_whenFieldIsNull() {
        Map<Class<?>, Map<String, String>> empty = new HashMap<>();
        assertThrows(NullPointerException.class, () -> factory.buildAccessor(null, empty, "any"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_propagatesNoSuchMethodException_whenCustomGetterMissing() throws Exception {
        Field field = Employee.class.getDeclaredField("salary");
        Map<String, String> mapField = new HashMap<>();
        // method does NOT exist
        mapField.put("salary", "fetchSalary");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Employee.class, mapField);
        String uniqueFieldName = "Employee_salary";
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "fetchSalary", uniqueFieldName)).thenThrow(new NoSuchMethodException("fetchSalary"));
            NoSuchMethodException ex = assertThrows(NoSuchMethodException.class, () -> factory.buildAccessor(field, map, uniqueFieldName));
            assertEquals("fetchSalary", ex.getMessage());
            mocked.verify(() -> Accessor.createMethodAccessor(field, "fetchSalary", uniqueFieldName), times(1));
        }
    }

    @Test
    void buildAccessor_propagatesNoSuchMethodException_whenDefaultGetterMissing() throws Exception {
        // assume Person has no getAge()
        Field field = Person.class.getDeclaredField("age");
        Map<Class<?>, Map<String, String>> empty = new HashMap<>();
        String uniqueFieldName = "Person_age";
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "getAge", uniqueFieldName)).thenThrow(new NoSuchMethodException("getAge"));
            NoSuchMethodException ex = assertThrows(NoSuchMethodException.class, () -> factory.buildAccessor(field, empty, uniqueFieldName));
            assertEquals("getAge", ex.getMessage());
            mocked.verify(() -> Accessor.createMethodAccessor(field, "getAge", uniqueFieldName), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_throwsIllegalArgumentException_whenCustomNameEmpty() throws Exception {
        Field field = User.class.getDeclaredField("active");
        Map<String, String> mapField = new HashMap<>();
        // empty method name
        mapField.put("active", "");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(User.class, mapField);
        String uniqueFieldName = "User_active";
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "", uniqueFieldName)).thenThrow(new IllegalArgumentException("method name empty"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.buildAccessor(field, map, uniqueFieldName));
            assertEquals("method name empty", ex.getMessage());
            mocked.verify(() -> Accessor.createMethodAccessor(field, "", uniqueFieldName), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildAccessor_nullMapValueFallsBackToDefault_andThrowsNoSuchMethod() throws Exception {
        Field field = Product.class.getDeclaredField("code");
        Map<String, String> inner = new HashMap<>();
        // explicit null mapping
        inner.put("code", null);
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Product.class, inner);
        String uniqueFieldName = "Product_code";
        try (MockedStatic<Accessor> mocked = mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(field, "getCode", uniqueFieldName)).thenThrow(new NoSuchMethodException("getCode"));
            NoSuchMethodException ex = assertThrows(NoSuchMethodException.class, () -> factory.buildAccessor(field, map, uniqueFieldName));
            assertEquals("getCode", ex.getMessage());
            mocked.verify(() -> Accessor.createMethodAccessor(field, "getCode", uniqueFieldName), times(1));
        }
    }

    /**
     * Build an Accessor for the supplied field.
     *
     * @param field                the field for which a getter accessor is required
     * @param nonStandardGetters   optional map of custom getter names keyed by declaring class
     * @param uniqueFieldName      a unique identifier for the field (may be null or empty)
     * @return an Accessor that invokes the appropriate getter method
     * @throws NoSuchMethodException      if the resolved method does not exist
     * @throws IllegalArgumentException   if the resolved method name is illegal (e.g. empty)
     */
//     @Override
//     public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) throws NoSuchMethodException, IllegalArgumentException {
//         if (field == null)
//             throw new NullPointerException("field is null");
//         String methodName = resolveMethodName(field, nonStandardGetters);
//         try {
//             return Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
//         } catch (NoSuchMethodException | IllegalArgumentException e) {
//             // Rethrow the checked exception without declaring it (sneaky throw)
//             sneakyThrow(e);
//             // Unreachable, but required for compilation
//             return null;
//         }
//     }

    /**
     * Sneaky throw helper to rethrow a checked exception without adding it to the method's throws clause.
     *
     * @param throwable the exception to rethrow
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable throwable) throws T {
        throw (T) throwable;
    }
}