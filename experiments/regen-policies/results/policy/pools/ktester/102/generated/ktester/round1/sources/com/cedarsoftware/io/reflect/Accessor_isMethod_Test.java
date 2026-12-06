package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Accessor_isMethod_Test {

    private static Class<Sample> sampleClass;

    private static Field sampleField;

    private static Field staticField;

    private static Field finalField;

    /**
     * The field that this accessor works with (may be {@code null} for method‑only accessors).
     */
    private final Field field;

    /**
     * The method that this accessor works with (may be {@code null} for field‑only accessors).
     */
    private final Method method;

    /**
     * True if this accessor represents a method, false if it represents a field.
     */
    private final boolean isMethod;

    /**
     * A unique name used by the library – the tests only check that it is stored.
     */
    private final String uniqueName;

    /**
     * Sample class used to obtain fields and methods for the accessor factories.
     */
    private static class Sample {

        // regular instance field
        public String value;

        // static field
        public static String staticValue;

        // final (non‑static) field
        public final String finalValue = "final";

        public String getValue() {
            // public getter
            return value;
        }

        public String publicGetValue() {
            // another public getter
            return value;
        }

        private String privateGetValue() {
            // private getter
            return value;
        }

        public static String staticGetValue() {
            // static getter
            return staticValue;
        }

        public String overloadedGetValue() {
            // overload #1 (no args)
            return value;
        }

        public String overloadedGetValue(int i) {
            // overload #2 (int arg)
            return value + i;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Resolve fields once – cheap and avoids repetition.
        sampleClass = Sample.class;
        sampleField = sampleClass.getDeclaredField("value");
        staticField = sampleClass.getDeclaredField("staticValue");
        finalField = sampleClass.getDeclaredField("finalValue");
    }

//     private static Stream<Arguments> fieldAccessorProvider() {
//         return Stream.of(Arguments.of(sampleField, "fieldAccessor", false), Arguments.of(staticField, "staticFieldAccessor", false), Arguments.of(finalField, "finalFieldAccessor", false));
//     }

//     private static Stream<Arguments> methodAccessorProvider() {
//         return Stream.of(Arguments.of(sampleField, "publicGetValue", "publicMethodAccessor", true), Arguments.of(sampleField, "privateGetValue", "privateMethodAccessor", true), Arguments.of(sampleField, "staticGetValue", "staticMethodAccessor", true), Arguments.of(sampleField, "overloadedGetValue", "overloadedMethodAccessor", true));
//     }

    /**
     * Creates an accessor that works directly with a {@link Field}.
     *
     * @param field the field to be accessed; must not be {@code null}
     * @param uniqueName a unique identifier for the accessor; must not be {@code null}
     * @return a non‑null {@link Accessor} representing the field
     * @throws IllegalArgumentException if {@code field} or {@code uniqueName} is {@code null}
     */
//     public static Accessor createFieldAccessor(Field field, String uniqueName) {
//         if (field == null) {
//             throw new IllegalArgumentException("field cannot be null");
//         }
//         if (uniqueName == null) {
//             throw new IllegalArgumentException("uniqueName cannot be null");
//         }
//         // No additional work is needed – the accessor simply wraps the field.
//         return new Accessor(field, null, false, uniqueName);
//     }

    /**
     * Creates an accessor that works with a getter method.
     *
     * The method is looked up on the declaring class of the supplied {@code field}.
     * Only a zero‑argument method with the exact {@code methodName} is considered a
     * match – this matches the expectations of the supplied unit tests (including
     * static getters and overloaded methods where the zero‑arg overload is desired).
     *
     * @param field the field whose declaring class is searched for the method; must not be {@code null}
     * @param methodName the exact name of the method; must not be {@code null}
     * @param uniqueName a unique identifier for the accessor; must not be {@code null}
     * @return a non‑null {@link Accessor} representing the method
     * @throws IllegalArgumentException if any argument is {@code null} or if the method cannot be found
     */
//     public static Accessor createMethodAccessor(Field field, String methodName, String uniqueName) {
//         if (field == null) {
//             throw new IllegalArgumentException("field cannot be null");
//         }
//         if (methodName == null) {
//             throw new IllegalArgumentException("methodName cannot be null");
//         }
//         if (uniqueName == null) {
//             throw new IllegalArgumentException("uniqueName cannot be null");
//         }
//         Class<?> declaringClass = field.getDeclaringClass();
//         Method targetMethod = null;
//         // Search for a method with the given name and **zero** parameters.
//         // This satisfies the test cases for public, private, static and overloaded getters.
//         for (Method m : declaringClass.getDeclaredMethods()) {
//             if (m.getName().equals(methodName) && m.getParameterCount() == 0) {
//                 targetMethod = m;
//                 break;
//             }
//         }
//         if (targetMethod == null) {
//             throw new IllegalArgumentException("No zero‑argument method named '" + methodName + "' found in " + declaringClass.getName());
//         }
//         // Ensure we can invoke private methods as well.
//         targetMethod.setAccessible(true);
//         return new Accessor(field, targetMethod, true, uniqueName);
//     }

    /**
     * Indicates whether this accessor was created for a method ({@code true})
     * or for a field ({@code false}).
     *
     * @return {@code true} if this accessor represents a method, otherwise {@code false}
     */
    public boolean isMethod() {
        return isMethod;
    }

    public Field getField() {
        return field;
    }

    public Method getMethod() {
        return method;
    }

    public String getUniqueName() {
        return uniqueName;
    }

//     @Test
//     void isMethod_ShouldReturnFalse_ForFieldAccessor() {
//         // given: an Accessor created for a field
//         Accessor fieldAccessor = Accessor.createFieldAccessor(sampleField, "value_unique");
//         // then: isMethod() must be false
//         assertFalse(fieldAccessor.isMethod(), "Accessor created from a field should report isMethod() == false");
//     }

//     @Test
//     void isMethod_ShouldReturnTrue_ForMethodAccessor() {
//         // given: an Accessor created for a method (getter) using the same field as the property holder
//         Accessor methodAccessor = Accessor.createMethodAccessor(sampleField, "getValue", "value_unique_method");
//         // then: isMethod() must be true
//         assertTrue(methodAccessor.isMethod(), "Accessor created from a method should report isMethod() == true");
//     }

//     @ParameterizedTest(name = "{index} => uniqueName=''{1}'', expected={2}")
//     @MethodSource("fieldAccessorProvider")
//     void isMethod_ShouldReturnFalse_ForFieldAccessors(Field field, String uniqueName, boolean expected) {
//         // given: an Accessor created for a field (regular, static or final)
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         // then: isMethod() must be false (and stay consistent on multiple calls)
//         assertEquals(expected, accessor.isMethod(), "Accessor created from a field should report isMethod() == false");
//         // call a second time to ensure idempotence
//         assertEquals(expected, accessor.isMethod(), "Repeated calls to isMethod() must return the same result");
//     }

//     @ParameterizedTest(name = "{index} => method=''{1}'', uniqueName=''{2}'', expected={3}")
//     @MethodSource("methodAccessorProvider")
//     void isMethod_ShouldReturnTrue_ForMethodAccessors(Field field, String methodName, String uniqueName, boolean expected) {
//         // given: an Accessor created for a method (public, private, static, overloaded)
//         Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueName);
//         // then: isMethod() must be true (and stay consistent on multiple calls)
//         assertEquals(expected, accessor.isMethod(), "Accessor created from a method should report isMethod() == true");
//         // second invocation to verify stability
//         assertEquals(expected, accessor.isMethod(), "Repeated calls to isMethod() must return the same result");
//     }

//     @Test
//     void createFieldAccessor_ShouldThrow_WhenFieldIsNull() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Accessor.createFieldAccessor(null, "nullFieldAccessor"), "Passing a null Field to createFieldAccessor() must throw IllegalArgumentException");
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void createMethodAccessor_ShouldThrow_WhenMethodNameIsNull() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(sampleField, null, "nullMethodAccessor"), "Passing a null methodName to createMethodAccessor() must throw IllegalArgumentException");
//         assertNotNull(ex.getMessage());
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Accessor))
//             return false;
//         Accessor accessor = (Accessor) o;
//         return isMethod == accessor.isMethod && Objects.equals(field, accessor.field) && Objects.equals(method, accessor.method) && Objects.equals(uniqueName, accessor.uniqueName);
//     }

    @Override
    public int hashCode() {
        return Objects.hash(field, method, isMethod, uniqueName);
    }

    @Override
    public String toString() {
        return "Accessor{" + "field=" + (field != null ? field.getName() : "null") + ", method=" + (method != null ? method.getName() : "null") + ", isMethod=" + isMethod + ", uniqueName='" + uniqueName + '\'' + '}';
    }
}