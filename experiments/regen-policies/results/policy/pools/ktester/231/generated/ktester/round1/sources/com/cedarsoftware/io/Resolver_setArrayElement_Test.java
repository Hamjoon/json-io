import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Resolver_setArrayElement_Test {

//     private TestResolver resolver;

    class Dummy {
    }

//     class Dummy {
    }

    /**
     * Test‑specific subclass that makes the protected {@code setArrayElement}
     * method accessible.
     */
//     private static class TestResolver extends Resolver {

//         TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Delegates to the protected implementation in {@link Resolver}.
         */
//         void setArrayElementPublic(Object array, int index, Object element) {
//             super.setArrayElement(array, index, element);
//         }
    }

//     class Dummy {
    }

//     class Dummy {
    }

    /**
     * Simple placeholder class used in a few reflection‑based tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Mock collaborators – they are not used by setArrayElement
//         ReadOptions mockReadOptions = mock(ReadOptions.class);
//         ReferenceTracker mockReferences = mock(ReferenceTracker.class);
//         Converter mockConverter = mock(Converter.class);
        resolver = new TestResolver(mockReadOptions, mockReferences, mockConverter);
    }

    @Test
    void setObjectArray_WithCompatibleElement_Succeeds() {
        String[] array = new String[1];
        resolver.setArrayElementPublic(array, 0, "hello");
        assertEquals("hello", array[0]);
    }

    @Test
    void setObjectArray_WithIncompatibleElement_Throws() {
        Integer[] array = new Integer[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "not-an-integer"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setIntArray_WithNumber_Succeeds() {
        int[] array = new int[1];
        resolver.setArrayElementPublic(array, 0, 42);
        assertEquals(42, array[0]);
    }

    @Test
    void setIntArray_WithNull_StoresZero() {
        int[] array = new int[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertEquals(0, array[0]);
    }

    @Test
    void setIntArray_WithIncompatibleType_Throws() {
        int[] array = new int[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "string"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setLongArray_WithNumber_Succeeds() {
        long[] array = new long[1];
        resolver.setArrayElementPublic(array, 0, 123L);
        assertEquals(123L, array[0]);
    }

    @Test
    void setLongArray_WithNull_StoresZero() {
        long[] array = new long[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertEquals(0L, array[0]);
    }

    @Test
    void setDoubleArray_WithNumber_Succeeds() {
        double[] array = new double[1];
        resolver.setArrayElementPublic(array, 0, 3.14);
        assertEquals(3.14, array[0]);
    }

    @Test
    void setDoubleArray_WithNull_StoresZero() {
        double[] array = new double[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertEquals(0.0, array[0]);
    }

    @Test
    void setBooleanArray_WithTrueBoolean_Succeeds() {
        boolean[] array = new boolean[1];
        resolver.setArrayElementPublic(array, 0, Boolean.TRUE);
        assertTrue(array[0]);
    }

    @Test
    void setBooleanArray_WithFalseBoolean_Succeeds() {
        boolean[] array = new boolean[1];
        resolver.setArrayElementPublic(array, 0, Boolean.FALSE);
        assertFalse(array[0]);
    }

    @Test
    void setBooleanArray_WithNull_StoresFalse() {
        boolean[] array = new boolean[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertFalse(array[0]);
    }

    @Test
    void setByteArray_WithNumber_Succeeds() {
        byte[] array = new byte[1];
        resolver.setArrayElementPublic(array, 0, ((byte) (7)));
        assertEquals(((byte) (7)), array[0]);
    }

    @Test
    void setByteArray_WithNull_StoresZero() {
        byte[] array = new byte[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertEquals(((byte) (0)), array[0]);
    }

    @Test
    void setCharArray_WithCharacter_Succeeds() {
        char[] array = new char[1];
        resolver.setArrayElementPublic(array, 0, 'x');
        assertEquals('x', array[0]);
    }

    @Test
    void setCharArray_WithString_Succeeds() {
        char[] array = new char[1];
        resolver.setArrayElementPublic(array, 0, "abc");
        // first character is used
        assertEquals('a', array[0]);
    }

    @Test
    void setCharArray_WithEmptyString_StoresNullChar() {
        char[] array = new char[1];
        resolver.setArrayElementPublic(array, 0, "");
        assertEquals('\u0000', array[0]);
    }

    @Test
    void setCharArray_WithNull_StoresNullChar() {
        char[] array = new char[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertEquals('\u0000', array[0]);
    }

    @Test
    void setShortArray_WithNumber_Succeeds() {
        short[] array = new short[1];
        resolver.setArrayElementPublic(array, 0, ((short) (12)));
        assertEquals(((short) (12)), array[0]);
    }

    @Test
    void setShortArray_WithNull_StoresZero() {
        short[] array = new short[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertEquals(((short) (0)), array[0]);
    }

    @Test
    void setFloatArray_WithNumber_Succeeds() {
        float[] array = new float[1];
        resolver.setArrayElementPublic(array, 0, 2.5F);
        assertEquals(2.5F, array[0]);
    }

    @Test
    void setFloatArray_WithNull_StoresZero() {
        float[] array = new float[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertEquals(0.0F, array[0]);
    }

    @Test
    void setArrayElement_UsesReflectionForUnsupportedComponent() {
        class Dummy {
        }
        Dummy[] array = new Dummy[1];
        Dummy dummy = new Dummy();
        resolver.setArrayElementPublic(array, 0, dummy);
        assertSame(dummy, array[0]);
    }

    @Test
    void setArrayElement_IncompatibleViaReflection_Throws() {
        class Dummy {
        }
        Dummy[] array = new Dummy[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "not-a-dummy"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setObjectArray_NullElement_StoresNull() {
        Object[] array = new Object[1];
        resolver.setArrayElementPublic(array, 0, null);
        assertNull(array[0]);
    }

    @Test
    void setObjectArray_NumberToNumberArray_Succeeds() {
        Number[] array = new Number[2];
        resolver.setArrayElementPublic(array, 1, Integer.valueOf(42));
        assertEquals(42, array[1].intValue());
    }

    @Test
    void setObjectArray_IncompatibleLongToIntegerArray_Throws() {
        Integer[] array = new Integer[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, Long.valueOf(99L)));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setIntArray_LongElement_Truncates() {
        int[] array = new int[1];
        resolver.setArrayElementPublic(array, 0, Long.valueOf(1234567890123L));
        assertEquals(((int) (1234567890123L)), array[0]);
    }

    @Test
    void setIntArray_DoubleElement_TruncatesTowardZero() {
        int[] array = new int[1];
        resolver.setArrayElementPublic(array, 0, Double.valueOf(5.9));
        assertEquals(5, array[0]);
    }

    @Test
    void setLongArray_IncompatibleString_Throws() {
        long[] array = new long[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "not a number"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setDoubleArray_IncompatibleString_Throws() {
        double[] array = new double[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "abc"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setBooleanArray_IncompatibleInteger_Throws() {
        boolean[] array = new boolean[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, 1));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setByteArray_WithByteObject_Succeeds() {
        byte[] array = new byte[1];
        resolver.setArrayElementPublic(array, 0, Byte.valueOf(((byte) (-5))));
        assertEquals(((byte) (-5)), array[0]);
    }

    @Test
    void setByteArray_IncompatibleString_Throws() {
        byte[] array = new byte[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "oops"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setCharArray_WithUnsupportedObject_StoresNullChar() {
        char[] array = new char[1];
        resolver.setArrayElementPublic(array, 0, new StringBuilder("ABC"));
        assertEquals('\u0000', array[0]);
    }

    @Test
    void setCharArray_WithEmptyStringBuilder_StoresNullChar() {
        char[] array = new char[1];
        resolver.setArrayElementPublic(array, 0, new StringBuilder(""));
        assertEquals('\u0000', array[0]);
    }

    @Test
    void setShortArray_WithBigInteger_Succeeds() {
        short[] array = new short[1];
        resolver.setArrayElementPublic(array, 0, new BigInteger("12345"));
        assertEquals(((short) (12345)), array[0]);
    }

    @Test
    void setShortArray_IncompatibleString_Throws() {
        short[] array = new short[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "bad"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setFloatArray_WithFloatObject_Succeeds() {
        float[] array = new float[1];
        resolver.setArrayElementPublic(array, 0, Float.valueOf(2.2F));
        assertEquals(2.2F, array[0]);
    }

    @Test
    void setFloatArray_IncompatibleString_Throws() {
        float[] array = new float[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "notfloat"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

    @Test
    void setArrayElement_DateArray_StoresDate() {
        Date[] array = new Date[] { new Date(0L) };
        Date newDate = new Date(1000L);
        resolver.setArrayElementPublic(array, 0, newDate);
        assertEquals(1000L, array[0].getTime());
    }

    @Test
    void setArrayElement_DateArray_WithNull_StoresNull() {
        Date[] array = new Date[] { new Date(0L) };
        resolver.setArrayElementPublic(array, 0, null);
        assertNull(array[0]);
    }

    @Test
    void setArrayElement_DateArray_IncompatibleString_Throws() {
        Date[] array = new Date[] { new Date(0L) };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "not a date"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }

//     @Test
//     void setArrayElement_EnumArray_IncompatibleString_Throws() {
//         Sample[] array = new Sample[] { Sample.A, Sample.B };
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "C"));
//         assertTrue(ex.getMessage().contains("Cannot set"));
//     }

    @Test
    void setArrayElement_NonArrayObject_ThrowsIllegalArgumentException() {
        Object notArray = new Object();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(notArray, 0, null));
        assertTrue(ex.getMessage().contains("Array.set"));
    }

    @Test
    void setArrayElement_NullArray_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.setArrayElementPublic(null, 0, "any"));
    }

    @Test
    void setMultiDimIntArray_ReplacesInnerArray() {
        int[][] array = new int[][] { new int[] { 1, 2 }, new int[] { 3, 4 } };
        int[] newInner = new int[] { 9, 9, 9 };
        resolver.setArrayElementPublic(array, 1, newInner);
        assertArrayEquals(newInner, array[1]);
    }

    @Test
    void setIntArray_IndexOutOfBounds_PropagatesArrayIndexOutOfBoundsException() {
        int[] array = new int[] { 1, 2, 3 };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> resolver.setArrayElementPublic(array, 5, 10));
    }

    @Test
    void setObjectArray_IndexOutOfBounds_PropagatesArrayIndexOutOfBoundsException() {
        Object[] array = new Object[0];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> resolver.setArrayElementPublic(array, 0, "x"));
    }

    @Test
    void setDateArray_IndexOutOfBounds_PropagatesArrayIndexOutOfBoundsException() {
        Date[] array = new Date[] { new Date(0L) };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> resolver.setArrayElementPublic(array, 5, new Date(1000L)));
    }

    @Test
    void setIntArray_NegativeIndex_PropagatesArrayIndexOutOfBoundsException() {
        int[] array = new int[] { 1, 2, 3 };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> resolver.setArrayElementPublic(array, -1, 99));
    }

    @Test
    void setIntArray_IncompatibleType_Throws() {
        int[] array = new int[1];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.setArrayElementPublic(array, 0, "string"));
        assertTrue(ex.getMessage().contains("Cannot set"));
    }
}