package com.ktndlc.client.module;

public enum Category {
    COMBAT("Combat"), MOVEMENT("Movement"), PLAYER("Player"), RENDER("Render"), WORLD("World"), MISC("Misc"), HUD("HUD"), CLIENT("Client");
    private final String title;
    Category(String title) { this.title = title; }
    public String title() { return title; }
}
