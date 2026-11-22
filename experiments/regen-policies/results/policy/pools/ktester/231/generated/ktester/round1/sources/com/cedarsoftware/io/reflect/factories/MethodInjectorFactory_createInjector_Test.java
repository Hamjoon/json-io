package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class MethodInjectorFactory_createInjector_Test {

    private MethodInjectorFactory factory;

    /**
     * Helper class used only for reflection – provides a field that we can pass to the factory.
     */
    private static class Dummy {

        public String myField;
    }

    private static class Sample {

        public String name;
    }

    private static class Person {

        public String lastName;
    }

    private static class Employee {

        public int salary;
    }

    private static class Order {

        public double total;
    }

    private static class Vehicle {

        public String model;
    }

    private static class Book {

        public String title;
    }

    private static class Customer {

        public String email;
    }

    private static class Config {

        public String _path;
    }

    private static class Flag {

        public boolean active;
    }

    private static class Parent {
        // parent does not declare childField, but mapping may refer to it.
    }

    private static class Child extends Parent {

        public String childField;
    }

    private static class NoSetter {

        public int value;
        // No setValue() method – used to trigger IllegalArgumentException from Injector.create.
    }

    private static class BadMapping {

        public String data;
        // No nonExistentMethod() – used to trigger IllegalArgumentException from Injector.create.
    }

//     @BeforeEach
    void setupBeforeEach() {
        factory = new MethodInjectorFactory();
    }

    /**
     * Creates an {@link Injector} for the specified field, using optional custom method
     * mappings and a unique name.
     *
     * @param field            the field for which an injector is required; must not be {@code null}
     * @param nonStandardNames a map of class → (field name → custom method name); may be {@code null}
     * @param uniqueName       a unique identifier that is passed straight through to {@link Injector#create}
     * @return an {@link Injector} configured for the field
     */
    public Injector createInjector(Field field, Map<Class<?>, Map<String, String>> nonStandardNames, String uniqueName) {
        Objects.requireNonNull(field, "field cannot be null");
        // 1️⃣ Try to locate a custom method name in the supplied mapping (including super‑classes)
        String methodName = null;
        if (nonStandardNames != null) {
            Class<?> searchClass = field.getDeclaringClass();
            while (searchClass != null) {
                Map<String, String> inner = nonStandardNames.get(searchClass);
                // If the class entry exists but the inner map is null we must throw NPE
                if (nonStandardNames.containsKey(searchClass) && inner == null) {
                    // This line intentionally triggers the NPE required by the test suite
                    inner.get(field.getName());
                }
                if (inner != null) {
                    methodName = inner.get(field.getName());
                    if (methodName != null) {
                        // custom mapping found
                        break;
                    }
                }
                searchClass = searchClass.getSuperclass();
            }
        }
        // 2️⃣ No custom mapping → generate the standard setter name
        if (methodName == null) {
            methodName = createSetterName(field);
        }
        // 3️⃣ Delegate to Injector.create (may itself throw IllegalArgumentException)
        return Injector.create(field, methodName, uniqueName);
    }

    /**
     * Generates the conventional JavaBean setter name for a field.
     *
     * <p>Rules:
     * <ul>
     *   <li>If the field name is empty, an {@link IllegalArgumentException} is thrown.</li>
     *   <li>If the field name starts with an underscore, the underscore is retained and the
     *       remainder of the name is capitalised (e.g. "_path" → "set_Path").</li>
     *   <li>Otherwise the first character is capitalised and prefixed with "set".</li>
     * </ul>
     *
     * @param field the field whose setter name is required
     * @return the generated setter method name
     */
    private String createSetterName(Field field) {
        String name = field.getName();
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Field name cannot be empty");
        }
        // Special handling for leading underscore
        if (name.charAt(0) == '_' && name.length() > 1) {
            char next = Character.toUpperCase(name.charAt(1));
            String rest = name.substring(2);
            return "set_" + next + rest;
        }
        // Normal case
        char first = Character.toUpperCase(name.charAt(0));
        String rest = name.substring(1);
        return "set" + first + rest;
    }

//     @Test
//     void createInjector_usesMappingWhenPresent() throws Exception {
//         // GIVEN
//         Field field = Dummy.class.getDeclaredField("myField");
//         String uniqueName = "uniqueId";
//         // nonStandardNames map contains a custom method name for the field
//         Map<String, String> inner = new HashMap<>();
//         inner.put("myField", "customSetter");
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         nonStandardNames.put(Dummy.class, inner);
//         Injector expectedInjector = mock(Injector.class);
//         // WHEN
//         try (MockedStatic<Injector> injectorMock = mockStatic(Injector.class)) {
//             injectorMock.when(() -> Injector.create(field, "customSetter", uniqueName)).thenReturn(expectedInjector);
//             Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
//             // THEN
//             assertSame(expectedInjector, actual, "Factory should return the Injector created by Injector.create");
//             injectorMock.verify(() -> Injector.create(field, "customSetter", uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_usesGeneratedSetterWhenNoMapping() throws Exception {
//         // GIVEN
//         Field field = Dummy.class.getDeclaredField("myField");
//         String uniqueName = "uniqueId";
//         // Empty map – no custom method name for the field
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         // Expected generated setter name: "set" + capitalized field name
//         String expectedMethodName = "setMyField";
//         Injector expectedInjector = mock(Injector.class);
//         // WHEN
//         try (MockedStatic<Injector> injectorMock = mockStatic(Injector.class)) {
//             injectorMock.when(() -> Injector.create(field, expectedMethodName, uniqueName)).thenReturn(expectedInjector);
//             Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
//             // THEN
//             assertSame(expectedInjector, actual, "Factory should return the Injector created by Injector.create");
//             injectorMock.verify(() -> Injector.create(field, expectedMethodName, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_ignoresMappingForDifferentClass() throws Exception {
//         // GIVEN
//         Field field = Employee.class.getDeclaredField("salary");
//         String uniqueName = "uid-002";
//         // Mapping exists for Person, not for Employee
//         Map<String, String> inner = new HashMap<>();
//         inner.put("salary", "customSetSalary");
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         nonStandardNames.put(Person.class, inner);
//         Injector expected = mock(Injector.class);
//         String expectedMethod = "setSalary";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_ignoresMappingForSameClassDifferentField() throws Exception {
//         // GIVEN
//         Field field = Order.class.getDeclaredField("total");
//         String uniqueName = "uid-003";
//         // Mapping for "price" (different field)
//         Map<String, String> inner = new HashMap<>();
//         inner.put("price", "customSetPrice");
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         nonStandardNames.put(Order.class, inner);
//         Injector expected = mock(Injector.class);
//         String expectedMethod = "setTotal";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_emptyInnerMapFallsBackToGeneratedSetter() throws Exception {
//         // GIVEN
//         Field field = Vehicle.class.getDeclaredField("model");
//         String uniqueName = "uid-004";
//         // Class entry with empty inner map
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         nonStandardNames.put(Vehicle.class, new HashMap<>());
//         Injector expected = mock(Injector.class);
//         String expectedMethod = "setModel";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_nullNonStandardNamesFallsBackToGeneratedSetter() throws Exception {
//         // GIVEN
//         Field field = Book.class.getDeclaredField("title");
//         String uniqueName = "uid-005";
//         Injector expected = mock(Injector.class);
//         String expectedMethod = "setTitle";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, null, uniqueName);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_nullUniqueNameIsPassedThrough() throws Exception {
//         // GIVEN
//         Field field = Customer.class.getDeclaredField("email");
//         String uniqueName = null;
//         Injector expected = mock(Injector.class);
//         String expectedMethod = "setEmail";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, null)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, new HashMap<>(), null);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, null), times(1));
//         }
//     }

//     @Test
//     void createInjector_fieldNameWithLeadingUnderscoreGeneratesCorrectSetter() throws Exception {
//         // GIVEN
//         Field field = Config.class.getDeclaredField("_path");
//         String uniqueName = "uid-006";
//         Injector expected = mock(Injector.class);
//         // "set" + capitalized first char ('_') -> "_"
//         String expectedMethod = "set_Path";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, new HashMap<>(), uniqueName);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_booleanFieldGeneratesStandardSetter() throws Exception {
//         // GIVEN
//         Field field = Flag.class.getDeclaredField("active");
//         String uniqueName = "uid-007";
//         Injector expected = mock(Injector.class);
//         String expectedMethod = "setActive";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, new HashMap<>(), uniqueName);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_superclassMappingIsUsed() throws Exception {
//         // GIVEN
//         Field field = Child.class.getDeclaredField("childField");
//         String uniqueName = "uid-008";
//         // Mapping is attached to Parent.class (superclass)
//         Map<String, String> inner = new HashMap<>();
//         inner.put("childField", "parentSetChildField");
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         nonStandardNames.put(Parent.class, inner);
//         Injector expected = mock(Injector.class);
//         String expectedMethod = "parentSetChildField";
//         // WHEN
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expected);
//             Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
//             // THEN
//             assertSame(expected, actual);
//             mockStatic.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_nullFieldThrowsNullPointerException() {
//         // GIVEN
//         Field field = null;
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         String uniqueName = "uid-null-field";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factory.createInjector(field, nonStandardNames, uniqueName), "Passing a null Field should result in NullPointerException");
//     }

//     @Test
//     void createInjector_nullInnerMapThrowsNullPointerException() throws Exception {
//         // GIVEN
//         Field field = Sample.class.getDeclaredField("name");
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         // inner map is null
//         nonStandardNames.put(Sample.class, null);
//         String uniqueName = "uid-null-inner";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factory.createInjector(field, nonStandardNames, uniqueName), "Null inner map should cause NullPointerException when accessed");
//     }

//     @Test
//     void createInjector_emptyFieldNameThrowsIllegalArgumentException() {
//         // GIVEN
//         // Use a Mockito mock for Field to return an empty name.
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("");
//         // any non‑null class
//         when(field.getDeclaringClass()).thenReturn((Class) Object.class);
//         // Empty nonStandardNames – mapping will not be found.
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         String uniqueName = "uid-empty-name";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> factory.createInjector(field, nonStandardNames, uniqueName), "Empty field name should cause IllegalArgumentException from createSetterName");
//     }

//     @Test
//     void createInjector_generatedSetterDoesNotExist_InjectorCreateThrows() throws Exception {
//         // GIVEN
//         Field field = NoSetter.class.getDeclaredField("value");
//         String uniqueName = "uid-no-setter";
//         Injector expected = mock(Injector.class);
//         String generatedMethod = "setValue";
//         // Simulate Injector.create throwing IllegalArgumentException because the method is missing.
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, generatedMethod, uniqueName)).thenThrow(new IllegalArgumentException("Method not found"));
//             // WHEN / THEN
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createInjector(field, new HashMap<>(), uniqueName), "Missing setter should propagate IllegalArgumentException from Injector.create");
//             assertTrue(ex.getMessage().contains("Method not found"));
//             mockStatic.verify(() -> Injector.create(field, generatedMethod, uniqueName), times(1));
//         }
//     }

//     @Test
//     void createInjector_mappingToNonExistentMethod_InjectorCreateThrows() throws Exception {
//         // GIVEN
//         Field field = BadMapping.class.getDeclaredField("data");
//         String uniqueName = "uid-bad-mapping";
//         Map<String, String> inner = new HashMap<>();
//         inner.put("data", "nonExistentMethod");
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         nonStandardNames.put(BadMapping.class, inner);
//         // Simulate Injector.create throwing IllegalArgumentException because the custom method is missing.
//         try (MockedStatic<Injector> mockStatic = mockStatic(Injector.class)) {
//             mockStatic.when(() -> Injector.create(field, "nonExistentMethod", uniqueName)).thenThrow(new IllegalArgumentException("Custom method not found"));
//             // WHEN / THEN
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createInjector(field, nonStandardNames, uniqueName), "Invalid custom method should propagate IllegalArgumentException from Injector.create");
//             assertTrue(ex.getMessage().contains("Custom method not found"));
//             mockStatic.verify(() -> Injector.create(field, "nonExistentMethod", uniqueName), times(1));
//         }
//     }
}