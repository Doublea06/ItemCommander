package d06.itemcom;

import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

public class Config {
    public static ConfigClassHandler<Config> HANDLER = getHandler();

    public static ConfigClassHandler<Config> getHandler() {
        ConfigClassHandler<Config> handler = ConfigClassHandler.createBuilder(Config.class)
                .id(Identifier.of(ItemCommander.MOD_ID, "itemcom_config"))
                .serializer(config -> GsonConfigSerializerBuilder.create(config)
                        .setPath(FabricLoader.getInstance().getConfigDir().resolve(ItemCommander.MOD_ID + ".json5"))
                        .setJson5(true)
                        .build())
                .build();

        handler.load();
        return handler;
    }


    @SerialEntry
    public int itemsTickFrequency = 1;
}
