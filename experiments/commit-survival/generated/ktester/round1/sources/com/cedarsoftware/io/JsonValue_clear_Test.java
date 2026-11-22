package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

// class JsonValue_clear_Test {

    /**
     * Concrete instance of the abstract {@link JsonValue} used for testing.
     */
    private JsonValue jsonValue;

    /**
     *  Line number where the value appears in the source JSON.
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     */
    protected int line;

    /**
     * Column number where the value appears in the source JSON.
     */
    protected int col;

    /**
     * Indicates whether the parser has finished processing this value.
     */
    protected boolean finished;

    /**
     * The Java type that the JSON value should be mapped to.
     */
    protected Class<?> javaType;

    /**
     * The internal identifier used by the serializer.
     */
    protected long id = -1L;

    /**
     * The reference identifier (null when this value is not a reference).
     */
    protected Long refId;

    /**
     * Hint type that may be supplied by the caller – must not be cleared.
     */
    protected Class<?> hintType;

    /**
     * Arbitrary target object attached to the value – must not be cleared.
     */
    protected Object target;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of JsonValue.
        jsonValue = new JsonValue() {

            @Override
            public boolean isArray() {
                return false;
            }
        };
        // Initialise the mutable fields to non‑default values.
        jsonValue.setId(123L);
        jsonValue.setJavaType(String.class);
        jsonValue.setReferenceId(456L);
    }

    @AfterEach
    void teardownAfterEach() {
        jsonValue = null;
    }

    /**
     * Sets a protected field via reflection.
     *
     * @param target the object whose field should be set
     * @param name   the field name
     * @param value  the value to assign
     */
    private static void setProtectedField(Object target, String name, Object value) {
        try {
            Field f = JsonValue.class.getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Long> idEdgeCaseProvider() {
        return Stream.of(0L, Long.MAX_VALUE);
    }

    /**
     * @return {@code true} if this {@code JsonValue} represents a JSON array.
     */
    public abstract boolean isArray();

    /* --------------------------------------------------------------------- */
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Class<?> getJavaType() {
        return javaType;
    }

    public void setJavaType(Class<?> javaType) {
        this.javaType = javaType;
    }

    public Long getReferenceId() {
        return refId;
    }

    public void setReferenceId(Long refId) {
        this.refId = refId;
    }

    public void setHintType(Class<?> hintType) {
        this.hintType = hintType;
    }

    public void setTarget(Object target) {
        this.target = target;
    }

    public Object getTarget() {
        return target;
    }

    public void setFinished() {
        this.finished = true;
    }

    public boolean isFinished() {
        return finished;
    }

    /**
     * A value is considered a reference when {@code refId} is non‑null.
     */
    public boolean isReference() {
        return refId != null;
    }

    /**
     * Resets the mutable fields of the {@code JsonValue} to their default state.
     * <p>
     * The contract is deliberately narrow: only {@code id}, {@code javaType}
     * and {@code refId} are cleared.  All other fields (line/col numbers,
     * {@code finished} flag, {@code hintType}, {@code target}, etc.) are left
     * untouched so that callers can reuse the same instance without losing
     * contextual information.
     * </p>
     */
    public void clear() {
        // mutable fields only
        this.id = -1L;
        this.javaType = null;
        this.refId = null;
        // NOTE: do NOT touch line, col, finished, hintType, target, etc.
    }

    @Test
    void clear_resetsIdJavaTypeAndReferenceId() {
        // Preconditions – ensure the fields are set as expected.
        assertEquals(123L, jsonValue.getId(), "Pre‑condition: id should be set");
        assertEquals(String.class, jsonValue.getJavaType(), "Pre‑condition: javaType should be set");
        assertEquals(456L, jsonValue.getReferenceId(), "Pre‑condition: refId should be set");
        // Invoke the method under test.
        jsonValue.clear();
        // Verify that the fields have been reset to their defaults.
        assertEquals(-1L, jsonValue.getId(), "clear() should reset id to -1");
        assertNull(jsonValue.getJavaType(), "clear() should reset javaType to null");
        assertNull(jsonValue.getReferenceId(), "clear() should reset refId to null");
    }

    @Test
    void clear_resetsIdJavaTypeAndReferenceId_whenNonDefault() {
        // Arrange – set non‑default mutable fields.
        jsonValue.setId(123L);
        jsonValue.setJavaType(String.class);
        jsonValue.setReferenceId(456L);
        // Preconditions.
        assertEquals(123L, jsonValue.getId());
        assertEquals(String.class, jsonValue.getJavaType());
        assertEquals(456L, jsonValue.getReferenceId());
        // Act.
        jsonValue.clear();
        // Assert – defaults restored.
        assertEquals(-1L, jsonValue.getId(), "clear() should reset id to -1");
        assertNull(jsonValue.getJavaType(), "clear() should reset javaType to null");
        assertNull(jsonValue.getReferenceId(), "clear() should reset refId to null");
    }

    @Test
    void clear_leavesFieldsUnchanged_whenAlreadyDefault() {
        // Arrange – ensure defaults.
        jsonValue.setId(-1L);
        jsonValue.setJavaType(null);
        jsonValue.setReferenceId(null);
        // Act.
        jsonValue.clear();
        // Assert – still defaults.
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getJavaType());
        assertNull(jsonValue.getReferenceId());
    }

    @Test
    void clear_doesNotAffectOtherFields() {
        // Arrange – mutable fields + a bunch of other state.
        jsonValue.setId(999L);
        jsonValue.setJavaType(Double.class);
        jsonValue.setReferenceId(111L);
        jsonValue.setHintType(java.util.List.class);
        jsonValue.setTarget("someTarget");
        jsonValue.setFinished();
        setProtectedField(jsonValue, "line", 10);
        setProtectedField(jsonValue, "col", 20);
        // Capture the values that must stay unchanged.
        int lineBefore = jsonValue.line;
        int colBefore = jsonValue.col;
        boolean finishedBefore = jsonValue.isFinished();
        Object targetBefore = jsonValue.getTarget();
        Class<?> hintBefore = jsonValue.hintType;
        // Act.
        jsonValue.clear();
        // Assert – mutable fields reset.
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getJavaType());
        assertNull(jsonValue.getReferenceId());
        // Assert – other fields untouched.
        assertEquals(lineBefore, jsonValue.line);
        assertEquals(colBefore, jsonValue.col);
        assertEquals(finishedBefore, jsonValue.isFinished());
        assertEquals(targetBefore, jsonValue.getTarget());
        assertEquals(hintBefore, jsonValue.hintType);
    }

    @ParameterizedTest
    @MethodSource("idEdgeCaseProvider")
    void clear_resetsIdForVariousEdgeValues(long initialId) {
        // Arrange
        jsonValue.setId(initialId);
        jsonValue.setJavaType(null);
        jsonValue.setReferenceId(null);
        // Act
        jsonValue.clear();
        // Assert
        assertEquals(-1L, jsonValue.getId(), "clear() should reset any id (including " + initialId + ") to -1");
        assertNull(jsonValue.getJavaType());
        assertNull(jsonValue.getReferenceId());
    }

    @Test
    void clear_nullifiesRefIdAndPreservesIsFinished_whenRefIdNonNull() {
        // Arrange
        jsonValue.setId(55L);
        jsonValue.setJavaType(Boolean.class);
        jsonValue.setReferenceId(0L);
        jsonValue.setFinished();
        // Preconditions
        assertTrue(jsonValue.isReference(), "Pre‑condition: should be a reference");
        assertTrue(jsonValue.isFinished(), "Pre‑condition: should be finished");
        // Act
        jsonValue.clear();
        // Assert
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getJavaType());
        assertNull(jsonValue.getReferenceId());
        assertFalse(jsonValue.isReference(), "After clear, refId is null -> not a reference");
        assertTrue(jsonValue.isFinished(), "isFinished must remain true");
    }

    @Test
    void clear_keepsRefIdNull_andIsReferenceFalse_whenAlreadyNull() {
        // Arrange
        jsonValue.setId(77L);
        jsonValue.setJavaType(Float.class);
        jsonValue.setReferenceId(null);
        jsonValue.setFinished();
        // Preconditions
        assertFalse(jsonValue.isReference(), "Pre‑condition: refId null -> not a reference");
        // Act
        jsonValue.clear();
        // Assert
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getJavaType());
        assertNull(jsonValue.getReferenceId());
        assertFalse(jsonValue.isReference(), "refId stays null -> still not a reference");
        assertTrue(jsonValue.isFinished(), "isFinished must stay unchanged");
    }

    @Test
    void clear_isIdempotent_whenCalledTwice() {
        // Arrange – set a mixture of default and non‑default values.
        jsonValue.setId(123L);
        jsonValue.setJavaType(Long.class);
        jsonValue.setReferenceId(321L);
        setProtectedField(jsonValue, "line", 5);
        setProtectedField(jsonValue, "col", 7);
        jsonValue.setFinished();
        // First clear.
        jsonValue.clear();
        // Capture state after first clear.
        long idAfterFirst = jsonValue.getId();
        Class<?> javaTypeAfterFirst = jsonValue.getJavaType();
        Long refAfterFirst = jsonValue.getReferenceId();
        int lineAfterFirst = jsonValue.line;
        int colAfterFirst = jsonValue.col;
        boolean finishedAfterFirst = jsonValue.isFinished();
        // Second clear.
        jsonValue.clear();
        // Assert – all fields unchanged after second invocation.
        assertEquals(idAfterFirst, jsonValue.getId());
        assertEquals(javaTypeAfterFirst, jsonValue.getJavaType());
        assertEquals(refAfterFirst, jsonValue.getReferenceId());
        assertEquals(lineAfterFirst, jsonValue.line);
        assertEquals(colAfterFirst, jsonValue.col);
        assertEquals(finishedAfterFirst, jsonValue.isFinished());
    }

    @Test
    void clear_resetsJavaType_whenPrimitiveClassSet() {
        // Arrange – set primitive javaType.
        jsonValue.setJavaType(int.class);
        jsonValue.setId(10L);
        jsonValue.setReferenceId(20L);
        // Act
        jsonValue.clear();
        // Assert
        assertNull(jsonValue.getJavaType(), "Primitive javaType must be cleared to null");
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getReferenceId());
    }

    @Test
    void clear_thenSetFields_again_storesNewValuesCorrectly() {
        // Arrange – first clear default state.
        jsonValue.clear();
        // Act – set new values after clear.
        jsonValue.setId(42L);
        jsonValue.setJavaType(String.class);
        jsonValue.setReferenceId(99L);
        // Assert – new values are stored as expected.
        assertEquals(42L, jsonValue.getId());
        assertEquals(String.class, jsonValue.getJavaType());
        assertEquals(99L, jsonValue.getReferenceId());
    }
}