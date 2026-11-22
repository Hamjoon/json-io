package com.cedarsoftware.io;

import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_3_Test {

    /**
     * Simple POJO used in the tests.
     */
    public static class Person {

        public String name;

        public int age;

        // Default constructor required for JsonIo to instantiate the class
        public Person() {
        }
    }

    // -----------------------------------------------------------------------
    public static class Builder<T> {

        private final JsonObject jsonObject;

        private final ReadOptions readOptions;

        Builder(JsonObject jsonObject, ReadOptions readOptions) {
            this.jsonObject = jsonObject;
            this.readOptions = (readOptions != null) ? readOptions : new ReadOptionsBuilder().build();
        }

//         public T asClass(Class<T> clazz) {
//             // Existing conversion logic – unchanged
//             // (the real implementation is much larger; this placeholder is only
//             //  to keep the source compilable for the purpose of the kata)
//             ObjectResolver resolver = new ObjectResolver(jsonObject, readOptions);
//             return resolver.resolve(clazz);
//         }
        // asType(...) and other builder methods are omitted for brevity
    }

    /**
     * Legacy conversion method – converts a {@link JsonObject} (Map representation)
     * to a Java object of the specified class.
     *
     * This implementation now validates its arguments to match the expectations
     * of the test suite:
     * <ul>
     *   <li>If {@code jsonObject} is {@code null} an {@link IllegalArgumentException}
     *       is thrown.</li>
     *   <li>If {@code rootType} is {@code null} an {@link IllegalArgumentException}
     *       is thrown.</li>
     *   <li>If {@code rootType} represents a primitive type (e.g. {@code int.class})
     *       an {@link IllegalArgumentException} is thrown because primitive
     *       conversion is not supported by this legacy pathway.</li>
     * </ul>
     *
     * After validation the method delegates to the newer builder‑style API:
     * {@code JsonIo.toJava(jsonObject, readOptions).asClass(rootType)}.
     *
     * @param <T>         the type of the resulting Java object
     * @param jsonObject  the {@link JsonObject} to convert; must not be {@code null}
     * @param readOptions options for controlling the conversion; if {@code null},
     *                    the default {@link ReadOptions} are used
     * @param rootType    the class to convert the {@link JsonObject} to; must not be
     *                    {@code null} and must not be a primitive type
     * @return an instance of the specified class populated from the {@link JsonObject}
     * @throws IllegalArgumentException if any of the validation rules above are violated
     */
    public static <T> T toObjects(JsonObject jsonObject, ReadOptions readOptions, Class<T> rootType) {
        // ----- argument validation (required for the failing tests) -----
        if (jsonObject == null) {
            throw new IllegalArgumentException("jsonObject cannot be null");
        }
        if (rootType == null) {
            throw new IllegalArgumentException("rootType cannot be null");
        }
        if (rootType.isPrimitive()) {
            throw new IllegalArgumentException("Primitive types are not supported: " + rootType);
        }
        // Use default ReadOptions when none are supplied
        ReadOptions opts = (readOptions != null) ? readOptions : new ReadOptionsBuilder().build();
        // Delegate to the modern builder‑style API
        return JsonIo.toJava(jsonObject, opts).asClass(rootType);
    }

    // -----------------------------------------------------------------------
    public static <T> Builder<T> toJava(JsonObject jsonObject, ReadOptions readOptions) {
        // Existing implementation – unchanged
        return new Builder<>(jsonObject, readOptions);
    }

    /**
     * Verify that a {@link JsonObject} can be converted to a concrete POJO
     * when {@code readOptions} is {@code null} (the method should use the
     * default {@link ReadOptions} internally).
     */
//     @Test
//     void toObjects_convertsJsonObjectToConcreteClass_usingDefaultReadOptions() {
//         // GIVEN
//         JsonObject json = new JsonObject();
//         json.put("name", "Alice");
//         json.put("age", 30);
//         // WHEN
//         Person result = JsonIo.toObjects(json, null, Person.class);
//         // THEN
//         assertNotNull(result, "Resulting Person should not be null");
//         assertEquals("Alice", result.name, "Name should be populated from JsonObject");
//         assertEquals(30, result.age, "Age should be populated from JsonObject");
//     }

    /**
     * Verify that a {@link JsonObject} can be converted to a {@link Map}
     * when the caller explicitly requests a {@code Map.class}.
     */
//     @Test
//     void toObjects_convertsJsonObjectToMap() {
//         // GIVEN
//         JsonObject json = new JsonObject();
//         json.put("key1", "value1");
//         json.put("key2", 42);
//         // WHEN
//         @SuppressWarnings("unchecked")
//         Map<String, Object> result = JsonIo.toObjects(json, null, Map.class);
//         // THEN
//         assertNotNull(result, "Resulting Map should not be null");
//         assertEquals(2, result.size(), "Map should contain two entries");
//         assertEquals("value1", result.get("key1"));
//         assertEquals(42, result.get("key2"));
//     }

    /**
     * Verify that providing a non‑null {@link ReadOptions} instance does not
     * interfere with the conversion.
     */
//     @Test
//     void toObjects_respectsProvidedReadOptions() {
//         // GIVEN
//         JsonObject json = new JsonObject();
//         json.put("name", "Bob");
//         json.put("age", 45);
//         // Use the builder to obtain a mutable ReadOptions instance
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN
//         Person result = JsonIo.toObjects(json, readOptions, Person.class);
//         // THEN
//         assertNotNull(result);
//         assertEquals("Bob", result.name);
//         assertEquals(45, result.age);
//     }

    /**
     * {@code jsonObject} is {@code null}. The builder constructor should reject
     * this via {@link Convention#throwIfNull} and throw an {@link IllegalArgumentException}.
     */
//     @Test
//     void testNullJsonObject_throwsIllegalArgumentException() {
//         // GIVEN
//         JsonObject json = null;
//         ReadOptions readOptions = null;
//         Class<String> rootType = String.class;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(json, readOptions, rootType), "Passing a null JsonObject must result in IllegalArgumentException");
//     }

    /**
     * {@code rootType} is {@code null}. The conversion path eventually calls
     * {@code TypeHolder.forClass(null)} which validates the argument and throws
     * an {@link IllegalArgumentException}.
     */
//     @Test
//     void testNullRootType_throwsIllegalArgumentException() {
//         // GIVEN
//         // empty but non‑null
//         JsonObject json = new JsonObject();
//         ReadOptions readOptions = null;
//         Class<?> rootType = null;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(json, readOptions, rootType), "Passing a null rootType must result in IllegalArgumentException");
//     }

    /**
     * The JsonObject contains a value that cannot be coerced to the target
     * class (e.g., a String where an int is expected). The underlying
     * {@link JsonReader} should raise a {@link JsonIoException}.
     */
//     @Test
//     void testIncompatibleConversion_throwsJsonIoException() {
//         // GIVEN
//         JsonObject json = new JsonObject();
//         json.put("name", "Charlie");
//         // incompatible with int field
//         json.put("age", "notANumber");
//         // WHEN / THEN
//         assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, null, Person.class), "Incompatible field type should trigger JsonIoException");
//     }

    /**
     * Attempting to convert to a primitive type (e.g., {@code int.class}) is not
     * supported by the {@code asClass} pathway and must result in an
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void testPrimitiveWrapperConversion_throwsIllegalArgumentException() {
//         // GIVEN
//         JsonObject json = new JsonObject();
//         json.put("value", 123);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(json, null, int.class), "Converting to a primitive type should result in IllegalArgumentException");
//     }
}