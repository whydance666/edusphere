package com.edusphere.enums;

/** Роли представлены enum, а не иерархией классов — так проще и безопаснее для Spring Security. */
public enum Role {
    STUDENT("Студент"),
    TEACHER("Преподаватель"),
    ADMIN("Администратор");

    private final String displayName;

    Role(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
