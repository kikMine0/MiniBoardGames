/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package xyz.rodeldev.miniboardgames.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;

public final class Reflections {
    private static String OBC_PREFIX = Bukkit.getServer().getClass().getPackage().getName();
    private static String NMS_PREFIX = "net.minecraft.server";
    private static String VERSION;
    static {
        String obcPkg = OBC_PREFIX.replace("org.bukkit.craftbukkit", "").replace(".", "");
        VERSION = obcPkg.isEmpty() ? "" : obcPkg;
    }
    private static Pattern MATCH_VARIABLE = Pattern.compile("\\{([^\\}]+)\\}");

    private Reflections() {
    }

    private static String expandVariables(String string) {
        StringBuffer stringBuffer = new StringBuffer();
        Matcher matcher = MATCH_VARIABLE.matcher(string);
        while (matcher.find()) {
            String string2;
            String string3 = matcher.group(1);
            if ("nms".equalsIgnoreCase(string3)) {
                string2 = NMS_PREFIX;
            } else if ("obc".equalsIgnoreCase(string3)) {
                string2 = OBC_PREFIX;
            } else if ("version".equalsIgnoreCase(string3)) {
                string2 = VERSION;
            } else {
                throw new IllegalArgumentException("Unknown variable: " + string3);
            }
            if (string2.length() > 0 && matcher.end() < string.length() && string.charAt(matcher.end()) != '.') {
                string2 = string2 + ".";
            }
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(string2));
        }
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static Class<?> getCanonicalClass(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new IllegalArgumentException("Cannot find " + string, classNotFoundException);
        }
    }

    public static Class<?> getClass(String string) {
        return Reflections.getCanonicalClass(Reflections.expandVariables(string));
    }

    public static ConstructorInvoker getConstructor(String string, Class<?> ... classArray) {
        return Reflections.getConstructor(Reflections.getClass(string), classArray);
    }

    public static ConstructorInvoker getConstructor(Class<?> clazz, Class<?> ... classArray) {
        for (final Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            if (!Arrays.equals(constructor.getParameterTypes(), classArray)) continue;
            constructor.setAccessible(true);
            return new ConstructorInvoker(){

                @Override
                public Object invoke(Object ... objectArray) {
                    try {
                        return constructor.newInstance(objectArray);
                    }
                    catch (Exception exception) {
                        throw new RuntimeException("Cannot invoke constructor " + constructor, exception);
                    }
                }
            };
        }
        throw new IllegalStateException(String.format("Unable to find constructor for %s (%s).", clazz, Arrays.asList(classArray)));
    }

    public static Class<?> getCraftBukkitClass(String string) {
        return Reflections.getCanonicalClass(OBC_PREFIX + "." + string);
    }

    public static <T> FieldAccessor<T> getField(Class<?> clazz, String string, Class<T> clazz2) {
        return Reflections.getField(clazz, string, clazz2, 0);
    }

    public static <T> FieldAccessor<T> getField(String string, String string2, Class<T> clazz) {
        return Reflections.getField(Reflections.getClass(string), string2, clazz, 0);
    }

    public static <T> FieldAccessor<T> getField(Class<?> clazz, Class<T> clazz2, int n) {
        return Reflections.getField(clazz, null, clazz2, n);
    }

    public static <T> FieldAccessor<T> getField(String string, Class<T> clazz, int n) {
        return Reflections.getField(Reflections.getClass(string), clazz, n);
    }

    private static <T> FieldAccessor<T> getField(Class<?> clazz, String string, Class<T> clazz2, int n) {
        for (final Field field : clazz.getDeclaredFields()) {
            if (string != null && !field.getName().equals(string) || !clazz2.isAssignableFrom(field.getType()) || n-- > 0) continue;
            field.setAccessible(true);
            return new FieldAccessor<T>(){

                @Override
                public T get(Object object) {
                    try {
                        return (T) field.get(object);
                    }
                    catch (IllegalAccessException illegalAccessException) {
                        throw new RuntimeException("Cannot access reflection.", illegalAccessException);
                    }
                }

                @Override
                public void set(Object object, Object object2) {
                    try {
                        field.set(object, object2);
                    }
                    catch (IllegalAccessException illegalAccessException) {
                        throw new RuntimeException("Cannot access reflection.", illegalAccessException);
                    }
                }

                @Override
                public boolean hasField(Object object) {
                    return field.getDeclaringClass().isAssignableFrom(object.getClass());
                }
            };
        }
        if (clazz.getSuperclass() != null) {
            return Reflections.getField(clazz.getSuperclass(), string, clazz2, n);
        }
        throw new IllegalArgumentException("Cannot find field with type " + clazz2);
    }

    public static MethodInvoker getMethod(String string, String string2, Class<?> ... classArray) {
        return Reflections.getTypedMethod(Reflections.getClass(string), string2, null, classArray);
    }

    public static MethodInvoker getMethod(Class<?> clazz, String string, Class<?> ... classArray) {
        return Reflections.getTypedMethod(clazz, string, null, classArray);
    }

    public static Method getMethodSimply(Class<?> clazz, String string) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string)) continue;
            return method;
        }
        return null;
    }

    public static Class<?> getMinecraftClass(String string) {
        return Reflections.getCanonicalClass(NMS_PREFIX + "." + string);
    }

    public static MethodInvoker getTypedMethod(Class<?> clazz, String string, Class<?> clazz2, Class<?> ... classArray) {
        for (final Method method : clazz.getDeclaredMethods()) {
            if ((string != null && !method.getName().equals(string) || clazz2 != null) && (!method.getReturnType().equals(clazz2) || !Arrays.equals(method.getParameterTypes(), classArray))) continue;
            method.setAccessible(true);
            return new MethodInvoker(){

                @Override
                public Object invoke(Object object, Object ... objectArray) {
                    try {
                        return method.invoke(object, objectArray);
                    }
                    catch (Exception exception) {
                        throw new RuntimeException("Cannot invoke method " + method, exception);
                    }
                }
            };
        }
        if (clazz.getSuperclass() != null) {
            return Reflections.getMethod(clazz.getSuperclass(), string, classArray);
        }
        throw new IllegalStateException(String.format("Unable to find method %s (%s).", string, Arrays.asList(classArray)));
    }

    @SuppressWarnings("unchecked")
    public static Class<Object> getUntypedClass(String string) {
        Class<Object> clazz = (Class<Object>) (Class<?>) Reflections.getClass(string);
        return clazz;
    }

    public static <T> T newInstance(Class<T> clazz) {
        try {
            return clazz.newInstance();
        }
        catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    public static interface ConstructorInvoker {
        public Object invoke(Object ... var1);
    }

    public static interface FieldAccessor<T> {
        public T get(Object var1);

        public void set(Object var1, Object var2);

        public boolean hasField(Object var1);
    }

    public static interface MethodInvoker {
        public Object invoke(Object var1, Object ... var2);
    }
}

