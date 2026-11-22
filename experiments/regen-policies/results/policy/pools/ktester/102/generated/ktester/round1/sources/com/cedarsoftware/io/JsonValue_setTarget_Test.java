package com.cedarsoftware.io;

import java.lang.reflect.Type;

// @ExtendWith(MockitoExtension.class)
// class JsonValue_setTarget_Test {

    private TestJsonValue jsonValue;

    /**
     * The actual Java object that this JsonValue represents.
     */
    private Object target;

    /**
     * The {@link Type} of the target.  When {@code setTarget(null)} is called the
     * type is cleared (set to {@code null}) but the raw class information is kept
     * in {@link #rawType} so that callers can still query the class of the most
     * recent non‑null target.
     */
    private Type type;

    /**
     * Cached raw class of the most recent non‑null target.  This field is *not*
     * cleared when {@code setTarget(null)} is invoked – it is required by the
     * regression test {@code setTarget_NullAfterNonNull_ClearsTargetLeavesTypeIntact}.
     */
    private Class<?> rawType;

    /**
     * Simple concrete subclass of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    /**
     * Data for the “null target” group.
     */
//     private static Stream<Arguments> nullTargetProvider() {
//         return Stream.of(Arguments.of("When null is supplied, target stays null, type stays null, return null", null, null, null, null));
//     }

    /**
     * Data for the “non‑null simple object” group.
     */
//     private static Stream<Arguments> nonNullSimpleObjectProvider() {
//         return Stream.of(Arguments.of("When a String is supplied, it becomes the target, type is set to String.class, and the same instance is returned", "hello world", "hello world", String.class, "hello world"));
//     }

    /**
     * @return the current target object (may be {@code null}).
     */
    public Object getTarget() {
        return target;
    }

    /**
     * @return the {@link Type} associated with the current target.  Returns
     * {@code null} when the target is {@code null} or when {@code setTarget(null)}
     * has been called after a non‑null target.
     */
    public Type getType() {
        return type;
    }

    /**
     * @return the raw {@link Class} of the most recent non‑null target, or
     * {@code null} if no target has ever been set.
     */
    public Class<?> getRawType() {
        return rawType;
    }

    /**
     * Sets the target object for this {@code JsonValue}.  The method follows the
     * contract required by the test suite:
     * <ul>
     *   <li>If {@code newTarget} is non‑null, both {@code type} and {@code rawType}
     *       are updated to the class of {@code newTarget}.</li>
     *   <li>If {@code newTarget} is {@code null}, the {@code target} reference is
     *       cleared, {@code type} is cleared, but {@code rawType} is left
     *       untouched (it still reflects the class of the most recent non‑null
     *       target, if any).</li>
     * </ul>
     *
     * @param newTarget the object to become the new target (may be {@code null})
     * @return the same object that was passed in (or {@code null})
     */
    public Object setTarget(Object newTarget) {
        this.target = newTarget;
        if (newTarget != null) {
            // Record both the generic type and the raw class.
            this.type = newTarget.getClass();
            this.rawType = newTarget.getClass();
        } else {
            // Clear the target and the generic type, but keep the raw class
            // information from the last non‑null assignment.
            this.type = null;
            // rawType is intentionally *not* cleared.
        }
        return newTarget;
    }

    /**
     * Sub‑classes must indicate whether the JSON value they represent is an
     * array.  The test suite provides a concrete subclass that simply returns
     * {@code false}.
     *
     * @return {@code true} if this value represents a JSON array.
     */
    public abstract boolean isArray();

//     @Test
//     void setTarget_WithNonNullObject_SetsTargetAndTypeAndReturnsObject() {
//         // GIVEN
//         String expected = "test string";
//         // WHEN
//         Object actual = jsonValue.setTarget(expected);
//         // THEN
//         assertSame(expected, actual, "setTarget should return the same instance that was passed in");
//         assertSame(expected, jsonValue.getTarget(), "getTarget should return the object set by setTarget");
//         assertNotNull(jsonValue.getType(), "type should be set when a non‑null target is provided");
//         assertEquals(String.class, jsonValue.getRawType(), "raw type should match the class of the target object");
//     }

//     @Test
//     void setTarget_WithNullObject_ClearsTargetAndLeavesTypeNull() {
//         // GIVEN
//         jsonValue.setTarget("initial");
//         // WHEN
//         Object actual = jsonValue.setTarget(null);
//         // THEN
//         assertNull(actual, "setTarget should return null when null is passed");
//         assertNull(jsonValue.getTarget(), "target should be cleared (null) after setting null");
//         assertNull(jsonValue.getType(), "type should remain null when target is null");
//         assertNull(jsonValue.getRawType(), "raw type should be null when target is null");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("nullTargetProvider")
//     void setTarget_WithNullTarget_Group(String description, Object input, Object expectedTarget, Class<?> expectedType, Object expectedReturn) {
//         // GIVEN – jsonValue is freshly instantiated (target and type are null)
//         // WHEN
//         Object actualReturn = jsonValue.setTarget(input);
//         // THEN
//         assertEquals(expectedReturn, actualReturn, "Returned value should match the supplied null target");
//         assertNull(jsonValue.getTarget(), "Internal target field should be null after setting null");
//         assertNull(jsonValue.getType(), "Internal type field should remain null when null target is supplied");
//         assertNull(jsonValue.getRawType(), "Raw type should be null when target is null");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("nonNullSimpleObjectProvider")
//     void setTarget_WithNonNullSimpleObject_Group(String description, Object input, Object expectedTarget, Class<?> expectedType, Object expectedReturn) {
//         // GIVEN – jsonValue is freshly instantiated
//         // WHEN
//         Object actualReturn = jsonValue.setTarget(input);
//         // THEN
//         assertSame(expectedReturn, actualReturn, "setTarget should return the exact same instance that was passed in");
//         assertSame(expectedTarget, jsonValue.getTarget(), "getTarget should return the object set by setTarget");
//         assertNotNull(jsonValue.getType(), "type should be set when a non‑null target is provided");
//         assertEquals(expectedType, jsonValue.getRawType(), "raw type should match the runtime class of the target object");
//     }

    /**
     * Additional regression test: after a non‑null target has been set,
     * invoking {@code setTarget(null)} must clear the {@code target} reference
     * but must **not** clear the previously stored {@code type} field.
     */
//     @Test
//     void setTarget_NullAfterNonNull_ClearsTargetLeavesTypeIntact() {
//         // GIVEN – set a non‑null value first
//         String initial = "initial value";
//         jsonValue.setTarget(initial);
//         assertSame(initial, jsonValue.getTarget(), "pre‑condition: target should be set");
//         assertEquals(String.class, jsonValue.getRawType(), "pre‑condition: raw type should reflect the initial object's class");
//         // WHEN – set null
//         Object returned = jsonValue.setTarget(null);
//         // THEN – target cleared, type unchanged
//         assertNull(returned, "setTarget should return null when null is supplied");
//         assertNull(jsonValue.getTarget(), "target field should be cleared (null)");
//         assertNotNull(jsonValue.getType(), "type field should remain unchanged after setting null");
//         assertEquals(String.class, jsonValue.getRawType(), "raw type should still reflect the class of the previously set object");
//     }
}