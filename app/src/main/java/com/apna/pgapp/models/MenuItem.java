package com.apna.pgapp.models;

public class MenuItem {
    private int iconResId;
    private String title;
    private Class<?> targetActivity;

    public MenuItem(int iconResId, String title, Class<?> targetActivity) {
        this.iconResId = iconResId;
        this.title = title;
        this.targetActivity = targetActivity;
    }

    public int getIconResId() { return iconResId; }
    public String getTitle() { return title; }
    public Class<?> getTargetActivity() { return targetActivity; }
}
