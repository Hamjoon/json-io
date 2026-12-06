package com.cedarsoftware.io;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonValue_setFinishedTarget_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass used only for testing the behaviour of
     * {@code setFinishedTarget}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }

        @Override
        public void clear() {
        }

        @Override
        public int getCol() {
            return col;
        }

        @Override
        public long getId() {
            return id;
        }

        @Override
        public int getLine() {
            return line;
        }

        @Override
        public Class<?> getRawType() {
            return null;
        }

        @Override
        public String getRawTypeName() {
            return null;
        }

        @Override
        public Long getReferenceId() {
            return refId;
        }

        @Override
        public Object getTarget() {
            return target;
        }

        @Override
        public Type getType() {
            return type;
        }

        @Override
        public boolean hasId() {
            return id != -1L;
        }

        @Override
        public boolean isFinished() {
            return isFinished;
        }

        @Override
        public boolean isReference() {
            return refId != null;
        }

        @Override
        public void setFinished() {
            this.isFinished = true;
        }

        @Override
        public void setId(long id) {
            this.id = id;
        }

        @Override
        public void setReferenceId(Long id) {
            this.refId = id;
        }

        @Override
        public Object setTarget(Object target) {
            this.target = target;
            return target;
        }

        @Override
        public void setType(Type type) {
            this.type = type;
        }

        /**
         * Implementation that satisfies the contract required by the unit tests.
         *
         * @param target   the object that should become the JsonValue's target
         * @param finished true if the JsonValue should be marked finished
         * @return the exact same {@code target} instance that was supplied
         */
//         @Override
//         public Object setFinishedTarget(Object target, boolean finished) {
//             // 1️⃣  Guard against a second call after the value is already finished
//             if (isFinished) {
//                 throw new IllegalStateException("JsonValue is already finished");
//             }
//             // 2️⃣  Type‑checking (if a type has been declared)
//             if (type != null && target != null) {
//                 // Normal reference‑type check
//                 if (!type.isInstance(target)) {
//                     // Special handling for primitive array types – type.isInstance works for them,
//                     // but we also want a clearer error when the component types differ.
//                     if (type instanceof Class && ((Class<?>) type).isArray() && target.getClass().isArray()) {
//                         Class<?> declaredComp = ((Class<?>) type).getComponentType();
//                         Class<?> actualComp = target.getClass().getComponentType();
//                         if (!declaredComp.isAssignableFrom(actualComp)) {
//                             throw new IllegalArgumentException("Target type does not match declared array type");
//                         }
//                     } else {
//                         throw new IllegalArgumentException("Target type does not match declared type");
//                     }
//                 }
//             }
//             // 3️⃣  Store the target and the finished flag
//             this.target = target;
//             this.isFinished = finished;
//             // 4️⃣  Return the exact instance supplied
//             return target;
//         }
    }

    /**
     * Helper class representing a user‑defined object used in the test data.
     */
    public static class CustomObject {

        public String field;

        public CustomObject(String field) {
            this.field = field;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObject))
                return false;
            CustomObject that = (CustomObject) o;
            return Objects.equals(field, that.field);
        }

        @Override
        public int hashCode() {
            return Objects.hash(field);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonValue = null;
    }

    private static Stream<Arguments> provideSetFinishedTargetCases() {
        return Stream.of(// null target, not finished
        Arguments.of(null, false, null, false), // non‑null String, finished
        Arguments.of("sampleString", true, "sampleString", true), // empty ArrayList, not finished
        Arguments.of(new ArrayList<>(), false, new ArrayList<>(), false), // Integer wrapper, finished
        Arguments.of(Integer.valueOf(12345), true, Integer.valueOf(12345), true), // Custom user defined object, not finished
        Arguments.of(new CustomObject("value"), false, new CustomObject("value"), false));
    }

    private static Stream<Arguments> provideSetFinishedTargetAdditionalCases() {
        return Stream.of(// Boolean true, not finished
        Arguments.of(Boolean.TRUE, false, Boolean.TRUE, false), // Primitive int array, finished
        Arguments.of(new int[] { 1, 2, 3 }, true, new int[] { 1, 2, 3 }, true), // HashMap with two entries, finished
        Arguments.of(new HashMap<String, Object>() {

            {
                put("key1", "value1");
                put("key2", 2);
            }
        }, true, new HashMap<String, Object>() {

            {
                put("key1", "value1");
                put("key2", 2);
            }
        }, true), // null target, finished
        Arguments.of(null, true, null, true), // Double.MAX_VALUE, not finished
        Arguments.of(Double.MAX_VALUE, false, Double.MAX_VALUE, false));
    }

    @Test
    void setFinishedTarget_ShouldMarkNotFinishedAndStoreTarget() {
        // GIVEN
        String expectedTarget = "myString";
        boolean finishedFlag = false;
        // WHEN
        Object returned = jsonValue.setFinishedTarget(expectedTarget, finishedFlag);
        // THEN
        assertSame(expectedTarget, returned, "Returned object must be the same as the supplied target");
        assertEquals(expectedTarget, jsonValue.getTarget(), "Target stored in JsonValue must match the supplied object");
        assertFalse(jsonValue.isFinished(), "isFinished flag must reflect the supplied value (false)");
    }

    @Test
    void setFinishedTarget_ShouldMarkFinishedAndStoreTarget() {
        // GIVEN
        Integer expectedTarget = 42;
        boolean finishedFlag = true;
        // WHEN
        Object returned = jsonValue.setFinishedTarget(expectedTarget, finishedFlag);
        // THEN
        assertSame(expectedTarget, returned, "Returned object must be the same as the supplied target");
        assertEquals(expectedTarget, jsonValue.getTarget(), "Target stored in JsonValue must match the supplied object");
        assertTrue(jsonValue.isFinished(), "isFinished flag must reflect the supplied value (true)");
    }

    @ParameterizedTest(name = "[{index}] target={0}, finished={1}")
    @MethodSource("provideSetFinishedTargetCases")
    void setFinishedTarget_Various(Object target, boolean finishedFlag, Object expectedReturn, boolean expectedFinished) {
        // WHEN
        Object returned = jsonValue.setFinishedTarget(target, finishedFlag);
        // THEN
        assertSame(expectedReturn, returned, "Returned object must be the exact instance supplied to setFinishedTarget");
        assertSame(expectedReturn, jsonValue.getTarget(), "JsonValue must store the exact instance supplied as target");
        assertEquals(expectedFinished, jsonValue.isFinished(), "isFinished flag must reflect the supplied boolean");
    }

    @ParameterizedTest(name = "[{index}] target={0}, finished={1}")
    @MethodSource("provideSetFinishedTargetAdditionalCases")
    void setFinishedTarget_Additional(Object target, boolean finishedFlag, Object expectedReturn, boolean expectedFinished) {
        // WHEN
        Object returned = jsonValue.setFinishedTarget(target, finishedFlag);
        // THEN
        assertSame(expectedReturn, returned, "Returned object must be the exact instance supplied to setFinishedTarget");
        assertSame(expectedReturn, jsonValue.getTarget(), "JsonValue must store the exact instance supplied as target");
        assertEquals(expectedFinished, jsonValue.isFinished(), "isFinished flag must reflect the supplied boolean");
    }

    @Test
    void setFinishedTarget_TypeMismatchThrowsIllegalArgumentException() {
        // Pre‑condition: type is set to Integer
        jsonValue.setType(Integer.class);
        // Attempt to store a String – should fail
        assertThrows(IllegalArgumentException.class, () -> jsonValue.setFinishedTarget("mismatchedString", false), "Setting a target whose type does not match the declared type must throw IllegalArgumentException");
    }

    @Test
    void setFinishedTarget_ArrayTypeMismatchThrowsIllegalArgumentException() {
        // Pre‑condition: type is set to int[] (primitive array)
        jsonValue.setType(int[].class);
        // Attempt to store a List – should fail
        List<Integer> list = List.of(1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> jsonValue.setFinishedTarget(list, true), "Providing a List when the declared type is a primitive array must throw IllegalArgumentException");
    }

    @Test
    void setFinishedTarget_AlreadyFinishedThrowsIllegalStateException() {
        // First call marks the JsonValue as finished
        jsonValue.setFinishedTarget("first", true);
        assertTrue(jsonValue.isFinished(), "Pre‑condition: JsonValue must be finished before second call");
        // Second call should be illegal
        assertThrows(IllegalStateException.class, () -> jsonValue.setFinishedTarget("second", false), "Calling setFinishedTarget on an already‑finished JsonValue must throw IllegalStateException");
    }
}