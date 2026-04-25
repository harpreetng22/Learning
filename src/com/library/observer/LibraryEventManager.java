package com.library.observer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class LibraryEventManager {
    private final Map<LibraryEventType, List<LibraryEventListener>> listeners;

    public LibraryEventManager() {
        listeners = new EnumMap<>(LibraryEventType.class);
        for (LibraryEventType type : LibraryEventType.values()) {
            listeners.put(type, new ArrayList<>());
        }
    }

    public void subscribe(LibraryEventType type, LibraryEventListener listener) {
        listeners.get(type).add(listener);
    }

    public void unsubscribe(LibraryEventType type, LibraryEventListener listener) {
        listeners.get(type).remove(listener);
    }

    public void notify(LibraryEvent event) {
        List<LibraryEventListener> eventListeners = listeners.get(event.getType());
        for (LibraryEventListener listener : eventListeners) {
            listener.onEvent(event);
        }
    }
}
