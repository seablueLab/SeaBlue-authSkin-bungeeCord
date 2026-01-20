package love.seablue.skin.authbedrockSkin;

import love.seablue.skin.config.MainConfig;
import love.seablue.skin.config.PluginBase;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.ReplaceOptions;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import org.bson.Document;
import org.geysermc.floodgate.api.FloodgateApi;
import org.geysermc.floodgate.api.player.FloodgatePlayer;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class authSkin extends PluginBase implements Listener {

    // 申明配置
    public String YGGDRASIL_BASE = "";
    public String YGGDRASIL_Host = "";
    //public String YGGDRASIL_BASE = mainConfig.getSeaskinUrl();
    // Authlib-Injector Yggdrasil 地址
    //private static final String YGGDRASIL_BASE = "http://192.168.3.14/api/yggdrasil";
    // http://192.168.3.14/api/yggdrasil    子服配置

    // MongoDB 客户端
    private MongoClient mongoClient;
    private MongoCollection<Document> customSkinData;
    private MongoCollection<Document> mojangCache;
    private MongoCollection<Document> playerData;

    @Override
    public void onPluginEnable() {
        // 确保配置已加载和验证
        if (mainConfig == null) {
            logs().error("配置未初始化！");
            return;
        }

        // 验证配置
        mainConfig.validateConfig();

        // 重新加载以确保使用正确的值
        mainConfig.reload();

        // 现在安全地获取配置值
        String skinUrl = mainConfig.getSeaskinUrl();
        String skinUrlHost = mainConfig.getSeaskinUrlHost();
        String skinDBurl = mainConfig.getSeaDBAUrl();
        String skinDBseName = mainConfig.getSeaDBabasName();
        if (skinUrl == null || skinUrl.isEmpty()) {
            logs().error("皮肤站地址未配置！使用默认值");
            mainConfig.setSeaskinUrl(MainConfig.DEFAULT_SEASKIN_URL);
            mainConfig.setSeaskinUrlHost(MainConfig.DEFAULT_SEASKIN_HOST);
            mainConfig.setSeaDBAUrl(MainConfig.DEFAULT_SEADB_DATABAS_url);
            mainConfig.setSeaDBabasName(MainConfig.DEFAULT_SEADB_DATABASE_NAME);
            skinUrl = mainConfig.getSeaskinUrl();
            skinUrlHost =  mainConfig.getSeaskinUrlHost();
            skinDBurl =   mainConfig.getSeaDBAUrl();
            skinDBseName = mainConfig.getSeaDBabasName();
        }

        YGGDRASIL_BASE = skinUrl;
        YGGDRASIL_Host =  skinUrlHost;
        logs().database("启动获得"+skinUrl);
        logs().link("皮肤站地址: " + YGGDRASIL_BASE);

        // 初始化 MongoDB 连接（固定地址）
        try {
            mongoClient = MongoClients.create(skinDBurl);
            var db = mongoClient.getDatabase(skinDBseName);
            customSkinData = db.getCollection("custom_skin_data");
            mojangCache = db.getCollection("mojang_cache");
            playerData = db.getCollection("player_data");
        } catch (Exception e) {
            logs().error("MongoDB 初始化失败", e);
        }

        ProxyServer.getInstance().getPluginManager().registerListener(this, this);
        logs().notice("*****************************************************");
        logs().notice("*      DearInk-authSkin-BungeeCord Enabled          *");
        logs().notice("*   将尝试为基岩玩家同步 Authlib-Injector 皮肤.          *");
        logs().notice("*             powered by hearxs                     *");
        logs().notice("*****************************************************");

        /*
        // 保存配置示例
        logs().info("1111111111正常："+mainConfig.getSeaskinUrl());
        logs().normal("2222222222成功："+mainConfig.getSeaskinUrl());
        logs().tip("3333333333提示："+mainConfig.getSeaskinUrl());
        logs().warnings("4444444444警告："+mainConfig.getSeaskinUrl());
        logs().notice("5555555555通知："+mainConfig.getSeaskinUrl());
        logs().link("6666666666链接："+mainConfig.getSeaskinUrl());
        logs().database("7777777777数据："+mainConfig.getSeaskinUrl());
        logs().error("8888888888失败："+mainConfig.getSeaskinUrl());
        logs().forbidden("9999999999禁止："+mainConfig.getSeaskinUrl());
        //[正常] [成功] [提示] [警告] [通知] [链接] [数据] [失败] [禁止]
        */
    }

    /**
     * 从 Seaskin API 直接获取皮肤图片 URL（单次请求）
     */
    private CompletableFuture<String> fetchSkinUrl(String playerName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String apiUrl = YGGDRASIL_Host + "/api/seaskin/profile/" + playerName;
                String response = fetchPlainText(apiUrl);
                if (response == null) {
                    logs().forbidden("API 返回空响应: " + apiUrl);
                    return null;
                }

                JsonObject json = JsonParser.parseString(response).getAsJsonObject();

                // 检查是否包含 textures 字段
                if (!json.has("textures")) {
                    logs().forbidden("API 响应中缺少 'textures' 字段: " + response);
                    return null;
                }

                String skinUrl = json.get("textures").getAsString();
                if (skinUrl == null || skinUrl.isEmpty()) {
                    logs().forbidden("'textures' 字段为空");
                    return null;
                }
                return skinUrl;

            } catch (Exception e) {
                logs().error("获取皮肤失败（Seaskin 简化 API）", e);
                return null;
            }
        });
    }

    private String fetchPlainText(String urlString) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlString))
                    .timeout(Duration.ofSeconds(5))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 ? response.body() : null;
        } catch (Exception e) {
            logs().error("HTTP 请求失败: " + urlString, e);
            return null;
        }
    }

    @EventHandler
    public void onPlayerJoin(PostLoginEvent event) {
        var player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (!FloodgateApi.getInstance().isFloodgatePlayer(uuid)) {
            return;
        }

        FloodgatePlayer fgPlayer = FloodgateApi.getInstance().getPlayer(uuid);
        if (fgPlayer == null) return;

        String playerName = player.getName();
        String dskinUrl = mainConfig.getSeaskinUrl();
        String dskinHost = mainConfig.getSeaskinUrlHost();

        // 第一步：用原有逻辑获取 skinUrl（用于日志和兼容）
        fetchSkinUrl(playerName).thenAccept(skinUrl -> {
            if (skinUrl == null) {
                logs().forbidden("未能为 " + playerName + " 获取皮肤");
                return;
            }

            // 第二步：再次请求 API，获取完整 profile（为了 value 和 signature）
            String apiUrl = YGGDRASIL_Host + "/api/seaskin/profile/" + playerName;
            String fullResponse = fetchPlainText(apiUrl);
            if (fullResponse == null) {
                logs().error("二次请求失败: " + apiUrl);
                return;
            }

            try {
                JsonObject json = JsonParser.parseString(fullResponse).getAsJsonObject();
                String value = null;
                String signature = "";
                String model = "classic"; // 默认值
                if (json.has("model")) {
                    model = json.get("model").getAsString();
                }

                if (json.has("properties") && json.get("properties").isJsonArray()) {
                    var props = json.getAsJsonArray("properties");
                    for (var elem : props) {
                        if (elem.isJsonObject()) {
                            JsonObject prop = elem.getAsJsonObject();
                            if ("textures".equals(prop.get("name").getAsString())) {
                                value = prop.has("value") ? prop.get("value").getAsString() : null;
                                signature = prop.has("signature") ? prop.get("signature").getAsString() : "";
                                break;
                            }
                        }
                    }
                }

                if (value == null) {
                    logs().forbidden("未找到 textures.value");
                    return;
                }

                logs().tip("成功获取基岩玩家 " + playerName.toLowerCase() + " 的皮肤 URL: " + skinUrl);

                String texturePath = extractTexturePath(skinUrl);

                // === 删除广播，改为写入 MongoDB ===
                String skinId = "bedrock_" + playerName.toLowerCase();
                UUID realUuid = player.getUniqueId();

                // 1. 写入 custom_skin_data
                String propertyJson = String.format(
                        "{\"value\":\"%s\",\"signature\":\"%s\"}",
                        escapeJson(value),
                        escapeJson(signature)
                );
                customSkinData.replaceOne(
                        new Document("_id", skinId),
                        new Document()
                                .append("_id", skinId)
                                .append("displayName", null)
                                .append("property", propertyJson),
                        new ReplaceOptions().upsert(true)
                );

                // 2. 写入 mojang_cache
                mojangCache.replaceOne(
                        new Document("_id", playerName.toLowerCase()),
                        new Document()
                                .append("_id", playerName.toLowerCase())
                                .append("uuid", null)
                                .append("timestamp", System.currentTimeMillis()),
                        new ReplaceOptions().upsert(true)
                );

                // 3. 写入 player_data
                String identifierJson = String.format(
                        "{\"identifier\":\"%s\",\"skinType\":\"CUSTOM\"}",
                        escapeJson(skinId)
                );
                playerData.replaceOne(
                        new Document("_id", realUuid.toString()),
                        new Document()
                                .append("_id", realUuid.toString())
                                .append("skinIdentifier", identifierJson)
                                .append("history", "")
                                .append("favourites", ""),
                        new ReplaceOptions().upsert(true)
                );

                logs().tip("已写入 SkinRestorer 兼容皮肤数据: " + skinId);


                StringBuilder msg = new StringBuilder();
                msg.append(playerName.toLowerCase()).append("\n");
                msg.append(dskinHost).append("\n");
                msg.append(dskinUrl).append("\n");
                msg.append(texturePath).append("\n");
                msg.append(value).append("\n");
                msg.append(signature).append("\n"); // 可能为空字符串
                msg.append(model);                  // 7. 模型类型：slim 或 classic
                // 主动刷新皮肤（关键！）
                // ✅ 延迟 3 秒后刷新皮肤（给 MongoDB 和子服缓冲时间）
                byte[] message = msg.toString().getBytes(StandardCharsets.UTF_8);
                ProxyServer.getInstance().getScheduler().schedule(this, () -> {
                    for (var serverInfo : ProxyServer.getInstance().getServers().values()) {
                        serverInfo.sendData("authskin:setskin", message);
                    }
                }, 10L, java.util.concurrent.TimeUnit.SECONDS);



            } catch (Exception e) {
                logs().error("解析完整 profile 失败", e);
            }
        });
    }

    /**
     * 从完整的皮肤URL中提取相对路径
     * 例如: <a href="http://localhost/textures/e36085856fb5d761a64b860fc08773b4beaa60499fdef16d341cdca2f9c84a81">...</a>
     * 转换为: /textures/e36085856fb5d761a64b860fc08773b4beaa60499fdef16d341cdca2f9c84a81
     */
    private String extractTexturePath(String fullUrl) {
        try {
            // 使用URI来解析URL
            URI uri = new URI(fullUrl);

            // 获取路径和可能的查询参数
            String path = uri.getPath();
            String query = uri.getQuery();

            // 如果有查询参数，添加到路径后面
            if (query != null && !query.isEmpty()) {
                return path + "?" + query;
            }

            return path;
        } catch (Exception e) {
            logs().error("无法解析皮肤URL: " + fullUrl,e);
            // 如果解析失败，返回原始URL
            return fullUrl;
        }
    }

    // 转义 JSON 字符串中的特殊字符
    private static String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public void onPluginDisable() {
        // Plugin shutdown logic
        if (mainConfig != null) {
            mainConfig.save();
        }
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
}