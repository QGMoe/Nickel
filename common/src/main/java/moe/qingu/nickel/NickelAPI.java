/*
 * Copyright 2025 QiguaiAAAA
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * 版权所有 2025 QiguaiAAAA
 * 根据Apache许可证第2.0版（“本许可证”）许可；
 * 除非符合本许可证的规定，否则你不得使用此文件。
 * 你可以在此获取本许可证的副本：
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * 除非所适用法律要求或经书面同意，在本许可证下分发的软件是“按原样”分发的，
 * 没有任何形式的担保或条件，不论明示或默示。
 * 请查阅本许可证了解有关本许可证下许可和限制的具体要求。
 * 中文译文来自开放原子开源基金会，非官方译文，如有疑议请以英文原文为准
 */

package moe.qingu.nickel;

import moe.qingu.nickel.nbt.operation.SNBTOperations;
import moe.qingu.nickel.nbt.path.method.NBTPathMethods;
import moe.qingu.nickel.mc.network.PackageNBTInfo;
import moe.qingu.nickel.mc.network.PacketSuggestionReminder;
import moe.qingu.nickel.text.i18n.I18nProvider;
import moe.qingu.nickel.mc.text.i18n.McClientI18nProvider;
import moe.qingu.nickel.mc.text.i18n.McServerI18nProvider;
import moe.qingu.nickel.util.NickelEnvironment;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.common.versioning.VersionParser;
import net.minecraftforge.fml.common.versioning.VersionRange;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nonnull;
import java.util.Map;

@Mod(modid = NickelAPI.MODID,name = NickelAPI.NAME,version = NickelAPI.VERSION_NAME)
public final class NickelAPI{
    public final static long VERSION_ID = 3;
    public final static String VERSION_NAME = "0.2.0-alpha.1";
    public final static String MODID = "nickelapi";
    public final static String NAME = "NickelAPI";
    public final static Logger LOGGER = LogManager.getLogger(NAME);
    public final static SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(MODID+":network");
    public final static VersionRange ACCEPT_REMOTE_VERSION = VersionParser.parseRange(versionRangeOf("0.2.0-alpha.1",VERSION_NAME));

    @Mod.EventHandler
    public void onPreInit(final FMLPreInitializationEvent event){
        if(FMLCommonHandler.instance().getSide() == Side.CLIENT){
            I18nProvider.setProvider(McClientI18nProvider.INSTANCE);
            LOGGER.info("I18n Source: Client");
        }else {
            I18nProvider.setProvider(McServerI18nProvider.INSTANCE);
            LOGGER.info("I18n Source: Server");
        }
        CHANNEL.registerMessage(PacketSuggestionReminder.Handler.class, PacketSuggestionReminder.class,0, Side.CLIENT);
        CHANNEL.registerMessage(PackageNBTInfo.Handler.class,PackageNBTInfo.class,1,Side.CLIENT);
        SNBTOperations.scanProviders(event.getAsmData());
        NBTPathMethods.scanProviders(event.getAsmData());
    }

    @Mod.EventHandler
    public void onPostInit(final FMLPostInitializationEvent event){
        //noinspection ResultOfMethodCallIgnored
        NickelEnvironment.isUnicodeDataAvailable();
    }

    @NetworkCheckHandler
    @SuppressWarnings("unused")
    public boolean checkConnection(final @Nonnull Map<String, String> remoteMods, final @Nonnull Side remoteSide) {
        final String ver = remoteMods.get(MODID);
        return ver == null || ACCEPT_REMOTE_VERSION.containsVersion(new DefaultArtifactVersion(ver));
    }

    @Nonnull
    @SuppressWarnings("SameParameterValue")
    private static String versionRangeOf(@Nonnull final String l,@Nonnull final String r){
        if(l.equals(r)) return String.format("[%s]", l);
        else return String.format("[%s,%s]",l,r);
    }
}
