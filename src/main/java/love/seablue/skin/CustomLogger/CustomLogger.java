package love.seablue.skin.CustomLogger;

import java.util.logging.ConsoleHandler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.logging.Handler;

//[正常] [成功] [提示] [警告] [通知] [链接] [数据] [失败] [禁止]
public class CustomLogger extends Logger {
    private final String pluginName;

    // 颜色代码
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[38;5;28m";
    private static final String DARK_GREEN = "\u001B[38;5;22m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[38;5;214m";
    private static final String ORANGE = "\u001B[38;5;130m";
    private static final String FONST = "\u001B[38;5;245m";
    private static final String BLUE = "\u001B[34m";
    private static final String PURPLE = "\u001B[35m";
    private static final String RED = "\u001B[31m";
    private static final String DARK_RED = "\u001B[38;5;88m";

    public CustomLogger(String pluginName) {
        super(pluginName, null);
        this.pluginName = pluginName;

        // 完全禁用父类Handler
        this.setUseParentHandlers(false);

        // 移除所有默认Handler
        Handler[] handlers = this.getHandlers();
        for (Handler h : handlers) {
            this.removeHandler(h);
        }

        // 创建完全自定义的Handler
        ConsoleHandler customHandler = new ConsoleHandler() {
            @Override
            public void publish(LogRecord record) {
                if (isLoggable(record)) {
                    String formatted = formatCustom(record);
                    System.out.print(formatted);
                }
            }
        };

        customHandler.setLevel(Level.ALL);
        this.addHandler(customHandler);
        this.setLevel(Level.ALL);
    }

    @Override
    public void log(LogRecord record) {
        for (Handler handler : getHandlers()) {
            handler.publish(record);
        }
    }

    @Override
    public void log(Level level, String msg) {
        LogRecord record = new LogRecord(level, msg);
        log(record);
    }

    @Override
    public void log(Level level, String msg, Object param1) {
        LogRecord record = new LogRecord(level, msg);
        record.setParameters(new Object[]{param1});
        log(record);
    }

    // 修复格式方法
    private String formatCustom(LogRecord record) {
        String message = record.getMessage();
        String customLevel = "";
        String color = RESET;

        // 检查消息前缀并处理
        if (message.startsWith("正常 ")) {
            customLevel = "正常";
            color = GREEN;
            message = message.substring(3); // "正常 " 是3个字符（注意有空格）
        } else if (message.startsWith("通知 ")) {
            customLevel = "通知";
            color = CYAN;
            message = message.substring(3); // "通知 " 是3个字符
        } else if (message.startsWith("提示 ")) {
            customLevel = "提示";
            color = YELLOW;
            message = message.substring(3); // "提示 " 是3个字符
        } else if (message.startsWith("警告 ")) {
            customLevel = "警告";
            color = ORANGE;
            message = message.substring(3); // "警告 " 是3个字符
        } else if (message.startsWith("成功 ")) {
            customLevel = "成功";
            color = DARK_GREEN;
            message = message.substring(3); // "成功 " 是3个字符
        } else if (message.startsWith("链接 ")) {
            customLevel = "链接";
            color = BLUE;
            message = message.substring(3); // "链接 " 是3个字符
        } else if (message.startsWith("数据 ")) {
            customLevel = "数据";
            color = PURPLE;
            message = message.substring(3); // "数据 " 是3个字符
        } else if (message.startsWith("失败 ")) {
            customLevel = "失败";
            color = RED;
            message = message.substring(3); // "失败 " 是3个字符
        } else if (message.startsWith("禁止 ")) {
            customLevel = "禁止";
            color = DARK_RED;
            message = message.substring(3); // "禁止 " 是3个字符
        } else {
            // 如果没有识别到前缀，默认为正常级别
            customLevel = "正常";
            color = GREEN;
        }

        // 修复：在"<"前添加空格，并使用正确的插件名格式
        return String.format("%s <%s> [%s]:%s %s%s%s",
                color,
                pluginName,  // 这里直接使用传入的插件名称
                customLevel,
                RESET,
                FONST,
                message.trim(),  // 清理多余空格
                RESET);
    }

    // 你的自定义方法保持不变
    public void info(String msg) {
        log(Level.INFO, "正常 " + msg);
    }

    public void notice(String msg) {
        log(Level.INFO, "通知 " + msg);
    }

    public void warnings(String msg) {
        log(Level.INFO, "警告 " + msg);
    }

    public void tip(String msg) {
        log(Level.INFO, "提示 " + msg);
    }

    public void normal(String msg) {
        log(Level.INFO, "成功 " + msg);
    }

    public void link(String msg) {
        log(Level.INFO, "链接 " + msg);
    }

    public void database(String msg) {
        log(Level.INFO, "数据 " + msg);
    }

    public void error(String msg) {
        log(Level.INFO, "失败 " + msg);
    }

    public void error(String msg, Throwable throwable) {
        log(Level.INFO, "失败 " + msg);
        if (throwable != null) {
            throwable.printStackTrace(System.out);
        }
    }

    public void forbidden(String msg) {
        log(Level.INFO, "禁止 " + msg);
    }

    // 带格式化的方法
    public void info(String format, Object... args) {
        info(String.format(format, args));
    }

    public void notice(String format, Object... args) {
        notice(String.format(format, args));
    }

    public void tip(String format, Object... args) {
        tip(String.format(format, args));
    }

    public void warnings(String format, Object... args) {
        warnings(String.format(format, args));
    }

    public void normal(String format, Object... args) {
        normal(String.format(format, args));
    }

    public void link(String format, Object... args) {
        link(String.format(format, args));
    }

    public void database(String format, Object... args) {
        database(String.format(format, args));
    }

    public void error(String format, Object... args) {
        error(String.format(format, args));
    }

    public void forbidden(String format, Object... args) {
        forbidden(String.format(format, args));
    }
}