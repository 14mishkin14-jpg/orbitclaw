package me.aristhena.client.friend;

import java.util.HashSet;
import java.util.Set;

public class FriendManager {
    private static final Set<String> friends = new HashSet<>();
    private static final Set<String> enemies = new HashSet<>();

    public static void addFriend(String name)    { friends.add(name.toLowerCase()); }
    public static void removeFriend(String name) { friends.remove(name.toLowerCase()); }
    public static boolean isFriend(String name)  { return friends.contains(name.toLowerCase()); }

    public static void addEnemy(String name)     { enemies.add(name.toLowerCase()); }
    public static void removeEnemy(String name)  { enemies.remove(name.toLowerCase()); }
    public static boolean isEnemy(String name)   { return enemies.contains(name.toLowerCase()); }

    public static Set<String> getFriends()       { return friends; }
    public static Set<String> getEnemies()       { return enemies; }
}