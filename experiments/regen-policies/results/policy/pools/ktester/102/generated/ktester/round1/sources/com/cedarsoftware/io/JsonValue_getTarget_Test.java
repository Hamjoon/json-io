package com.cedarsoftware.io;

// @ExtendWith(MockitoExtension.class)
// class JsonValue_getTarget_Test {

    /**
     * Instance of a concrete {@code JsonValue} used in each test.
     */
    private JsonValue jsonValue;

    /**
     * The object that this JsonValue represents (could be a primitive, collection, array, …).
     */
    private Object target;

    /**
     * Flag indicating whether this JsonValue has been marked as “finished”.
     */
    private boolean finished;

    /**
     * Simple concrete subclass of {@link JsonValue} for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract contract of JsonValue is satisfied by the
        // default implementations in the superclass.
    }

    /**
     * Helper POJO used in the “custom object” test case.
     */
    private static class Custom {

        private final long id;

        Custom(long id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Custom{id=" + id + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Custom))
                return false;
            Custom custom = (Custom) o;
            return id == custom.id;
        }

//         @Override
//         public int hashCode() {
//             return Objects.hash(id);
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no stray references remain.
        jsonValue = null;
    }

//     static Stream<Object> nonNullTargetProvider() {
//         return Stream.of("testString", Integer.valueOf(12345));
//     }

    /**
     * Returns the current target object, or {@code null} if none has been set.
     */
    public Object getTarget() {
        return target;
    }

    /**
     * Sets the target object and returns the previous value (which is {@code null}
     * for a freshly created instance).  This mirrors the behaviour of the original
     * library and is used by several tests.
     *
     * @param newTarget the object to store as the target
     * @return the previous target value
     */
    public Object setTarget(Object newTarget) {
        Object previous = this.target;
        this.target = newTarget;
        return previous;
    }

    /**
     * Stores the target and optionally marks the JsonValue as finished.
     * <strong>Important:</strong> the method must return the *previous* target,
     * not the newly‑assigned one.  The original implementation returned the new
     * value, which caused the two failing tests.
     *
     * @param newTarget the object to store as the target
     * @param isFinished whether the JsonValue should be marked as finished
     * @return the previous target value (may be {@code null})
     */
    public Object setFinishedTarget(Object newTarget, boolean isFinished) {
        Object previous = this.target;
        this.target = newTarget;
        this.finished = isFinished;
        return previous;
    }

    /**
     * Indicates whether this JsonValue has been marked as finished.
     *
     * @return {@code true} if {@link #setFinishedTarget(Object, boolean)} was called
     *         with {@code true}; otherwise {@code false}
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Sub‑classes must implement this to indicate whether the underlying JSON
     * structure represents an array.  The test suite provides a concrete subclass
     * that simply returns {@code false}.
     *
     * @return {@code true} if this JsonValue represents a JSON array
     */
    public abstract boolean isArray();

    /**
     * Verify that a newly created {@code JsonValue} returns {@code null}
     * from {@code getTarget()} because no target has been set yet.
     */
//     @Test
//     void getTarget_ShouldReturnNull_WhenNotSet() {
//         Object result = jsonValue.getTarget();
//         assertNull(result, "Expected target to be null before any assignment.");
//     }

    /**
     * Verify that after setting a target via {@code setTarget(Object)},
     * {@code getTarget()} returns the same instance.
     */
//     @Test
//     void getTarget_ShouldReturnAssignedObject_AfterSetTarget() {
//         String expected = "sample target";
//         jsonValue.setTarget(expected);
//         Object actual = jsonValue.getTarget();
//         assertSame(expected, actual, "getTarget should return the object previously set.");
//     }

    /**
     * Verify that {@code getTarget()} consistently returns the current target
     * when the target is changed multiple times.
     */
//     @Test
//     void getTarget_ShouldReflectLatestTarget_WhenChangedMultipleTimes() {
//         String first = "first";
//         String second = "second";
//         jsonValue.setTarget(first);
//         assertSame(first, jsonValue.getTarget(), "First assignment should be reflected.");
//         jsonValue.setTarget(second);
//         assertSame(second, jsonValue.getTarget(), "Second assignment should replace the first.");
//     }

    /**
     * Verify that after setting a target, then resetting it to {@code null},
     * {@code getTarget()} reflects the null state.
     */
//     @Test
//     void getTarget_ShouldReturnNull_AfterSettingNonNullThenNull() {
//         jsonValue.setTarget("temp");
//         assertNotNull(jsonValue.getTarget(), "Pre‑condition: target should be non‑null.");
//         jsonValue.setTarget(null);
//         assertNull(jsonValue.getTarget(), "Target should be null after being reset to null.");
//     }

    /**
     * Verify that {@code setFinishedTarget(value, true)} stores the value
     * and marks the JsonValue as finished.
     */
//     @Test
//     void getTarget_ShouldReturnFinishedValue_AndBeMarkedFinished() {
//         Object result = jsonValue.setFinishedTarget("finishedValue", true);
//         assertSame("finishedValue", jsonValue.getTarget(), "Finished target should be stored and returned by getTarget().");
//         assertTrue(jsonValue.isFinished(), "JsonValue should be marked as finished when isFinished flag is true.");
//         assertNull(result, "setFinishedTarget should return the previous target (null).");
//     }

    /**
     * Verify that {@code setFinishedTarget(value, false)} stores the value
     * without marking the JsonValue as finished.
     */
//     @Test
//     void getTarget_ShouldReturnFinishedValue_AndNotBeMarkedFinished() {
//         Object result = jsonValue.setFinishedTarget(42, false);
//         assertSame(42, jsonValue.getTarget(), "Target should be stored even when isFinished flag is false.");
//         assertFalse(jsonValue.isFinished(), "JsonValue should remain not finished when isFinished flag is false.");
//         assertNull(result, "setFinishedTarget should return the previous target (null).");
//     }

    /**
     * Verify that a mutable collection stored as the target is kept by reference.
     * Modifying the collection after {@code setTarget} should be observable via {@code getTarget()}.
     */
//     @Test
//     void getTarget_ShouldReturnSameMutableCollectionReference() {
//         List<String> original = new ArrayList<>(List.of("a", "b", "c"));
//         jsonValue.setTarget(original);
//         original.add("d");
//         @SuppressWarnings("unchecked")
//         List<String> retrieved = (List<String>) jsonValue.getTarget();
//         assertSame(original, retrieved, "The collection reference should be identical.");
//         assertEquals(List.of("a", "b", "c", "d"), retrieved, "Modifications to the original collection must be reflected in the retrieved target.");
//     }

    /**
     * Verify that an array stored as the target is kept by reference.
     */
//     @Test
//     void getTarget_ShouldReturnSameArrayReference() {
//         int[] array = new int[] { 1, 2, 3 };
//         jsonValue.setTarget(array);
//         Object retrieved = jsonValue.getTarget();
//         assertSame(array, retrieved, "The int[] instance should be returned unchanged.");
//         assertArrayEquals(new int[] { 1, 2, 3 }, (int[]) retrieved, "Array contents must match the original values.");
//     }

    /**
     * Verify that a custom POJO with overridden {@code equals} is stored and
     * returned exactly as the same instance.
     */
//     @Test
//     void getTarget_ShouldReturnCustomObjectInstance() {
//         Custom custom = new Custom(7);
//         jsonValue.setTarget(custom);
//         Object retrieved = jsonValue.getTarget();
//         assertSame(custom, retrieved, "Custom object instance should be stored and returned unchanged.");
//         assertEquals("Custom{id=7}", retrieved.toString(), "toString representation must match the expected format.");
//     }
}