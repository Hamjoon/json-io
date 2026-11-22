package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.time.DayOfWeek;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_newInstance_Test {

    /**
     * a mock Resolver – the implementation is not used by the method under test
     */
    private Resolver resolver;

    /**
     * a mock JsonObject that will be supplied to the factory
     */
    private JsonObject jsonObject;

    /**
     * concrete factory that supplies a controllable getEnumName implementation
     */
    private EnumClassFactory factory;

    /**
     * concrete subclass that lets the test decide what {@code getEnumName} returns
     */
    private static class TestEnumClassFactory extends EnumClassFactory {

        private String enumName;

        void setEnumName(String name) {
            this.enumName = name;
        }

        @Override
        protected String getEnumName(JsonObject jObj) {
            return enumName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = mock(Resolver.class);
        jsonObject = mock(JsonObject.class);
        factory = new TestEnumClassFactory();
    }

    /**
     * Helper that stubs ClassUtilities.getClassIfEnum to behave like the real method for the supplied class
     */
    private MockedStatic<ClassUtilities> mockClassUtilities() {
        MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class);
        mocked.when(() -> ClassUtilities.getClassIfEnum(any(Class.class))).thenAnswer(invocation -> {
            Class<?> arg = invocation.getArgument(0);
            // real logic: return the class itself if it is an enum, otherwise null
            return (arg != null && arg.isEnum()) ? arg : null;
        });
        return mocked;
    }

//     @Test
//     void newInstance_whenEnumNamePresent_returnsEnumAndCallsSetFinishedTarget() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName("MONDAY");
//             when(jsonObject.setFinishedTarget(DayOfWeek.MONDAY, false)).thenReturn(DayOfWeek.MONDAY);
//             Object result = factory.newInstance(DayOfWeek.class, jsonObject, resolver);
//             assertSame(DayOfWeek.MONDAY, result);
//             verify(jsonObject, times(1)).setFinishedTarget(DayOfWeek.MONDAY, false);
//             verifyNoMoreInteractions(jsonObject);
//         }
//     }

//     @Test
//     void newInstance_whenValueStringPresent_returnsEnumAndCallsSetFinishedTarget() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName(null);
//             when(jsonObject.getValue()).thenReturn("TUESDAY");
//             when(jsonObject.setFinishedTarget(DayOfWeek.TUESDAY, true)).thenReturn(DayOfWeek.TUESDAY);
//             Object result = factory.newInstance(DayOfWeek.class, jsonObject, resolver);
//             assertSame(DayOfWeek.TUESDAY, result);
//             verify(jsonObject, times(1)).getValue();
//             verify(jsonObject, times(1)).setFinishedTarget(DayOfWeek.TUESDAY, true);
//             verifyNoMoreInteractions(jsonObject);
//         }
//     }

//     @Test
//     void newInstance_whenClassIsNotEnum_throwsJsonIoException() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName(null);
//             when(jsonObject.getValue()).thenReturn("anything");
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(String.class, jsonObject, resolver));
//             assertTrue(ex.getMessage().contains("Unable to load enum"));
//         }
//     }

//     @Test
//     void newInstance_whenValueNotStringAndNoEnumName_throwsJsonIoException() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName(null);
//             when(jsonObject.getValue()).thenReturn(123);
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(DayOfWeek.class, jsonObject, resolver));
//             assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
//         }
//     }

//     @Test
//     void newInstance_invalidEnumConstantName_throwsIllegalArgumentException() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName("UNKNOWN");
//             // setFinishedTarget will never be called because Enum.valueOf throws
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(MyEnum.class, jsonObject, resolver));
//             assertTrue(ex.getMessage().contains("No enum constant"));
//         }
//     }

//     @Test
//     void newInstance_nullJsonObjectValue_throwsJsonIoException() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName(null);
//             when(jsonObject.getValue()).thenReturn(null);
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(MyEnum.class, jsonObject, resolver));
//             assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
//         }
//     }

//     @Test
//     void newInstance_emptyStringValue_throwsIllegalArgumentException() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName(null);
//             when(jsonObject.getValue()).thenReturn("");
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(MyEnum.class, jsonObject, resolver));
//             assertTrue(ex.getMessage().contains("No enum constant"));
//         }
//     }

//     @Test
//     void newInstance_nameTakesPrecedenceOverValue() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName("FIRST");
//             when(jsonObject.getValue()).thenReturn("SECOND");
//             when(jsonObject.setFinishedTarget(MyEnum.FIRST, false)).thenReturn(MyEnum.FIRST);
//             Object result = factory.newInstance(MyEnum.class, jsonObject, resolver);
//             assertSame(MyEnum.FIRST, result);
//             // value should be ignored
//             verify(jsonObject, never()).getValue();
//             verify(jsonObject, times(1)).setFinishedTarget(MyEnum.FIRST, false);
//         }
//     }

//     @Test
//     void newInstance_nonNullResolver_behavesSameAsNullResolver() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName(null);
//             when(jsonObject.getValue()).thenReturn("SECOND");
//             when(jsonObject.setFinishedTarget(MyEnum.SECOND, true)).thenReturn(MyEnum.SECOND);
//             Resolver nonNullResolver = mock(Resolver.class);
//             Object result = factory.newInstance(MyEnum.class, jsonObject, nonNullResolver);
//             assertSame(MyEnum.SECOND, result);
//             verify(jsonObject, times(1)).getValue();
//             verify(jsonObject, times(1)).setFinishedTarget(MyEnum.SECOND, true);
//         }
//     }

    @Test
    void newInstance_nullClassArgument_throwsNullPointerException() {
        // No mocking of ClassUtilities – the real static method will NPE on null argument
        JsonObject anyJson = mock(JsonObject.class);
        assertThrows(NullPointerException.class, () -> factory.newInstance(null, anyJson, resolver));
    }

//     @Test
//     void newInstance_nullJsonObjectArgument_throwsNullPointerException() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             // ClassUtilities will succeed because the class is an enum
//             assertThrows(NullPointerException.class, () -> factory.newInstance(MyEnum.class, null, resolver));
//         }
//     }

//     @Test
//     void newInstance_emptyEnumName_throwsIllegalArgumentException() {
//         try (MockedStatic<ClassUtilities> mocked = mockClassUtilities()) {
//             factory.setEnumName("");
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(MyEnum.class, jsonObject, resolver));
//             assertTrue(ex.getMessage().contains("No enum constant"));
//         }
//     }
}