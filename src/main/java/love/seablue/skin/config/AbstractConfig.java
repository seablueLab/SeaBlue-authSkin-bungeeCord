package love.seablue.skin.config;

import love.seablue.skin.CustomLogger.CustomLogger;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public abstract class AbstractConfig {

    protected final Plugin plugin;
    protected final CustomLogger logger;
    protected Configuration config;
    protected File configFile;

    public AbstractConfig(Plugin plugin, String fileName) {
        this.plugin = plugin;
        this.logger = (CustomLogger) plugin.getLogger();
        this.configFile = new File(plugin.getDataFolder(), fileName);
        loadConfig();
    }

    protected void loadConfig() {
        if (!plugin.getDataFolder().exists()) {
            //noinspection ResultOfMethodCallIgnored
            plugin.getDataFolder().mkdirs();
        }

        boolean createdNew = false;

        if (!configFile.exists()) {
            try (InputStream in = plugin.getResourceAsStream(configFile.getName())) {
                if (in != null) {
                    // 从Jar中复制默认配置
                    Files.copy(in, configFile.toPath());
                    //logger.tip("已创建默认配置文件: " + configFile.getName());
                } else {
                    // 创建空文件
                    //noinspection ResultOfMethodCallIgnored
                    configFile.createNewFile();
                    //logger.tip("已创建空白配置文件: " + configFile.getName());
                }
                createdNew = true;
            } catch (IOException e) {
                logger.error("创建配置文件失败: " + configFile.getName(), e);
                return;
            }
        }

        try {
            // 加载配置
            config = ConfigurationProvider.getProvider(YamlConfiguration.class).load(configFile);

            // 如果是新创建的配置文件，直接设置默认值
            if (createdNew) {
                setDefaults();
                saveConfig();
                //logger.tip("已为新建配置文件设置默认值");
            } else {
                // 确保配置有默认值
                setDefaults();
                // 只有在配置有变化时才保存
                saveConfig();
            }
        } catch (IOException e) {
            logger.error("加载配置文件失败: " + configFile.getName(), e);
        }
    }

    protected void saveConfig() {
        try {
            ConfigurationProvider.getProvider(YamlConfiguration.class).save(config, configFile);
        } catch (IOException e) {
            logger.error("保存配置文件失败: " + configFile.getName(), e);
        }
    }

    public void reloadConfig() {
        loadConfig();
        //logger.tip("配置文件已重新加载");
    }

    public void save() {
        saveConfig();
    }

    protected abstract void setDefaults();

    public Configuration getConfig() {
        return config;
    }

    public CustomLogger getLogger() {
        return logger;
    }
}