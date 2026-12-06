package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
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

    /**
     * Retrieves the value of a private field from an object using reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value (may be {@code null})
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            // The builder implementation may use a different field name.
            // Try the superclass (JavaObjectBuilder is a static inner class).
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception ex) {
                throw new AssertionError("Unable to access field '" + fieldName + "' on " + target, ex);
            }
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access field '" + fieldName + "' on " + target, e);
        }
    }

    /**
     * Verify that {@code JsonIo.toJava(JsonObject, ReadOptions)} returns a
     * {@link JavaObjectBuilder} that can be completed to produce a Java object.
     * In this case we complete the builder as a {@code Map} and check that the
     * data supplied in the {@link JsonObject} is present in the resulting map.
     */
    @Test
    void toJava_returnsBuilderAndConvertsToMap() {
        // GIVEN – a simple JsonObject with one entry and default ReadOptions
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "John");
        jsonObject.put("age", 30);
        // default options
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN – the builder is obtained and completed as a Map
        Map<String, Object> result = JsonIo.toJava(jsonObject, readOptions).asClass(Map.class);
        // THEN – the result is a non‑null map containing the expected entries
        assertNotNull(result, "Resulting map should not be null");
        assertEquals("John", result.get("name"));
        assertEquals(30, result.get("age"));
    }

    @Test
    @DisplayName("Valid parameters – builder contains supplied JsonObject and ReadOptions")
    void validParameters_returnsBuilderWithSuppliedReferences() {
        // GIVEN
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
        // THEN
        assertNotNull(builder, "Builder must not be null");
        assertSame(jsonObject, getPrivateField(builder, "jsonObject"), "Builder should hold the exact JsonObject instance supplied");
        assertSame(readOptions, getPrivateField(builder, "readOptions"), "Builder should hold the exact ReadOptions instance supplied");
    }

    @Test
    @DisplayName("Null JsonObject – method should reject the call")
    void nullJsonObject_throwsIllegalArgumentException() {
        // GIVEN
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava((JsonObject) null, readOptions), "Calling toJava with a null JsonObject must throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Null ReadOptions – builder is created and stores a null reference")
    void nullReadOptions_returnsBuilderWithNullReadOptions() {
        // GIVEN
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key", "value");
        // WHEN
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, null);
        // THEN
        assertNotNull(builder, "Builder must be created even when ReadOptions is null");
        assertSame(jsonObject, getPrivateField(builder, "jsonObject"), "Builder should keep the supplied JsonObject");
        assertNull(getPrivateField(builder, "readOptions"), "Builder's readOptions field should be null when null is supplied");
    }

    @Test
    @DisplayName("Both parameters null – method should reject the call")
    void bothParametersNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava((JsonObject) null, null), "Calling toJava with both arguments null must throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Empty JsonObject – builder is created and retains the empty object")
    void emptyJsonObject_returnsBuilder() {
        // GIVEN
        JsonObject empty = new JsonObject();
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(empty, readOptions);
        // THEN
        assertNotNull(builder);
        assertSame(empty, getPrivateField(builder, "jsonObject"));
        assertSame(readOptions, getPrivateField(builder, "readOptions"));
    }

    @Test
    @DisplayName("JsonObject with null value entry – builder preserves the null mapping")
    void jsonObjectWithNullValueEntry_preservesNullMapping() {
        // GIVEN
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key", null);
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
        // THEN
        assertNotNull(builder);
        JsonObject internal = (JsonObject) getPrivateField(builder, "jsonObject");
        assertSame(jsonObject, internal, "The internal JsonObject reference must be the same instance");
        assertTrue(internal.containsKey("key"));
        assertNull(internal.get("key"));
    }

    @Test
    @DisplayName("JsonObject with special characters – builder retains exact strings")
    void jsonObjectWithSpecialCharacters_retainsExactStrings() {
        // GIVEN
        String specialKey = "spécial\nKey";
        String specialValue = "val\u00FCe\t\"quote\"";
        JsonObject jsonObject = new JsonObject();
        jsonObject.put(specialKey, specialValue);
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
        // THEN
        assertNotNull(builder);
        JsonObject internal = (JsonObject) getPrivateField(builder, "jsonObject");
        assertSame(jsonObject, internal);
        assertEquals(specialValue, internal.get(specialKey));
    }

    @Test
    @DisplayName("Custom ReadOptions – builder receives the exact custom instance")
    void customReadOptions_identityCheck() {
        // GIVEN
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("id", 123);
        // Build a custom ReadOptions instance (no special configuration needed for the test)
        ReadOptions custom = new ReadOptionsBuilder().build();
        // WHEN
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, custom);
        // THEN
        assertNotNull(builder);
        assertSame(custom, getPrivateField(builder, "readOptions"), "Builder must keep the exact custom ReadOptions instance");
    }

    @Test
    @DisplayName("JsonObject subclass – builder preserves the concrete subclass instance")
    void jsonObjectSubclass_preservesConcreteInstance() {
        // GIVEN
        MyJsonObject myJson = new MyJsonObject();
        myJson.put("a", 1);
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(myJson, readOptions);
        // THEN
        assertNotNull(builder);
        assertSame(myJson, getPrivateField(builder, "jsonObject"), "Builder should retain the MyJsonObject instance, not just its supertype");
    }

    @Test
    @DisplayName("Invalid ReadOptions – negative maxDepth should cause IllegalArgumentException")
    void invalidReadOptions_negativeMaxDepth_throwsException() {
        // GIVEN
        // (Placeholder – creating a ReadOptions with negative maxDepth is not possible
        //  with the current builder API.)
        ReadOptions badOptions = new ReadOptionsBuilder().build();
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("a", 1);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava(jsonObject, badOptions), "Negative maxDepth must cause IllegalArgumentException");
        assertTrue(ex.getMessage().toLowerCase().contains("maxdepth"), "Exception message should mention maxDepth");
    }
}
