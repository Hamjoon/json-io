import com.cedarsoftware.io.reflect.Injector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MethodInjectorFactory_createInjector_Test {

//     private MethodInjectorFactory factory;

    static class example {

        static class Person {
        }

        static class Employee {
        }

        static class Manager extends MethodInjectorFactory_createInjector_Test.example.Employee {
        }

        static class User {
        }

        static class AdminUser extends MethodInjectorFactory_createInjector_Test.example.User {
        }

        static class Point {
        }

        static class Task {
        }

        static class EmptyNameHolder {
        }
    }

    static class Person {
    }

    static class Employee {
    }

    static class Manager extends MethodInjectorFactory_createInjector_Test.example.Employee {
    }

    static class User {
    }

    static class AdminUser extends MethodInjectorFactory_createInjector_Test.example.User {
    }

    static class Point {
    }

    static class Task {
    }

    static class EmptyNameHolder {
    }

    /* -----------------------------------------------------------------
    Simple domain classes used by the tests – they are declared directly
    in the test class so that references such as
    {@code MethodInjectorFactory_createInjector_Test.Person} compile.
    -----------------------------------------------------------------
     */
//     static class Person {
    }

//     static class Employee {
    }

//     static class User {
    }

//     static class Manager extends Employee {
    }

//     static class AdminUser extends User {
    }

    // -----------------------------------------------------------------
    private static class SampleClass {
    }

    /**
     * Mimics a package structure {@code com.example} using nested static classes.
     */
    private static class com {

        static class example {

            static class Person {
            }

            static class Employee {
            }

            static class Manager extends MethodInjectorFactory_createInjector_Test.com.example.Employee {
            }

            static class User {
            }

            static class AdminUser extends MethodInjectorFactory_createInjector_Test.com.example.User {
            }

            static class Point {
            }

            static class Task {
            }

            static class EmptyNameHolder {
            }
        }
    }

//     static class example {

        static class Person {
        }

        static class Employee {
        }

        static class Manager extends MethodInjectorFactory_createInjector_Test.com.example.Employee {
        }

        static class User {
        }

        static class AdminUser extends MethodInjectorFactory_createInjector_Test.com.example.User {
        }

        static class Point {
        }

        static class Task {
        }

        static class EmptyNameHolder {
        }
    }

//     static class Person {
    }

//     static class Employee {
    }

//     static class Manager extends MethodInjectorFactory_createInjector_Test.com.example.Employee {
    }

//     static class User {
    }

//     static class AdminUser extends MethodInjectorFactory_createInjector_Test.com.example.User {
    }

//     static class Point {
    }

//     static class Task {
    }

//     static class EmptyNameHolder {
    }

//     static class example {

        static class Person {
        }

        static class Employee {
        }

        static class Manager extends MethodInjectorFactory_createInjector_Test.com.example.Employee {
        }

        static class User {
        }

        static class AdminUser extends MethodInjectorFactory_createInjector_Test.com.example.User {
        }

        static class Point {
        }

        static class Task {
        }

        static class EmptyNameHolder {
        }
    }

//     static class Person {
    }

//     static class Employee {
    }

//     static class Manager extends MethodInjectorFactory_createInjector_Test.com.example.Employee {
    }

//     static class User {
    }

//     static class AdminUser extends MethodInjectorFactory_createInjector_Test.com.example.User {
    }

//     static class Point {
    }

//     static class Task {
    }

//     static class EmptyNameHolder {
    }

//     static class Person {
    }

//     static class Employee {
    }

//     static class Manager extends MethodInjectorFactory_createInjector_Test.com.example.Employee {
    }

//     static class User {
    }

//     static class AdminUser extends MethodInjectorFactory_createInjector_Test.com.example.User {
    }

//     static class Point {
    }

//     static class Task {
    }

//     static class EmptyNameHolder {
    }

//     static class example {

        static class Person {
        }

        static class Employee {
        }

        static class Manager extends MethodInjectorFactory_createInjector_Test.example.Employee {
        }

        static class User {
        }

        static class AdminUser extends MethodInjectorFactory_createInjector_Test.example.User {
        }

        static class Point {
        }

        static class Task {
        }

        static class EmptyNameHolder {
        }
    }

//     static class Person {
    }

//     static class Employee {
    }

//     static class Manager extends MethodInjectorFactory_createInjector_Test.example.Employee {
    }

//     static class User {
    }

//     static class AdminUser extends MethodInjectorFactory_createInjector_Test.example.User {
    }

//     static class Point {
    }

//     static class Task {
    }

//     static class EmptyNameHolder {
    }

//     static class Person {
    }

//     static class Employee {
    }

//     static class Manager extends MethodInjectorFactory_createInjector_Test.example.Employee {
    }

//     static class User {
    }

//     static class AdminUser extends MethodInjectorFactory_createInjector_Test.example.User {
    }

//     static class Point {
    }

//     static class Task {
    }

//     static class EmptyNameHolder {
    }

    /**
     * Simple DTO that holds all parameters required for a successful test case.
     */
    private static class SuccessCase {

        final String fieldName;

        final Class<?> declaringClass;

        final Map<Class<?>, Map<String, String>> nonStandardNames;

        final String uniqueName;

        final String expectedMethodName;

        SuccessCase(String fieldName, Class<?> declaringClass, Map<Class<?>, Map<String, String>> nonStandardNames, String uniqueName, String expectedMethodName) {
            this.fieldName = fieldName;
            this.declaringClass = declaringClass;
            this.nonStandardNames = nonStandardNames;
            this.uniqueName = uniqueName;
            this.expectedMethodName = expectedMethodName;
        }

        @Override
        public String toString() {
            return String.format("field='%s', class='%s', uniqueName='%s', expectedMethod='%s'", fieldName, declaringClass.getSimpleName(), uniqueName, expectedMethodName);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
//         factory = new MethodInjectorFactory();
    }

    /* -------------------------------------------------------------
    Successful scenarios – parameterised
    -------------------------------------------------------------
     */
//     private static Stream<SuccessCase> successCases() {
//         return Stream.of(new SuccessCase("age", MethodInjectorFactory_createInjector_Test.Person.class, map(MethodInjectorFactory_createInjector_Test.Person.class, Map.of("age", "setPersonAge")), "personAgeInjector", "setPersonAge"), new SuccessCase("firstName", MethodInjectorFactory_createInjector_Test.com.example.Person.class, Collections.emptyMap(), "personFirstNameInjector", "setFirstName"), new SuccessCase("age", MethodInjectorFactory_createInjector_Test.com.example.Employee.class, Collections.emptyMap(), "employeeAgeInjector", "setAge"), new SuccessCase("salary", MethodInjectorFactory_createInjector_Test.com.example.Manager.class, map(MethodInjectorFactory_createInjector_Test.com.example.Employee.class, Map.of("salary", "setEmpSalary")), "managerSalaryInjector", "setSalary"), new SuccessCase("id", MethodInjectorFactory_createInjector_Test.com.example.AdminUser.class, map(MethodInjectorFactory_createInjector_Test.com.example.User.class, Map.of("id", "assignUserId")), "adminUserIdInjector", "assignUserId"), new SuccessCase("x", MethodInjectorFactory_createInjector_Test.com.example.Point.class, Collections.emptyMap(), "pointXInjector", "setX"), new SuccessCase("status", MethodInjectorFactory_createInjector_Test.com.example.Task.class, Collections.emptyMap(), null, "setStatus"));
//     }

    /**
     * Helper to build the outer map for test cases.
     */
    private static Map<Class<?>, Map<String, String>> map(Class<?> key, Map<String, String> inner) {
        Map<Class<?>, Map<String, String>> outer = new HashMap<>();
        outer.put(key, inner);
        return outer;
    }

    /**
     * When a non‑standard name mapping exists for the field, the factory must use that
     * method name when delegating to {@link Injector#create(Field, String, String)}.
     */
//     @Test
//     void createInjector_usesCustomMappingWhenPresent() throws Exception {
//         // given
//         Field mockField = mock(Field.class);
//         String fieldName = "myField";
//         when(mockField.getName()).thenReturn(fieldName);
//         Class<?> declaringClass = MethodInjectorFactory_createInjector_Test.SampleClass.class;
//         when(mockField.getDeclaringClass()).thenReturn(declaringClass);
//         String customMethodName = "customSetter";
//         Map<String, String> inner = new HashMap<>();
//         inner.put(fieldName, customMethodName);
//         Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
//         nonStandardNames.put(declaringClass, inner);
//         Injector mockInjector = mock(Injector.class);
//         try (MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class)) {
//             mockedInjector.when(() -> Injector.create(mockField, customMethodName, "unique")).thenReturn(mockInjector);
//             // when
//             Injector result = factory.createInjector(mockField, nonStandardNames, "unique");
//             // then
//             assertSame(mockInjector, result, "Factory should return the Injector produced by Injector.create");
//             mockedInjector.verify(() -> Injector.create(mockField, customMethodName, "unique"));
//         }
//     }

    /**
     * When no mapping is found, the factory must fall back to the conventional
     * setter name – “set” followed by the capitalised field name.
     */
//     @Test
//     void createInjector_usesDefaultSetterWhenNoMapping() throws Exception {
//         // given
//         Field mockField = mock(Field.class);
//         String fieldName = "value";
//         when(mockField.getName()).thenReturn(fieldName);
//         Class<?> declaringClass = MethodInjectorFactory_createInjector_Test.SampleClass.class;
//         when(mockField.getDeclaringClass()).thenReturn(declaringClass);
//         Map<Class<?>, Map<String, String>> nonStandardNames = Collections.emptyMap();
//         String expectedSetter = "set" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
//         Injector mockInjector = mock(Injector.class);
//         try (MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class)) {
//             mockedInjector.when(() -> Injector.create(mockField, expectedSetter, "uid")).thenReturn(mockInjector);
//             // when
//             Injector result = factory.createInjector(mockField, nonStandardNames, "uid");
//             // then
//             assertSame(mockInjector, result, "Factory should use the default setter name when no mapping exists");
//             mockedInjector.verify(() -> Injector.create(mockField, expectedSetter, "uid"));
//         }
//     }

//     @ParameterizedTest(name = "[{index}] field=''{0}'' class=''{1}'' uniqueName=''{2}''")
//     @MethodSource("successCases")
//     void createInjector_successfulScenarios(SuccessCase tc) throws Exception {
//         // given
//         Field mockField = mock(Field.class);
//         when(mockField.getName()).thenReturn(tc.fieldName);
//         when(mockField.getDeclaringClass()).thenReturn(tc.declaringClass);
//         Injector mockInjector = mock(Injector.class);
//         try (MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class)) {
//             mockedInjector.when(() -> Injector.create(mockField, tc.expectedMethodName, tc.uniqueName)).thenReturn(mockInjector);
//             // when
//             Injector result = factory.createInjector(mockField, tc.nonStandardNames, tc.uniqueName);
//             // then
//             assertSame(mockInjector, result, "Factory should return the Injector produced by Injector.create");
//             mockedInjector.verify(() -> Injector.create(mockField, tc.expectedMethodName, tc.uniqueName));
//         }
//     }

    @Test
    void createInjector_nullField_throwsNPE() {
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        assertThrows(NullPointerException.class, () -> factory.createInjector(null, emptyMap, "anyName"), "Passing a null Field must result in NullPointerException");
    }

//     @Test
//     void createInjector_nullNonStandardNames_throwsNPE() throws Exception {
//         Field mockField = mock(Field.class);
//         when(mockField.getName()).thenReturn("age");
//         when(mockField.getDeclaringClass()).thenReturn(MethodInjectorFactory_createInjector_Test.Person.class);
//         assertThrows(NullPointerException.class, () -> factory.createInjector(mockField, null, "personAgeInjector"), "A null nonStandardNames map should cause NullPointerException");
//     }

//     @Test
//     void createInjector_nullKeyInNonStandardNames_throwsNPE() throws Exception {
//         Field mockField = mock(Field.class);
//         when(mockField.getName()).thenReturn("salary");
//         when(mockField.getDeclaringClass()).thenReturn(MethodInjectorFactory_createInjector_Test.com.example.Employee.class);
//         Map<Class<?>, Map<String, String>> mapWithNullKey = new HashMap<>();
//         mapWithNullKey.put(null, Map.of("salary", "setSalary"));
//         assertThrows(NullPointerException.class, () -> factory.createInjector(mockField, mapWithNullKey, "employeeSalaryInjector"));
//     }

//     @Test
//     void createInjector_nullInnerMap_throwsNPE() throws Exception {
//         Field mockField = mock(Field.class);
//         when(mockField.getName()).thenReturn("id");
//         when(mockField.getDeclaringClass()).thenReturn(MethodInjectorFactory_createInjector_Test.com.example.User.class);
//         Map<Class<?>, Map<String, String>> mapWithNullInner = new HashMap<>();
//         mapWithNullInner.put(MethodInjectorFactory_createInjector_Test.com.example.User.class, null);
//         assertThrows(NullPointerException.class, () -> factory.createInjector(mockField, mapWithNullInner, "userIdInjector"));
//     }

//     @Test
//     void createInjector_emptyFieldName_throwsIllegalArgumentException() throws Exception {
//         Field mockField = mock(Field.class);
//         when(mockField.getName()).thenReturn("");
//         when(mockField.getDeclaringClass()).thenReturn(MethodInjectorFactory_createInjector_Test.EmptyNameHolder.class);
//         Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
//         assertThrows(IllegalArgumentException.class, () -> factory.createInjector(mockField, emptyMap, "emptyNameInjector"));
//     }
}