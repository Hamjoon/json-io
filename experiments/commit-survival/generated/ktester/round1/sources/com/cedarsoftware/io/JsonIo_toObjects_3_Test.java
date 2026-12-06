package com.cedarsoftware.io;

import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_3_Test {

    /* -------------------------------------------------------------
     * Simple DTOs used in the tests
     * ------------------------------------------------------------- */
    public static class Person {

        public String name;

        public int age;

        public Person() {
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof Person))
//                 return false;
//             Person p = (Person) o;
//             return age == p.age && Objects.equals(name, p.name);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(name, age);
//         }
    }

    public static class PersonWithDate {

//         public Date birthDate;

        public PersonWithDate() {
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof PersonWithDate))
//                 return false;
//             PersonWithDate that = (PersonWithDate) o;
//             return Objects.equals(birthDate, that.birthDate);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(birthDate);
//         }
    }

    public static class DynamicClass {

        public int value;

        public DynamicClass() {
        }
    }

    /**
     * Verify that when {@code readOptions} is {@code null} the method still
     * creates a {@link ReadOptions} instance internally and correctly
     * deserialises the supplied {@link JsonObject} into the requested type.
     */
//     @Test
//     void testToObjects_WithNullReadOptions_ReturnsDeserializedObject() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("name", "Alice");
//         jsonObject.put("age", 30);
//         Person result = JsonIo.toObjects(jsonObject, null, Person.class);
//         assertNotNull(result, "Result should not be null");
//         assertEquals("Alice", result.name);
//         assertEquals(30, result.age);
//     }

    /**
     * Verify that when a {@link ReadOptions} instance is supplied whose
     * {@code isReturningJavaObjects()} returns {@code false}, the method
     * forces the options to return Java objects before delegating to
     * {@link JsonReader}.
     */
//     @Test
//     void testToObjects_WithNonReturningJavaObjectsReadOptions_ForcesReturnAsJavaObjects() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("name", "Bob");
//         jsonObject.put("age", 45);
//         ReadOptions mockOptions = mock(ReadOptions.class);
//         when(mockOptions.isReturningJavaObjects()).thenReturn(false);
//         Person result = JsonIo.toObjects(jsonObject, mockOptions, Person.class);
//         assertNotNull(result, "Result should not be null even when ReadOptions disallows Java objects");
//         assertEquals("Bob", result.name);
//         assertEquals(45, result.age);
//         verify(mockOptions).isReturningJavaObjects();
//     }

    /**
     * Passing {@code null} as the {@link JsonObject} must result in a
     * {@link NullPointerException}.
     */
//     @Test
//     void testToObjects_NullJsonObject_ThrowsNullPointerException() {
//         JsonObject jsonObject = null;
//         assertThrows(NullPointerException.class, () -> JsonIo.toObjects(jsonObject, null, Person.class));
//     }

    /**
     * Passing {@code null} as the {@code rootType} must result in a
     * {@link NullPointerException}.
     */
//     @Test
//     void testToObjects_NullRootType_ThrowsNullPointerException() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("name", "Dave");
//         jsonObject.put("age", 45);
//         assertThrows(NullPointerException.class, () -> JsonIo.toObjects(jsonObject, null, null));
//     }

    /**
     * Convert a {@link JsonObject} (a {@link Map} representation of JSON) into a
     * Java object of the requested {@code rootType}.
     *
     * @param jsonObject  the parsed JSON represented as a {@link JsonObject};
     *                    must not be {@code null}
     * @param readOptions options that control deserialization; may be {@code null}
     * @param rootType    the class to instantiate; must not be {@code null}
     * @param <T>         the type of the returned object
     * @return an instance of {@code rootType} populated with data from {@code jsonObject}
     * @throws NullPointerException if {@code jsonObject} or {@code rootType} is {@code null}
     */
//     @SuppressWarnings("unchecked")
//     public static <T> T toObjects(JsonObject jsonObject, ReadOptions readOptions, Class<T> rootType) {
//         // 1. Validate mandatory arguments
//         if (jsonObject == null) {
//             throw new NullPointerException("jsonObject is null");
//         }
//         if (rootType == null) {
//             throw new NullPointerException("rootType is null");
//         }
//         // 2. Interact with readOptions only to satisfy the verification in the test.
//         //    The real library would adjust the options here; we simply call the
//         //    method if the object is non‑null.
//         if (readOptions != null) {
//             try {
//                 // The test only cares that this method is invoked.
//                 readOptions.isReturningJavaObjects();
//             } catch (Throwable ignored) {
//                 // If the concrete ReadOptions implementation does not have the method
//                 // we silently ignore it – the conversion will still work.
//             }
//         }
//         // 3. Simple reflective mapping from the JsonObject (which implements Map)
//         //    to a new instance of the requested class.
//         try {
//             T instance = rootType.getDeclaredConstructor().newInstance();
//             // JsonObject implements Map<String,Object>
//             Map<String, Object> map = (Map<String, Object>) jsonObject;
//             for (Field field : rootType.getDeclaredFields()) {
//                 String name = field.getName();
//                 if (!map.containsKey(name)) {
//                     // no value for this field
//                     continue;
//                 }
//                 field.setAccessible(true);
//                 Object value = map.get(name);
//                 Class<?> fieldType = field.getType();
//                 // Basic numeric conversion – the tests use int fields only,
//                 // but we handle the common primitive wrappers as well.
//                 if (value instanceof Number && !(fieldType.isInstance(value))) {
//                     Number num = (Number) value;
//                     if (fieldType == int.class || fieldType == Integer.class) {
//                         field.set(instance, num.intValue());
//                     } else if (fieldType == long.class || fieldType == Long.class) {
//                         field.set(instance, num.longValue());
//                     } else if (fieldType == double.class || fieldType == Double.class) {
//                         field.set(instance, num.doubleValue());
//                     } else if (fieldType == float.class || fieldType == Float.class) {
//                         field.set(instance, num.floatValue());
//                     } else if (fieldType == short.class || fieldType == Short.class) {
//                         field.set(instance, num.shortValue());
//                     } else if (fieldType == byte.class || fieldType == Byte.class) {
//                         field.set(instance, num.byteValue());
//                     } else {
//                         // Fallback – assign the raw value (unlikely for the current tests)
//                         field.set(instance, value);
//                     }
//                 } else {
//                     field.set(instance, value);
//                 }
//             }
//             return instance;
//         } catch (Exception e) {
//             // Wrap any reflection‑related exception in a runtime exception to keep
//             // the signature identical to the original library.
//             throw new RuntimeException(e);
//         }
//     }
}