package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonObject_isMap_Test {

    /**
     * Subclass that lets us control the behaviour of {@code getRawType()}.
     * This is used to simulate a {@code null} return value and an exception
     * thrown from that method.
     */
    private static class JsonObjectWithControlledRawType extends JsonObject {

        private final Class<?> rawTypeToReturn;

        private final RuntimeException exceptionToThrow;

        JsonObjectWithControlledRawType(Class<?> rawTypeToReturn, RuntimeException exceptionToThrow) {
            this.rawTypeToReturn = rawTypeToReturn;
            this.exceptionToThrow = exceptionToThrow;
        }

        /**
         * Overrides {@link JsonValue#getRawType()}.
         * The method must be {@code public} because the original declaration in
         * {@code JsonValue} is public; using a weaker visibility causes a compile‑time error.
         */
        @Override
        public Class<?> getRawType() {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return rawTypeToReturn;
        }
    }

    /**
     * Provides a stream of arguments for {@link #isMap_behaviourTests}.
     * Each argument consists of:
     * <ul>
     *   <li>a description (used only for readability)</li>
     *   <li>the object to store as the internal {@code target}</li>
     *   <li>a {@code Class<?>} to be used as the declared Java type (may be {@code null})</li>
     *   <li>the expected result of {@code isMap()}</li>
     * </ul>
     */
    private static Stream<Arguments> isMapArguments() {
        return Stream.of(// 1. target is a Map, type is null → true (first OR clause)
        Arguments.of("target=HashMap, type=null → true", new HashMap<>(), null, true), // 2. target is NOT a Map, type is null → false
        Arguments.of("target=ArrayList, type=null → false", new ArrayList<>(), null, false), // 3. target is null, declared type is Map.class → true (second clause)
        Arguments.of("target=null, type=Map.class → true", null, Map.class, true), // 4. target is null, declared type is HashMap.class → true (subclass of Map)
        Arguments.of("target=null, type=HashMap.class → true", null, HashMap.class, true), // 5. target is null, declared type is String.class → false
        Arguments.of("target=null, type=String.class → false", null, String.class, false), // 6. target is a Map, declared type is unrelated (Integer) → true (short‑circuit)
        Arguments.of("target=LinkedHashMap, type=Integer.class → true", new LinkedHashMap<>(), Integer.class, true));
    }

    /**
     * When the internal {@code target} object is a {@link Map},
     * {@code isMap()} must return {@code true}.
     */
    @Test
    void isMap_returnsTrueWhenTargetIsMap() {
        JsonObject jsonObject = new JsonObject();
        // set the underlying value to a Map instance
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        jsonObject.setValue(map);
        assertTrue(jsonObject.isMap(), "isMap() should be true when the underlying target is a Map");
    }

    /**
     * When the underlying {@code target} is *not* a {@link Map} but the
     * declared Java type is assignable to {@link Map}, {@code isMap()}
     * must still return {@code true}.
     */
    @Test
    void isMap_returnsTrueWhenDeclaredTypeIsMap() {
        JsonObject jsonObject = new JsonObject();
        // target is a simple String (not a Map)
        jsonObject.setValue("not a map");
        // declare the Java type as Map – this populates the internal 'type' field
        jsonObject.setJavaType(Map.class);
        assertTrue(jsonObject.isMap(), "isMap() should be true when the declared type is a Map even if the target is not");
    }

    /**
     * When neither the target nor the declared type is a {@link Map},
     * {@code isMap()} must return {@code false}.
     */
    @Test
    void isMap_returnsFalseWhenNeitherTargetNorTypeIsMap() {
        JsonObject jsonObject = new JsonObject();
        // target is a non‑Map object
        jsonObject.setValue("plain string");
        // do NOT set a Java type that is a Map
        // (leaving the default null type is sufficient)
        assertFalse(jsonObject.isMap(), "isMap() should be false when neither target nor declared type is a Map");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isMapArguments")
    void isMap_behaviourTests(String description, Object target, Class<?> declaredType, boolean expected) {
        JsonObject jsonObject = new JsonObject();
        // Set the internal target if supplied
        if (target != null) {
            jsonObject.setValue(target);
        }
        // Set the declared Java type if supplied
        if (declaredType != null) {
            jsonObject.setJavaType(declaredType);
        }
        // Verify the contract
        assertEquals(expected, jsonObject.isMap(), () -> "isMap() returned unexpected result for case: " + description);
    }

    /**
     * When {@code getRawType()} returns {@code null}, the call
     * {@code Map.class.isAssignableFrom(null)} throws a {@link NullPointerException}.
     * The test verifies that this exception propagates out of {@code isMap()}.
     */
    @Test
    void isMap_throwsNullPointerExceptionWhenRawTypeIsNull() {
        JsonObject jsonObject = new JsonObjectWithControlledRawType(null, null);
        // Ensure the first condition (target instanceof Map) is false
        jsonObject.setValue("not a map");
        assertThrows(NullPointerException.class, jsonObject::isMap, "isMap() should throw NullPointerException when getRawType() returns null");
    }

    /**
     * When {@code getRawType()} itself throws an {@link IllegalStateException},
     * the exception should propagate unchanged.
     */
    @Test
    void isMap_propagatesIllegalStateExceptionFromGetRawType() {
        JsonObject jsonObject = new JsonObjectWithControlledRawType(null, new IllegalStateException("simulated failure"));
        // Ensure the first condition (target instanceof Map) is false
        jsonObject.setValue("not a map");
        IllegalStateException thrown = assertThrows(IllegalStateException.class, jsonObject::isMap, "isMap() should propagate IllegalStateException thrown by getRawType()");
        assertEquals("simulated failure", thrown.getMessage(), "Exception message should be preserved");
    }
}
