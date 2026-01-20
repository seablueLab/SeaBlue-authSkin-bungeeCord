package love.seablue.skin.config;

import net.md_5.bungee.config.Configuration;

public interface InterfaceConfig {

    void load();

    void save();

    void reload();

    Configuration getConfiguration();

    String getString(String path);

    String getString(String path, String defaultValue);

    int getInt(String path);

    int getInt(String path, int defaultValue);

    boolean getBoolean(String path);

    boolean getBoolean(String path, boolean defaultValue);

    double getDouble(String path);

    double getDouble(String path, double defaultValue);

    void set(String path, Object value);
}