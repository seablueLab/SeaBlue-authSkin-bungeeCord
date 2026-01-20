package love.seablue.skin.config;

import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;

public class MainConfig extends AbstractConfig implements InterfaceConfig {

    // 配置路径常量
    public static final String SEASKIN_URL = "Seaskin.url";
    public static final String SEASKIN_HOST = "Seaskin.host";
    public static final String SEADB_DATABAS_url = "Seaskin.db.url";
    public static final String SEADB_DATABASE_NAME = "Seaskin.db.DatabaseName";
    public static final String VERSION = "version";

    // 默认值
    public static final String DEFAULT_SEASKIN_URL = "https://skin.seablue.love/api/yggdrasil";
    public static final String DEFAULT_SEASKIN_HOST = "https://skin.seablue.love";
    public static final String DEFAULT_SEADB_DATABAS_url = "mongodb://localhost:2020";
    public static final String DEFAULT_SEADB_DATABASE_NAME = "skinsrestorer";
    public static final String DEFAULT_VERSION = "1.0.1";

    public MainConfig(Plugin plugin) {
        super(plugin, "config.yml");
    }

    @Override
    protected void setDefaults() {
        // 获取默认配置
        Configuration defaultConfig = new Configuration();

        // 设置所有默认值
        defaultConfig.set(SEADB_DATABAS_url, DEFAULT_SEADB_DATABAS_url);
        defaultConfig.set(SEADB_DATABASE_NAME, DEFAULT_SEADB_DATABASE_NAME);
        defaultConfig.set(SEASKIN_URL, DEFAULT_SEASKIN_URL);
        defaultConfig.set(SEASKIN_HOST, DEFAULT_SEASKIN_HOST);
        defaultConfig.set(VERSION, DEFAULT_VERSION);

        // 使用BungeeCord的配置合并功能，确保所有路径都有值
        config = mergeConfigs(defaultConfig, config);
    }

    /**
     * 合并配置，确保所有默认值都存在
     */
    private Configuration mergeConfigs(Configuration defaults, Configuration current) {
        // 遍历所有默认路径
        for (String key : defaults.getKeys()) {
            // 如果当前配置中没有该键，或者值为空/无效，则使用默认值
            if (!current.contains(key) ||
                    current.get(key) == null ||
                    (current.get(key) instanceof String && ((String)current.get(key)).trim().isEmpty())) {
                current.set(key, defaults.get(key));
            }
        }
        return current;
    }

    @Override
    public void load() {
        loadConfig();
    }

    @Override
    public void reload() {
        reloadConfig();
    }

    @Override
    public Configuration getConfiguration() {
        return config;
    }

    @Override
    public String getString(String path) {
        return config.getString(path);
    }

    @Override
    public String getString(String path, String defaultValue) {
        String value = config.getString(path);
        return (value == null || value.trim().isEmpty()) ? defaultValue : value;
    }

    @Override
    public int getInt(String path) {
        return config.getInt(path);
    }

    @Override
    public int getInt(String path, int defaultValue) {
        return config.getInt(path, defaultValue);
    }

    @Override
    public boolean getBoolean(String path) {
        return config.getBoolean(path);
    }

    @Override
    public boolean getBoolean(String path, boolean defaultValue) {
        return config.getBoolean(path, defaultValue);
    }

    @Override
    public double getDouble(String path) {
        return config.getDouble(path);
    }

    @Override
    public double getDouble(String path, double defaultValue) {
        return config.getDouble(path, defaultValue);
    }

    @Override
    public void set(String path, Object value) {
        config.set(path, value);
        save();
    }

    // 具体配置项的getter方法 - 增加空值检查
    public String getSeaDBAUrl() {
        String url = getString(SEADB_DATABAS_url, DEFAULT_SEADB_DATABAS_url);
        if (url == null || url.trim().isEmpty()) {
            setSeaskinUrl(DEFAULT_SEADB_DATABAS_url);
            return DEFAULT_SEADB_DATABAS_url;
        }
        return url;
    }

    // 具体配置项的getter方法 - 增加空值检查
    public String getSeaDBabasName() {
        String Name = getString(SEADB_DATABASE_NAME, DEFAULT_SEADB_DATABASE_NAME);
        if (Name == null || Name.trim().isEmpty()) {
            setSeaskinUrl(DEFAULT_SEADB_DATABASE_NAME);
            return DEFAULT_SEADB_DATABASE_NAME;
        }
        return Name;
    }

    // 具体配置项的getter方法 - 增加空值检查
    public String getSeaskinUrl() {
        String url = getString(SEASKIN_URL, DEFAULT_SEASKIN_URL);
        if (url == null || url.trim().isEmpty()) {
            setSeaskinUrl(DEFAULT_SEASKIN_URL);
            return DEFAULT_SEASKIN_URL;
        }
        return url;
    }
    // 具体配置项的getter方法 - 增加空值检查
    public String getSeaskinUrlHost() {
        String url = getString(SEASKIN_HOST, DEFAULT_SEASKIN_HOST);
        if (url == null || url.trim().isEmpty()) {
            setSeaskinUrl(DEFAULT_SEASKIN_HOST);
            return DEFAULT_SEASKIN_HOST;
        }
        return url;
    }

    public String getVersion() {
        String version = getString(VERSION, DEFAULT_VERSION);
        if (version == null || version.trim().isEmpty()) {
            setVersion(DEFAULT_VERSION);
            return DEFAULT_VERSION;
        }
        return version;
    }

    // 具体配置项的setter方法
    public void setSeaDBAUrl(String url) {
        set(SEADB_DATABAS_url, url != null ? url : DEFAULT_SEADB_DATABAS_url);
    }
    // 具体配置项的setter方法
    public void setSeaDBabasName(String url) {
        set(SEADB_DATABASE_NAME, url != null ? url : DEFAULT_SEADB_DATABASE_NAME);
    }

    // 具体配置项的setter方法
    public void setSeaskinUrl(String url) {
        set(SEASKIN_URL, url != null ? url : DEFAULT_SEASKIN_URL);
    }

    // 具体配置项的setter方法
    public void setSeaskinUrlHost(String url) {
        set(SEASKIN_HOST, url != null ? url : DEFAULT_SEASKIN_HOST);
    }

    public void setVersion(String version) {
        set(VERSION, version != null ? version : DEFAULT_VERSION);
    }

    // 验证配置方法
    public boolean validateConfig() {
        //logger.tip("开始验证配置文件...");

        // 检查并修复每个配置项
        boolean isValid = true;

        String skinUrl = getSeaskinUrl();
        if (skinUrl == null || skinUrl.trim().isEmpty()) {
            logger.warning("Seaskin 链接为空，使用默认值");
            setSeaskinUrl(DEFAULT_SEASKIN_URL);
            setSeaskinUrlHost(DEFAULT_SEASKIN_HOST);
            isValid = false;
        } else if (!skinUrl.startsWith("http://") && !skinUrl.startsWith("https://")) {
            logger.warning("Seaskin 链接格式不正确，添加 http:// 前缀");
            setSeaskinUrl("http://" + skinUrl);
            setSeaskinUrlHost("http://" + skinUrl);

            skinUrl = getSeaskinUrl();
        }

        if (getVersion().trim().isEmpty()) {
            logger.warning("版本号为空，使用默认值");
            setVersion(DEFAULT_VERSION);
            isValid = false;
        }

        if (getSeaDBAUrl().trim().isEmpty()) {
            logger.warning("数据库连接为空，使用默认值");
            setSeaDBAUrl(DEFAULT_SEADB_DATABAS_url);
            isValid = false;
        }

        if (getSeaDBabasName().trim().isEmpty()) {
            logger.warning("数据库名字为空，使用默认值");
            setSeaDBabasName(DEFAULT_SEADB_DATABASE_NAME);
            isValid = false;
        }

        //noinspection StatementWithEmptyBody
        if (isValid) {
            //logger.notice("配置文件验证完成");
        } else {
            logger.notice("配置文件已修复并验证完成");
        }
        return isValid;
    }

    /**
     * 新增方法：强制重新应用默认值
     */
    public void resetToDefaults() {
        config.set(SEASKIN_URL, DEFAULT_SEASKIN_URL);
        config.set(SEASKIN_HOST, DEFAULT_SEASKIN_HOST);
        config.set(VERSION, DEFAULT_VERSION);
        config.set(SEADB_DATABAS_url, DEFAULT_SEADB_DATABAS_url);
        config.set(SEADB_DATABASE_NAME, DEFAULT_SEADB_DATABASE_NAME);
        save();
        logger.notice("配置已重置为默认值");
    }
}