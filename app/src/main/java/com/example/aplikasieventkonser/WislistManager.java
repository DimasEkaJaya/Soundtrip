package com.example.aplikasieventkonser;
import java.util.ArrayList;
import java.util.List;

public class WislistManager {
    private static WislistManager instance;
    private List<Event> savedEvents = new ArrayList<>();

    public static WislistManager getInstance() {
        if (instance == null) instance = new WislistManager();
        return instance;
    }

    public List<Event> getSavedEvents() { return savedEvents; }
    public void addEvent(Event e) { savedEvents.add(e); }
    public void removeEvent(Event e) { savedEvents.remove(e); }
}