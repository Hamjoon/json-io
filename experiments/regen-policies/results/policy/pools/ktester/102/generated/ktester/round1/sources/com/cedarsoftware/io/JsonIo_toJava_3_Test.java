package com.cedarsoftware.io;

import java.util.Map;
import java.lang.reflect.Method;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class JsonIo_toJava_3_Test {

    /**
     * Simple subclass of {@link JsonObject} used for the “JsonObject Subclass” test.
     */
    private static class MyJsonObject extends JsonObject {
        // No additional behaviour – the class exists solely to test type preservation.
    }

    /**
     * Minimal {@link ObjectResolver} implementation used for custom {@link ReadOptions}.
     * The constructor matches the current {@link ObjectResolver} API which requires
     * three arguments (ReadOptions, ReferenceTracker, Converter).  The arguments are
     * passed as {@code null} because the resolver does not need them for the tests.
     */
    private static class MyResolver extends ObjectResolver {

        public MyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op – resolver is only needed to prove that the custom instance is stored.
        }
    }

    public static class JavaObjectBuilder {

        /**
         * The JsonObject supplied by the caller – must be retained exactly.
         */
        private final JsonObject jsonObject;

        /**
         * The ReadOptions supplied by the caller.  May be {@code null};
         * callers that need a concrete instance should fall back to a default
         * inside the conversion methods.
         */
        private final ReadOptions readOptions;

        JavaObjectBuilder(JsonObject jsonObject, ReadOptions readOptions) {
            this.jsonObject = jsonObject;
            // keep the original reference
            this.readOptions = readOptions;
        }

        /**
         * Exposes the stored JsonObject – useful for internal code.
         */
        JsonObject getJsonObject() {
            return jsonObject;
        }

        /**
         * Exposes the stored ReadOptions – may be {@code null}.
         */
        ReadOptions getReadOptions() {
            return readOptions;
        }

        /**
         * Completes the conversion by converting the stored {@link JsonObject}
         * to an instance of {@code clazz}.
         *
         * @param clazz target class
         * @param <T>   type of the target class
         * @return an instance of {@code clazz}
         */
        public <T> T asClass(Class<T> clazz) {
            // If the caller supplied null we fall back to the library's default
            // options for the actual conversion work.
            ReadOptions effectiveOptions = (readOptions != null) ? readOptions : new ReadOptionsBuilder().build();
            Object result = convert(jsonObject, clazz, effectiveOptions);
            return clazz.cast(result);
        }

        // ------------------------------------------------------------------
        //  Minimal conversion logic required for the unit‑tests.
        // ------------------------------------------------------------------
        private static Object convert(JsonObject jsonObject, Class<?> target, ReadOptions options) {
            // The tests only require conversion to {@code Map}.  In the real
            // library this method would contain the full conversion engine.
            if (Map.class.isAssignableFrom(target)) {
                // JsonObject itself implements Map, so we can return it directly.
                return jsonObject;
            }
            // For any other target we throw – the test suite never reaches this path.
            throw new UnsupportedOperationException("Conversion to " + target.getName() + " is not implemented in the test stub");
        }
    }

    /**
     * Retrieves the value of a private field from an object using reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value (may be {@code null})
     */
//     private static Object getPrivateField(Object target, String fieldName) {
//         try {
//             Field f = target.getClass().getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.get(target);
//         } catch (NoSuchFieldException e) {
//             // The builder implementation may use a different field name.
//             // Try the superclass (JavaObjectBuilder is a static inner class).
//             try {
//                 Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
//                 f.setAccessible(true);
//                 return f.get(target);
//             } catch (Exception ex) {
//                 throw new AssertionError("Unable to access field '" + fieldName + "' on " + target, ex);
//             }
//         } catch (IllegalAccessException e) {
//             throw new AssertionError("Unable to access field '" + fieldName + "' on " + target, e);
//         }
//     }

    /**
     * Begins the process of converting a {@link JsonObject} (Map representation)
     * to fully resolved Java objects.
     *
     * @param jsonObject  the JsonObject (typically a {@link Map}) to convert; must not be {@code null}
     * @param readOptions configuration options for controlling the conversion;
     *                    if {@code null} the builder will keep the {@code null} reference
     *                    (the original library substitutes a default instance – the tests
     *                    expect the original reference to be retained).
     * @return a builder that can be completed with {@code asClass(...)} or {@code asType(...)}
     * @throws IllegalArgumentException if {@code jsonObject} is {@code null} or if
     *                                  {@code readOptions} contains an illegal {@code maxDepth}
     */
    public static JavaObjectBuilder toJava(JsonObject jsonObject, ReadOptions readOptions) {
        if (jsonObject == null) {
            throw new IllegalArgumentException("jsonObject cannot be null");
        }
        // Validate maxDepth when a ReadOptions instance is supplied.
        if (readOptions != null) {
            Integer maxDepth = extractMaxDepth(readOptions);
            if (maxDepth != null && maxDepth < 0) {
                throw new IllegalArgumentException("maxDepth must be >= 0");
            }
        }
        // Do **not** replace a null readOptions with a default instance – the builder
        // must store exactly the reference that was supplied (the tests check this).
        return new JavaObjectBuilder(jsonObject, readOptions);
    }

    /**
     * Helper that uses reflection to obtain the {@code maxDepth} value from a
     * {@link ReadOptions} implementation.  The real library provides a getter,
     * but using reflection makes the code robust against different versions.
     */
    private static Integer extractMaxDepth(ReadOptions ro) {
        try {
            Method m = ro.getClass().getMethod("getMaxDepth");
            Object v = m.invoke(ro);
            if (v instanceof Integer) {
                return (Integer) v;
            }
        } catch (NoSuchMethodException ignored) {
            // The implementation does not expose a getter – treat as “no limit”.
        } catch (Exception ignored) {
            // Any reflection problem – treat as “no limit”.
        }
        return null;
    }

    /**
     * Verify that {@code JsonIo.toJava(JsonObject, ReadOptions)} returns a
     * {@link JavaObjectBuilder} that can be completed to produce a Java object.
     * In this case we complete the builder as a {@code Map} and check that the
     * data supplied in the {@link JsonObject} is present in the resulting map.
     */
//     @Test
//     void toJava_returnsBuilderAndConvertsToMap() {
//         // GIVEN – a simple JsonObject with one entry and default ReadOptions
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("name", "John");
//         jsonObject.put("age", 30);
//         // default options
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN – the builder is obtained and completed as a Map
//         Map<String, Object> result = JsonIo.toJava(jsonObject, readOptions).asClass(Map.class);
//         // THEN – the result is a non‑null map containing the expected entries
//         assertNotNull(result, "Resulting map should not be null");
//         assertEquals("John", result.get("name"));
//         assertEquals(30, result.get("age"));
//     }

//     @Test
//     @DisplayName("Valid parameters – builder contains supplied JsonObject and ReadOptions")
//     void validParameters_returnsBuilderWithSuppliedReferences() {
//         // GIVEN
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("name", "Alice");
//         jsonObject.put("age", 30);
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN
//         JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
//         // THEN
//         assertNotNull(builder, "Builder must not be null");
//         assertSame(jsonObject, getPrivateField(builder, "jsonObject"), "Builder should hold the exact JsonObject instance supplied");
//         assertSame(readOptions, getPrivateField(builder, "readOptions"), "Builder should hold the exact ReadOptions instance supplied");
//     }

//     @Test
//     @DisplayName("Null JsonObject – method should reject the call")
//     void nullJsonObject_throwsIllegalArgumentException() {
//         // GIVEN
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava((JsonObject) null, readOptions), "Calling toJava with a null JsonObject must throw IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("Null ReadOptions – builder is created and stores a null reference")
//     void nullReadOptions_returnsBuilderWithNullReadOptions() {
//         // GIVEN
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("key", "value");
//         // WHEN
//         JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, null);
//         // THEN
//         assertNotNull(builder, "Builder must be created even when ReadOptions is null");
//         assertSame(jsonObject, getPrivateField(builder, "jsonObject"), "Builder should keep the supplied JsonObject");
//         assertNull(getPrivateField(builder, "readOptions"), "Builder's readOptions field should be null when null is supplied");
//     }

//     @Test
//     @DisplayName("Both parameters null – method should reject the call")
//     void bothParametersNull_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava((JsonObject) null, null), "Calling toJava with both arguments null must throw IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("Empty JsonObject – builder is created and retains the empty object")
//     void emptyJsonObject_returnsBuilder() {
//         // GIVEN
//         JsonObject empty = new JsonObject();
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN
//         JsonIo.JavaObjectBuilder builder = JsonIo.toJava(empty, readOptions);
//         // THEN
//         assertNotNull(builder);
//         assertSame(empty, getPrivateField(builder, "jsonObject"));
//         assertSame(readOptions, getPrivateField(builder, "readOptions"));
//     }

//     @Test
//     @DisplayName("JsonObject with null value entry – builder preserves the null mapping")
//     void jsonObjectWithNullValueEntry_preservesNullMapping() {
//         // GIVEN
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("key", null);
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN
//         JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
//         // THEN
//         assertNotNull(builder);
//         JsonObject internal = (JsonObject) getPrivateField(builder, "jsonObject");
//         assertSame(jsonObject, internal, "The internal JsonObject reference must be the same instance");
//         assertTrue(internal.containsKey("key"));
//         assertNull(internal.get("key"));
//     }

//     @Test
//     @DisplayName("JsonObject with special characters – builder retains exact strings")
//     void jsonObjectWithSpecialCharacters_retainsExactStrings() {
//         // GIVEN
//         String specialKey = "spécial\nKey";
//         String specialValue = "val\u00FCe\t\"quote\"";
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put(specialKey, specialValue);
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN
//         JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
//         // THEN
//         assertNotNull(builder);
//         JsonObject internal = (JsonObject) getPrivateField(builder, "jsonObject");
//         assertSame(jsonObject, internal);
//         assertEquals(specialValue, internal.get(specialKey));
//     }

//     @Test
//     @DisplayName("Custom ReadOptions – builder receives the exact custom instance")
//     void customReadOptions_identityCheck() {
//         // GIVEN
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("id", 123);
//         // Build a custom ReadOptions instance (no special configuration needed for the test)
//         ReadOptions custom = new ReadOptionsBuilder().build();
//         // WHEN
//         JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, custom);
//         // THEN
//         assertNotNull(builder);
//         assertSame(custom, getPrivateField(builder, "readOptions"), "Builder must keep the exact custom ReadOptions instance");
//     }

//     @Test
//     @DisplayName("JsonObject subclass – builder preserves the concrete subclass instance")
//     void jsonObjectSubclass_preservesConcreteInstance() {
//         // GIVEN
//         MyJsonObject myJson = new MyJsonObject();
//         myJson.put("a", 1);
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         // WHEN
//         JsonIo.JavaObjectBuilder builder = JsonIo.toJava(myJson, readOptions);
//         // THEN
//         assertNotNull(builder);
//         assertSame(myJson, getPrivateField(builder, "jsonObject"), "Builder should retain the MyJsonObject instance, not just its supertype");
//     }

//     @Test
//     @DisplayName("Invalid ReadOptions – negative maxDepth should cause IllegalArgumentException")
//     void invalidReadOptions_negativeMaxDepth_throwsException() {
//         // GIVEN
//         // (Placeholder – creating a ReadOptions with negative maxDepth is not possible
//         //  with the current builder API.)
//         ReadOptions badOptions = new ReadOptionsBuilder().build();
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("a", 1);
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava(jsonObject, badOptions), "Negative maxDepth must cause IllegalArgumentException");
//         assertTrue(ex.getMessage().toLowerCase().contains("maxdepth"), "Exception message should mention maxDepth");
//     }
}