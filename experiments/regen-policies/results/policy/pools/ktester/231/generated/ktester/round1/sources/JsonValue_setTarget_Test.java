package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;

class JsonValue_setTarget_Test {

    private JsonValueImpl jsonValue;

    /**
     * Simple concrete subclass used for exercising the protected members of {@link JsonValue}.
     */
    private static class JsonValueImpl extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract methods are already concrete in the real library,
        // but they are not needed for the tests that focus on {@code setTarget}.
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new JsonValueImpl();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        jsonValue = null;
    }

    /**
     * Provides a stream of arguments for {@link #setTarget_nonNull_assignsTargetAndType}.
     * Each argument consists of:
     * <ul>
     *   <li>the target object to pass to {@code setTarget}</li>
     *   <li>the expected {@link Class} that {@code getType}/{@code getRawType} should report</li>
     *   <li>a short description used only for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> nonNullTargetProvider() {
        return Stream.of(Arguments.of("simple string", String.class, "String instance"), Arguments.of(Integer.valueOf(123), Integer.class, "Integer (autoboxed int)"), Arguments.of(new int[] { 1, 2, 3 }, int[].class, "int[] array"), Arguments.of(new Date(0L), Date.class, "java.util.Date instance"));
    }

//     @Test
//     void setTarget_nonNull_assignsTargetAndType() {
//         // WHEN
//         Object returned = jsonValue.setTarget(target);
//         // THEN
//         assertSame(target, returned, "setTarget should return the exact object that was supplied");
//         assertSame(target, jsonValue.getTarget(), "getTarget should return the object set via setTarget");
//         assertEquals(expectedType, jsonValue.getType(), "type should be set to the runtime class of the supplied object");
//         assertEquals(expectedType, jsonValue.getRawType(), "raw type should match the supplied object's class");
//         assertEquals(expectedType.getName(), jsonValue.getRawTypeName(), "raw type name should be the fully‑qualified class name");
//     }

    @Test
    void setTarget_null_clearsTargetButLeavesTypeUnchanged() {
        // GIVEN
        String first = "first";
        // establish an initial non‑null state
        jsonValue.setTarget(first);
        assertEquals(String.class, jsonValue.getType(), "pre‑condition: type should be String.class after first setTarget");
        // WHEN
        Object returned = jsonValue.setTarget(null);
        // THEN
        assertNull(returned, "setTarget should return null when null is supplied");
        assertNull(jsonValue.getTarget(), "target should be cleared (null) after setting null");
        // The type is *not* cleared when a null target is supplied.
        assertEquals(String.class, jsonValue.getType(), "type should remain unchanged after setting a null target");
    }
}