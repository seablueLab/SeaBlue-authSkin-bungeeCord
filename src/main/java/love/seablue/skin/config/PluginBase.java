package love.seablue.skin.config;

import love.seablue.skin.CustomLogger.CustomLogger;
import net.md_5.bungee.api.plugin.Plugin;

import java.util.logging.Handler;
import java.util.logging.Logger;
import java.lang.reflect.Field;

public abstract class PluginBase extends Plugin {

    protected MainConfig mainConfig;
    private CustomLogger customLogger;
    private Logger originalLogger; // 保存原始logger

    public abstract void onPluginEnable();
    public abstract void onPluginDisable();

    @Override
    public final void onEnable() {
        // 保存原始logger
        originalLogger = super.getLogger();

        // 创建并设置自定义logger
        customLogger = createCustomLogger();

        // 完全替换Plugin内部的logger
        replacePluginLogger();

        // 禁用原始logger的输出
        disableOriginalLogger();

        // 继续初始化
        //logs().info("插件启动中...");
        initConfig();

        try {
            onPluginEnable();
            //logs().info("插件启用完成");
        } catch (Exception e) {
            logs().error("插件启用失败", e);
            throw e;
        }
    }

    private CustomLogger createCustomLogger() {
        CustomLogger logger = new CustomLogger(this.getDescription().getName());

        // 关键：完全禁用父级处理
        logger.setUseParentHandlers(false);

        // 设置级别为ALL
        logger.setLevel(java.util.logging.Level.ALL);

        return logger;
    }

    private void replacePluginLogger() {
        try {
            Field loggerField = Plugin.class.getDeclaredField("logger");
            loggerField.setAccessible(true);
            loggerField.set(this, customLogger);
        } catch (Exception e) {
            // 如果反射失败，至少确保我们的方法返回customLogger
            System.out.println("警告：无法通过反射替换logger，但自定义方法可用");
        }
    }

    private void disableOriginalLogger() {
        // 禁用原始logger的所有Handler
        originalLogger.setUseParentHandlers(false);
        Handler[] handlers = originalLogger.getHandlers();
        for (Handler h : handlers) {
            originalLogger.removeHandler(h);
        }
        originalLogger.setLevel(java.util.logging.Level.OFF);
    }

    // 返回CustomLogger
    public CustomLogger logs() {
        return customLogger;
    }

    // 重写getLogger，返回CustomLogger
    @Override
    public Logger getLogger() {
        return customLogger != null ? customLogger : super.getLogger();
    }

    // 其他方法保持不变...
    private void initConfig() {
        try {
            //logs().info("正在初始化配置...");
            mainConfig = new MainConfig(this);
            mainConfig.load();
            //logs().info("配置初始化完成");
        } catch (Exception e) {
            logs().error("配置初始化失败", e);
            throw new RuntimeException("配置初始化失败", e);
        }
    }

    @Override
    public final void onDisable() {
        try {
            onPluginDisable();
        } catch (Exception e) {
            logs().error("插件禁用时发生错误", e);
        }

        if (mainConfig != null) {
            mainConfig.save();
            //logs().info("配置已保存");
        }

        logs().info("插件已禁用");
    }

    public MainConfig getMainConfig() {
        return mainConfig;
    }

    public void reloadPluginConfig() {
        logs().tip("重新加载插件配置...");
        if (mainConfig != null) {
            mainConfig.reload();
        }
        logs().notice("插件配置重新加载完成");
    }
}