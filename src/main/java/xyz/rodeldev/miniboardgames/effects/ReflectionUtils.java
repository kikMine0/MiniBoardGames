package xyz.rodeldev.miniboardgames.effects;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal reflection utilities retained for backward compatibility.
 * NMS versioned package resolution has been removed for Paper 1.21 compatibility.
 */
public final class ReflectionUtils {
    private ReflectionUtils() {
    }

    public static Constructor<?> getConstructor(Class<?> clazz, Class<?>... parameterTypes) {
        Class<?>[] primitiveTypes = DataType.getPrimitive(parameterTypes);
        for (Constructor<?> constructor : clazz.getConstructors()) {
            if (!DataType.compare(DataType.getPrimitive(constructor.getParameterTypes()), primitiveTypes)) continue;
            return constructor;
        }
        throw new RuntimeException("There is no such constructor in this class with the specified parameter types");
    }

    public static Method getMethod(Class<?> clazz, String name, Class<?>... parameterTypes) {
        Class<?>[] primitiveTypes = DataType.getPrimitive(parameterTypes);
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(name) || !DataType.compare(DataType.getPrimitive(method.getParameterTypes()), primitiveTypes)) continue;
            return method;
        }
        throw new RuntimeException("There is no such method in this class with the specified name and parameter types");
    }

    public static Field getField(Class<?> clazz, boolean declared, String name) throws NoSuchFieldException {
        Field field = declared ? clazz.getDeclaredField(name) : clazz.getField(name);
        field.setAccessible(true);
        return field;
    }

    public static void setValue(Object object, boolean declared, String fieldName, Object value) throws Exception {
        getField(object.getClass(), declared, fieldName).set(object, value);
    }

    public static Object getValue(Object object, boolean declared, String fieldName) throws Exception {
        return getField(object.getClass(), declared, fieldName).get(object);
    }

    public static enum DataType {
        BYTE(Byte.TYPE, Byte.class),
        SHORT(Short.TYPE, Short.class),
        INTEGER(Integer.TYPE, Integer.class),
        LONG(Long.TYPE, Long.class),
        CHARACTER(Character.TYPE, Character.class),
        FLOAT(Float.TYPE, Float.class),
        DOUBLE(Double.TYPE, Double.class),
        BOOLEAN(Boolean.TYPE, Boolean.class);

        private static final Map<Class<?>, DataType> CLASS_MAP;
        private final Class<?> primitive;
        private final Class<?> reference;

        private DataType(Class<?> primitive, Class<?> reference) {
            this.primitive = primitive;
            this.reference = reference;
        }

        public Class<?> getPrimitive() {
            return this.primitive;
        }

        public Class<?> getReference() {
            return this.reference;
        }

        public static DataType fromClass(Class<?> clazz) {
            return CLASS_MAP.get(clazz);
        }

        public static Class<?> getPrimitive(Class<?> clazz) {
            DataType type = fromClass(clazz);
            return type == null ? clazz : type.getPrimitive();
        }

        public static Class<?>[] getPrimitive(Class<?>[] classes) {
            int length = classes == null ? 0 : classes.length;
            Class<?>[] result = new Class[length];
            for (int i = 0; i < length; i++) {
                result[i] = getPrimitive(classes[i]);
            }
            return result;
        }

        public static Class<?>[] getPrimitive(Object[] objects) {
            int length = objects == null ? 0 : objects.length;
            Class<?>[] result = new Class[length];
            for (int i = 0; i < length; i++) {
                result[i] = getPrimitive(objects[i].getClass());
            }
            return result;
        }

        public static boolean compare(Class<?>[] primary, Class<?>[] secondary) {
            if (primary == null || secondary == null || primary.length != secondary.length) {
                return false;
            }
            for (int i = 0; i < primary.length; i++) {
                if (primary[i].equals(secondary[i]) || primary[i].isAssignableFrom(secondary[i])) continue;
                return false;
            }
            return true;
        }

        static {
            CLASS_MAP = new HashMap<>();
            for (DataType type : values()) {
                CLASS_MAP.put(type.primitive, type);
                CLASS_MAP.put(type.reference, type);
            }
        }
    }

    public static enum PackageType {
        MINECRAFT_SERVER("net.minecraft.server"),
        CRAFTBUKKIT("org.bukkit.craftbukkit");

        private final String path;

        private PackageType(String path) {
            this.path = path;
        }

        public String getPath() {
            return this.path;
        }

        public Class<?> getClass(String className) {
            try {
                return Class.forName(this.path + "." + className);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("Class not found: " + this.path + "." + className, e);
            }
        }

        @Override
        public String toString() {
            return this.path;
        }

        /**
         * Returns a safe default server version string.
         * Paper 1.21 no longer uses versioned packages, so this returns a fixed value.
         */
        public static String getServerVersion() {
            return "v1_21_R1";
        }

        /**
         * Returns the major version number as a string.
         * Returns "21" for Paper 1.21 compatibility.
         */
        public static String getVersionNumber() {
            return "21";
        }
    }
}
