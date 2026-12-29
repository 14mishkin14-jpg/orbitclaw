package me.aristhena.client.event;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class EventBus {

    private final Map<Class<?>, List<MethodData>> registry = new ConcurrentHashMap<>();

    public void register(Object listener) {
        for (Method m : listener.getClass().getDeclaredMethods()) {
            if (m.isAnnotationPresent(EventTarget.class) && m.getParameterCount() == 1) {
                Class<?> evType = m.getParameterTypes()[0];
                registry.computeIfAbsent(evType, k -> new ArrayList<>())
                        .add(new MethodData(listener, m));
                m.setAccessible(true);
            }
        }
    }

    public void unregister(Object listener) {
        for (List<MethodData> list : registry.values())
            list.removeIf(d -> d.listener == listener);
    }

    public void post(Object event) {
        List<MethodData> handlers = registry.get(event.getClass());
        if (handlers == null) return;
        for (MethodData d : handlers) {
            try { d.method.invoke(d.listener, event); }
            catch (Exception e) { e.printStackTrace(); }
        }
    }

    private static class MethodData {
        final Object listener;
        final Method method;
        MethodData(Object l, Method m) { listener = l; method = m; }
    }
}