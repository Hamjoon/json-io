package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Resolver_setArrayElement_Test {

    private TestResolver resolver;

    /**
     * Concrete resolver used only for exercising the protected {@code setArrayElement}.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // Minimal implementations of abstract methods – they are never exercised in these tests.
        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        @Override
        public void push(JsonObject jsonObject) {
        }

        @Override
        public void cleanup() {
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Resolver implementation under test does not require any of these collaborators
        // for the setArrayElement logic, so we can safely pass nulls.
        resolver = new TestResolver(null, null, null);
    }

    private static Stream<Arguments> objectArrayNormalAssignments() {
        return Stream.of(// new String[]{"a","b","c"} replace index 1 with "z"
        Arguments.of("Replace element in String[]", new String[] { "a", "b", "c" }, 1, "z", "z"), // new Object[3] set index 0 to null
        Arguments.of("Set null into Object[]", new Object[3], 0, null, null));
    }

    private static Stream<Arguments> primitiveIntArrayAssignments() {
        return Stream.of(Arguments.of("Assign compatible Number to int[]", new int[] { 10, 20, 30 }, 2, 42, 42));
    }

    private static Stream<Arguments> arrayIndexOutOfBoundsCases() {
        return Stream.of(Arguments.of("Object[] index too large", new Object[2], 5, "oops"), Arguments.of("double[] negative index", new double[] { 0.1, 0.2 }, -1, 3.14));
    }

    @Test
    void setObjectArrayElement() {
        Object[] array = new Object[2];
        resolver.setArrayElement(array, 0, "hello");
        assertEquals("hello", array[0]);
    }

    @Test
    void setObjectArrayElementWithIncompatibleTypeThrows() {
        // An Object[] created as a String[] cannot accept an Integer.
        Object[] array = new String[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElement(array, 0, 123));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setIntArrayElement() {
        int[] array = new int[2];
        resolver.setArrayElement(array, 1, 42);
        assertEquals(42, array[1]);
    }

    @Test
    void setIntArrayElementWithNullTreatsAsZero() {
        int[] array = new int[1];
        resolver.setArrayElement(array, 0, null);
        assertEquals(0, array[0]);
    }

    @Test
    void setLongArrayElement() {
        long[] array = new long[1];
        resolver.setArrayElement(array, 0, 123L);
        assertEquals(123L, array[0]);
    }

    @Test
    void setDoubleArrayElement() {
        double[] array = new double[1];
        resolver.setArrayElement(array, 0, 3.14);
        assertEquals(3.14, array[0]);
    }

    @Test
    void setFloatArrayElement() {
        float[] array = new float[1];
        resolver.setArrayElement(array, 0, 2.5f);
        assertEquals(2.5f, array[0]);
    }

    @Test
    void setShortArrayElement() {
        short[] array = new short[1];
        resolver.setArrayElement(array, 0, (short) 7);
        assertEquals((short) 7, array[0]);
    }

    @Test
    void setByteArrayElement() {
        byte[] array = new byte[1];
        resolver.setArrayElement(array, 0, (byte) 9);
        assertEquals((byte) 9, array[0]);
    }

    @Test
    void setBooleanArrayElementTrue() {
        boolean[] array = new boolean[1];
        resolver.setArrayElement(array, 0, true);
        assertTrue(array[0]);
    }

    @Test
    void setBooleanArrayElementNullIsFalse() {
        boolean[] array = new boolean[1];
        resolver.setArrayElement(array, 0, null);
        assertFalse(array[0]);
    }

    @Test
    void setCharArrayElementFromCharacter() {
        char[] array = new char[1];
        resolver.setArrayElement(array, 0, 'Z');
        assertEquals('Z', array[0]);
    }

    @Test
    void setCharArrayElementFromString() {
        char[] array = new char[1];
        resolver.setArrayElement(array, 0, "Q");
        assertEquals('Q', array[0]);
    }

    @Test
    void setCharArrayElementFromNullIsZeroChar() {
        char[] array = new char[1];
        resolver.setArrayElement(array, 0, null);
        assertEquals('\u0000', array[0]);
    }

    @Test
    void setCharArrayElementFromEmptyStringIsZeroChar() {
        char[] array = new char[1];
        resolver.setArrayElement(array, 0, "");
        assertEquals('\u0000', array[0]);
    }

    @Test
    void setPrimitiveArrayWithIncompatibleElementThrows() {
        int[] array = new int[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElement(array, 0, "not a number"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setArrayElementWithUnsupportedComponentTypeFallsBackToReflection() {
        // Use a multi‑dimensional array (Object[][]) which is not covered by the primitive branches.
        Object[][] array = new Object[1][];
        Object[] inner = new Object[1];
        // should succeed via reflection fallback
        resolver.setArrayElement(array, 0, inner);
        assertSame(inner, array[0]);
    }

    /**
     * Parameterized tests for the "Object array – normal assignment" group taken from the JSON spec.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("objectArrayNormalAssignments")
    void objectArrayNormalAssignment(String description, Object array, int index, Object element, Object expected) {
        // Act
        resolver.setArrayElement(array, index, element);
        // Assert
        assertEquals(expected, java.lang.reflect.Array.get(array, index));
    }

    /**
     * Parameterized test for the "Primitive int array – normal assignment" group.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("primitiveIntArrayAssignments")
    void primitiveIntArrayAssignment(String description, int[] array, int index, Object element, int expected) {
        resolver.setArrayElement(array, index, element);
        assertEquals(expected, array[index]);
    }

    /**
     * Tests for "Array index out of bounds – Object array" and
     * "Array index out of bounds – primitive array" groups.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("arrayIndexOutOfBoundsCases")
    void arrayIndexOutOfBounds(String description, Object array, int index, Object element) {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> resolver.setArrayElement(array, index, element));
    }

    @Test
    void nullArrayArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.setArrayElement(null, 0, "any"));
    }

    /**
     * Test for "Unsupported array type – reflection fallback throws IllegalArgumentException".
     */
    @Test
    void unsupportedArrayTypeReflectionFallbackThrows() {
        // int[][] is not handled by the primitive branches; element type mismatches.
        int[][] array = new int[][] { { 1, 2 }, { 3, 4 } };
        String[] wrongElement = new String[] { "a" };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElement(array, 0, wrongElement));
        assertTrue(ex.getMessage().contains("Cannot set"));
        assertTrue(ex.getMessage().contains("java.lang.String[]"));
        assertTrue(ex.getMessage().contains("int[][]"));
    }

    /**
     * Additional test verifying that a compatible element for an unsupported component type
     * (e.g., int[][] with int[]) succeeds via reflection fallback.
     */
    @Test
    void unsupportedArrayTypeReflectionFallbackSuccess() {
        int[][] array = new int[1][];
        int[] inner = new int[] { 5, 6 };
        // should succeed via Array.set
        resolver.setArrayElement(array, 0, inner);
        assertSame(inner, array[0]);
    }
}
