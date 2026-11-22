import com.cedarsoftware.io.reflect.Injector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MethodInjectorFactory_createInjector_Test {

//     private MethodInjectorFactory factory;

    class Dummy {

        public String value;
    }

//     class Dummy {

        public int count;
    }

    class Sample {

        private boolean active;
    }

//     class Sample {

        private double salary;
    }

//     class Sample {

        private String title;
    }

    class Other {
    }

//     class Sample {

        private String title;
    }

//     class Dummy {

        public String value;

        public int count;
    }

//     class Sample {

        private boolean active;

        private double salary;

        private String title;
    }

//     class Other {
    }

//     class Dummy {

        public String value;
    }

//     class Dummy {

        public int count;
    }

//     class Sample {

        private boolean active;
    }

//     class Sample {

        private double salary;
    }

//     class Sample {

        private String title;
    }

//     class Other {
    }

//     class Sample {

        private String title;
    }

    // no fields needed
    @BeforeEach
    void setupBeforeEach() {
//         factory = new MethodInjectorFactory();
    }

    /**
     * Helper that mimics the typical JavaBean setter naming convention:
     * "set" + capitalized field name.
     */
    private static String expectedSetterName(String fieldName) {
        if ((fieldName == null) || fieldName.isEmpty()) {
            return "set";
        }
        return ("set" + Character.toUpperCase(fieldName.charAt(0))) + fieldName.substring(1);
    }

    @Test
    void createInjector_usesMappingWhenPresent() throws Exception {
        // ----- given ---------------------------------------------------------
        class Dummy {

            public String value;
        }
        Field field = Dummy.class.getDeclaredField("value");
        String uniqueName = "unique-1";
        // nonStandardNames contains a custom method name for the field
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> classMap = new HashMap<>();
        classMap.put("value", "customSetter");
        nonStandardNames.put(Dummy.class, classMap);
        Injector expectedInjector = mock(Injector.class);
        // ----- when ----------------------------------------------------------
        try (MockedStatic<Injector> mockedInjector = mockStatic(Injector.class)) {
            mockedInjector.when(() -> Injector.create(field, "customSetter", uniqueName)).thenReturn(expectedInjector);
            Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
            // ----- then ------------------------------------------------------
            assertSame(expectedInjector, actual, "Injector returned should be the mocked instance");
            mockedInjector.verify(() -> Injector.create(field, "customSetter", uniqueName), times(1));
        }
    }

    @Test
    void createInjector_usesDefaultSetterWhenNoMapping() throws Exception {
        // ----- given ---------------------------------------------------------
        class Dummy {

            public int count;
        }
        Field field = Dummy.class.getDeclaredField("count");
        String uniqueName = "unique-2";
        // empty nonStandardNames map – no custom mapping present
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        String expectedMethod = expectedSetterName(field.getName());
        Injector expectedInjector = mock(Injector.class);
        // ----- when ----------------------------------------------------------
        try (MockedStatic<Injector> mockedInjector = mockStatic(Injector.class)) {
            mockedInjector.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expectedInjector);
            Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
            // ----- then ------------------------------------------------------
            assertSame(expectedInjector, actual, "Injector should be created with default setter name");
            mockedInjector.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
        }
    }

    @Test
    void createInjector_nullNonStandardNames_usesDefaultSetter() throws Exception {
        // ----- given ---------------------------------------------------------
        class Sample {

            private boolean active;
        }
        Field field = Sample.class.getDeclaredField("active");
        String uniqueName = "uid-nullMap";
        // nonStandardNames is null – should be treated as empty
        Map<Class<?>, Map<String, String>> nonStandardNames = null;
        String expectedMethod = expectedSetterName(field.getName());
        Injector expectedInjector = mock(Injector.class);
        // ----- when ----------------------------------------------------------
        try (MockedStatic<Injector> mockedInjector = mockStatic(Injector.class)) {
            mockedInjector.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expectedInjector);
            Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
            // ----- then ------------------------------------------------------
            assertSame(expectedInjector, actual, "Default setter should be used when map is null");
            mockedInjector.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
        }
    }

    @Test
    void createInjector_nullField_throwsNullPointerException() {
        // ----- given ---------------------------------------------------------
        Field field = null;
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        String uniqueName = "any";
        // ----- when & then --------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.createInjector(field, nonStandardNames, uniqueName), "Passing a null Field must result in NullPointerException");
    }

    @Test
    void createInjector_emptyUniqueName_stillCreatesInjector() throws Exception {
        // ----- given ---------------------------------------------------------
        class Sample {

            private double salary;
        }
        Field field = Sample.class.getDeclaredField("salary");
        // empty string
        String uniqueName = "";
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        String expectedMethod = expectedSetterName(field.getName());
        Injector expectedInjector = mock(Injector.class);
        // ----- when ----------------------------------------------------------
        try (MockedStatic<Injector> mockedInjector = mockStatic(Injector.class)) {
            mockedInjector.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expectedInjector);
            Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
            // ----- then ------------------------------------------------------
            assertSame(expectedInjector, actual, "Injector should be created even with empty uniqueName");
            mockedInjector.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
        }
    }

    @Test
    void createInjector_mappingForDifferentClass_usesDefaultSetter() throws Exception {
        // ----- given ---------------------------------------------------------
        class Sample {

            private String title;
        }
        // no fields needed
        class Other {
        }
        Field field = Sample.class.getDeclaredField("title");
        String uniqueName = "uid-diffClass";
        // Mapping exists but for Other.class, not Sample.class
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> otherMap = new HashMap<>();
        otherMap.put("title", "setCustomTitle");
        nonStandardNames.put(Other.class, otherMap);
        // should be "setTitle"
        String expectedMethod = expectedSetterName(field.getName());
        Injector expectedInjector = mock(Injector.class);
        // ----- when ----------------------------------------------------------
        try (MockedStatic<Injector> mockedInjector = mockStatic(Injector.class)) {
            mockedInjector.when(() -> Injector.create(field, expectedMethod, uniqueName)).thenReturn(expectedInjector);
            Injector actual = factory.createInjector(field, nonStandardNames, uniqueName);
            // ----- then ------------------------------------------------------
            assertSame(expectedInjector, actual, "Mapping for another class must be ignored");
            mockedInjector.verify(() -> Injector.create(field, expectedMethod, uniqueName), times(1));
        }
    }

    @Test
    void createInjector_nullUniqueName_propagatesNullPointerException() throws Exception {
        // ----- given ---------------------------------------------------------
        class Sample {

            private String title;
        }
        Field field = Sample.class.getDeclaredField("title");
        // null unique name
        String uniqueName = null;
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        String expectedMethod = expectedSetterName(field.getName());
        // Mock Injector.create to throw NPE when uniqueName is null
        try (MockedStatic<Injector> mockedInjector = mockStatic(Injector.class)) {
            mockedInjector.when(() -> Injector.create(field, expectedMethod, null)).thenThrow(new NullPointerException("uniqueName is null"));
            // ----- when & then ------------------------------------------------
            NullPointerException ex = assertThrows(NullPointerException.class, () -> factory.createInjector(field, nonStandardNames, uniqueName), "Null uniqueName should result in NullPointerException from Injector.create");
            assertEquals("uniqueName is null", ex.getMessage());
            mockedInjector.verify(() -> Injector.create(field, expectedMethod, null), times(1));
        }
    }
}