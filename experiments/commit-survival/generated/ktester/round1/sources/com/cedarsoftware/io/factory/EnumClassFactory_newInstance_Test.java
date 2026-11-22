package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.MetaUtils;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_newInstance_Test {

    /**
     * A concrete factory that allows us to control the protected {@code getEnumName} method.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {

        private final String enumNameToReturn;

        TestableEnumClassFactory(String enumNameToReturn) {
            this.enumNameToReturn = enumNameToReturn;
        }

        @Override
        protected String getEnumName(JsonObject jObj) {
            return enumNameToReturn;
        }
    }

    /**
     * Helper to mock the static {@link MetaUtils#getClassIfEnum(Class)} method.
     */
    private MockedStatic<MetaUtils> mockMetaUtilsForEnum(Class<?> enumClass) {
        MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class);
        mocked.when(() -> MetaUtils.getClassIfEnum(enumClass)).thenReturn(Optional.of(enumClass));
        return mocked;
    }

    /**
     * Helper to mock the static {@link MetaUtils#getClassIfEnum(Class)} method to return empty.
     */
    private MockedStatic<MetaUtils> mockMetaUtilsForNonEnum(Class<?> clazz) {
        MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class);
        mocked.when(() -> MetaUtils.getClassIfEnum(clazz)).thenReturn(Optional.empty());
        return mocked;
    }

//     @Test
//     void newInstance_usesEnumNameFromGetEnumName() {
//         // Arrange
//         JsonObject mockJson = mock(JsonObject.class);
//         Resolver mockResolver = mock(Resolver.class);
//         TestableEnumClassFactory factory = new TestableEnumClassFactory("ONE");
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(SampleEnum.class)) {
//             when(mockJson.setFinishedTarget(SampleEnum.ONE, false)).thenReturn(SampleEnum.ONE);
//             // Act
//             Object result = factory.newInstance(SampleEnum.class, mockJson, mockResolver);
//             // Assert
//             assertSame(SampleEnum.ONE, result);
//             verify(mockJson).setFinishedTarget(SampleEnum.ONE, false);
//         }
//     }

//     @Test
//     void newInstance_usesEnumNameFromJsonValueWhenGetEnumNameIsNull() {
//         // Arrange
//         JsonObject mockJson = mock(JsonObject.class);
//         Resolver mockResolver = mock(Resolver.class);
//         // getEnumName will return null
//         TestableEnumClassFactory factory = new TestableEnumClassFactory(null);
//         when(mockJson.getValue()).thenReturn("TWO");
//         when(mockJson.setFinishedTarget(SampleEnum.TWO, true)).thenReturn(SampleEnum.TWO);
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(SampleEnum.class)) {
//             // Act
//             Object result = factory.newInstance(SampleEnum.class, mockJson, mockResolver);
//             // Assert
//             assertSame(SampleEnum.TWO, result);
//             verify(mockJson).setFinishedTarget(SampleEnum.TWO, true);
//         }
//     }

    @Test
    void newInstance_throwsWhenClassIsNotEnum() {
        // Arrange
        JsonObject mockJson = mock(JsonObject.class);
        Resolver mockResolver = mock(Resolver.class);
        TestableEnumClassFactory factory = new TestableEnumClassFactory(null);
        try (MockedStatic<MetaUtils> meta = mockMetaUtilsForNonEnum(String.class)) {
            // Act & Assert
            JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(String.class, mockJson, mockResolver));
            assertTrue(ex.getMessage().contains("Unable to load enum"));
        }
    }

//     @Test
//     void newInstance_throwsWhenValueIsNotStringAndNoEnumName() {
//         // Arrange
//         JsonObject mockJson = mock(JsonObject.class);
//         Resolver mockResolver = mock(Resolver.class);
//         TestableEnumClassFactory factory = new TestableEnumClassFactory(null);
//         // non‑String value
//         when(mockJson.getValue()).thenReturn(123);
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(SampleEnum.class)) {
//             // Act & Assert
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(SampleEnum.class, mockJson, mockResolver));
//             assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
//         }
//     }

//     @Test
//     void newInstance_throwsWhenEnumNameIsUnknown_constant() {
//         JsonObject mockJson = mock(JsonObject.class);
//         Resolver mockResolver = mock(Resolver.class);
//         // getEnumName returns a name that does not exist in MyEnum
//         TestableEnumClassFactory factory = new TestableEnumClassFactory("UNKNOWN");
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(MyEnum.class)) {
//             // The call to fromString will throw IllegalArgumentException, which should propagate.
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(MyEnum.class, mockJson, mockResolver));
//             assertTrue(ex.getMessage().contains("No enum constant"));
//         }
//     }

//     @Test
//     void newInstance_throwsNullPointerExceptionWhenJsonObjectIsNull() {
//         Resolver mockResolver = mock(Resolver.class);
//         TestableEnumClassFactory factory = new TestableEnumClassFactory("VALUE_A");
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(MyEnum.class)) {
//             assertThrows(NullPointerException.class, () -> factory.newInstance(MyEnum.class, null, mockResolver));
//         }
//     }

//     @Test
//     void newInstance_throwsWhenEnumNameIsEmptyString() {
//         JsonObject mockJson = mock(JsonObject.class);
//         Resolver mockResolver = mock(Resolver.class);
//         // Empty string is non‑null, so fromString is invoked and fails.
//         TestableEnumClassFactory factory = new TestableEnumClassFactory("");
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(MyEnum.class)) {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(MyEnum.class, mockJson, mockResolver));
//             assertTrue(ex.getMessage().contains("No enum constant"));
//         }
//     }

//     @Test
//     void newInstance_throwsWhenJsonValueIsNull() {
//         JsonObject mockJson = mock(JsonObject.class);
//         Resolver mockResolver = mock(Resolver.class);
//         TestableEnumClassFactory factory = new TestableEnumClassFactory(null);
//         // value is null
//         when(mockJson.getValue()).thenReturn(null);
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(MyEnum.class)) {
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(MyEnum.class, mockJson, mockResolver));
//             assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
//         }
//     }

//     @Test
//     void newInstance_throwsWhenJsonValueIsBoolean() {
//         JsonObject mockJson = mock(JsonObject.class);
//         Resolver mockResolver = mock(Resolver.class);
//         TestableEnumClassFactory factory = new TestableEnumClassFactory(null);
//         // Boolean value
//         when(mockJson.getValue()).thenReturn(Boolean.TRUE);
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(MyEnum.class)) {
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(MyEnum.class, mockJson, mockResolver));
//             assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
//         }
//     }

//     @Test
//     void newInstance_happyPathWhenResolverIsNull() {
//         JsonObject mockJson = mock(JsonObject.class);
//         // Resolver is null – method does not use it.
//         TestableEnumClassFactory factory = new TestableEnumClassFactory("VALUE_A");
//         try (MockedStatic<MetaUtils> meta = mockMetaUtilsForEnum(MyEnum.class)) {
//             when(mockJson.setFinishedTarget(MyEnum.VALUE_A, false)).thenReturn(MyEnum.VALUE_A);
//             Object result = factory.newInstance(MyEnum.class, mockJson, null);
//             assertSame(MyEnum.VALUE_A, result);
//             verify(mockJson).setFinishedTarget(MyEnum.VALUE_A, false);
//         }
//     }

    @Test
    void newInstance_throwsWhenClassParameterIsNull() {
        JsonObject mockJson = mock(JsonObject.class);
        Resolver mockResolver = mock(Resolver.class);
        TestableEnumClassFactory factory = new TestableEnumClassFactory("VALUE_A");
        // Mock MetaUtils to return Optional.empty for a null argument.
        try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
            meta.when(() -> MetaUtils.getClassIfEnum(null)).thenReturn(Optional.empty());
            JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(null, mockJson, mockResolver));
            assertTrue(ex.getMessage().contains("Unable to load enum"));
        }
    }
}