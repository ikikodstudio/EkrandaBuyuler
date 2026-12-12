package com.ikikodstudio.ekrandabuyuler.core;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Başka bir modun HUD panel alanlarını adıyla (yansıtma) okur; derleme bağımlılığı yoktur. Beklenen biçim:
 * {@code <sınıf>.<alan>.<metot>()} bir liste döndürür; her öğede {@code id() x() y() width() height() placeholder()}
 * (Ekranda Envanter: {@code EkrandaEnvanter.HUD.lastRects()}).
 * Sınıf/alan/metot bulunamaz ya da herhangi bir hata olursa oyun çökmez: bir kez uyarı yazılır, bundan sonra
 * hep boş liste döner (panel yokmuş gibi).
 */
public final class ForeignPanels {
    /** Panel alanı (GUI pikseli). {@code id}: panel kimliğinin metni (ör. "INVENTORY"). */
    public record Panel(String id, int x, int y, int width, int height) {}

    private final String className;
    private final String fieldName;
    private final String methodName;
    private final Consumer<String> warn;
    private volatile boolean failed;
    private Object holder;
    private Method list;
    private Class<?> rectClass;
    private Method[] accessors;

    public ForeignPanels(String className, String fieldName, String methodName, Consumer<String> warn) {
        this.className = className;
        this.fieldName = fieldName;
        this.methodName = methodName;
        this.warn = warn;
    }

    public boolean failed() {
        return failed;
    }

    /** Son karede çizilen paneller (yer tutucular hariç); okunamazsa boş. */
    public List<Panel> read() {
        if (failed) return List.of();
        try {
            if (list == null) {
                Class<?> owner = Class.forName(className, true, ForeignPanels.class.getClassLoader());
                holder = owner.getField(fieldName).get(null);
                list = holder.getClass().getMethod(methodName);
            }
            List<Panel> out = new ArrayList<>();
            for (Object r : (List<?>) list.invoke(holder)) {
                Method[] m = accessors(r.getClass());
                if ((boolean) m[5].invoke(r)) continue;
                out.add(new Panel(String.valueOf(m[0].invoke(r)), (int) m[1].invoke(r), (int) m[2].invoke(r),
                        (int) m[3].invoke(r), (int) m[4].invoke(r)));
            }
            return out;
        } catch (Exception | LinkageError e) {
            failed = true;
            warn.accept("Panel bilgisi okunamadı (" + className + "." + fieldName + "." + methodName + "()): " + e
                    + " — bu modun panelleri yokmuş gibi sayılıyor.");
            return List.of();
        }
    }

    private Method[] accessors(Class<?> c) throws NoSuchMethodException {
        if (c != rectClass) {
            String[] names = {"id", "x", "y", "width", "height", "placeholder"};
            Method[] m = new Method[names.length];
            for (int i = 0; i < names.length; i++) m[i] = c.getMethod(names[i]);
            accessors = m;
            rectClass = c;
        }
        return accessors;
    }
}
