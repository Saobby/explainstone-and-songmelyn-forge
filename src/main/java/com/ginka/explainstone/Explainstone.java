/*
 * explainstone —— 讲解石 / 颂美铃 / 广播发信器（NeoForge 1.21.1 模组）
 *
 *  作者 / Author : GINKA_3L96WW1
 *
 * 本文件由作者手工编写；贴图与模型由 tools/ 下的脚本程序化生成。
 * 保留此注释即可随意修改、分发。 喵
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package com.ginka.explainstone;

import com.ginka.explainstone.speaker.AudioStore;
import com.ginka.explainstone.speaker.AudioUsageRegistry;
import com.ginka.explainstone.speaker.BroadcastRegistry;
import com.ginka.explainstone.speaker.PendingImports;
import com.ginka.explainstone.speaker.PlaybackPersistence;
import com.ginka.explainstone.speaker.PlaybackRegistry;
import com.ginka.explainstone.speaker.SpeakerNetworking;
import com.ginka.explainstone.speaker.SpeakerRegistry;
import com.ginka.explainstone.speaker.TimelineClock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Explainstone.MOD_ID)
public class Explainstone {
	// 定义模组ID喵
	public static final String MOD_ID = "explainstone";
	// 定义日志记录器，方便在控制台看输出喵
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** 每 5 秒清理一次超时的分块上传 喵 */
	private int uploadCleanupTicker;

	/**
	 * NeoForge 1.21.1 支持在模组主类构造器里注入 {@link IEventBus} 和 {@link ModContainer}。
	 * 网络包注册走模组事件总线，配置注册走 ModContainer，客户端类只在客户端分支里引用。 喵
	 */
	public Explainstone(IEventBus modEventBus, ModContainer modContainer) {
		// 打印一句欢迎语喵
		LOGGER.info("Hello NeoForge world!");

		// 注册方块、物品、方块实体喵
		ModBlocks.register(modEventBus);

		// 网络包 + 服务端处理器（界面操作、音频导入/下发） 喵
		SpeakerNetworking.register(modEventBus);

		// 配置文件分两份：服务端（世界级、会同步给客户端）+ 客户端（只影响本机听觉与界面） 喵
		modContainer.registerConfig(ModConfig.Type.SERVER, ExplainstoneServerConfig.SPEC);
		if (FMLEnvironment.dist.isClient()) {
			modContainer.registerConfig(ModConfig.Type.CLIENT, ExplainstoneClientConfig.SPEC);
		}

		// 所有变体都放进创造模式物品栏的「红石」栏 喵
		modEventBus.addListener(this::addCreative);

		// 玩家进服时补发当前在播的频道 喵
		NeoForge.EVENT_BUS.register(this);
	}

	private void addCreative(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
			event.accept(ModBlocks.SPEAKER_BLOCK.get());
			event.accept(ModBlocks.STONE_SPEAKER_BLOCK.get());
			event.accept(ModBlocks.COBBLESTONE_SPEAKER_BLOCK.get());
			event.accept(ModBlocks.GRANITE_SPEAKER_BLOCK.get());
			event.accept(ModBlocks.DIORITE_SPEAKER_BLOCK.get());
			event.accept(ModBlocks.ANDESITE_SPEAKER_BLOCK.get());
			event.accept(ModBlocks.SONGMELYN_BLOCK.get());
			event.accept(ModBlocks.BROADCAST_TRANSMITTER.get());
		}
	}

	@SubscribeEvent
	public void onServerAboutToStart(ServerAboutToStartEvent event) {
		// 世界加载前先读「音频 → 音响」引用表和上次的播放进度 喵
		// 音频仓库也要先扫一遍：可用性索引是播放列表位图的唯一来源 喵
		TimelineClock.reset();
		AudioStore.load(event.getServer());
		AudioUsageRegistry.load(event.getServer());
		SpeakerRegistry.load(event.getServer());
		PlaybackPersistence.load(event.getServer());
	}

	@SubscribeEvent
	public void onServerStopped(ServerStoppedEvent event) {
		// 先保存播放进度（顺序 + 已播放 tick），再清空内存会话 喵
		PlaybackPersistence.save(event.getServer());
		PlaybackPersistence.clear();
		PlaybackRegistry.clear();
		BroadcastRegistry.clear();
		SpeakerRegistry.save();
		SpeakerRegistry.clear();
		SpeakerNetworking.clearUploads();
		AudioUsageRegistry.save();
		AudioUsageRegistry.clear();
		PendingImports.clear();
		AudioStore.clear();
		TimelineClock.reset();
	}

	@SubscribeEvent
	public void onServerTick(ServerTickEvent.Post event) {
		if (++this.uploadCleanupTicker >= 100) {
			this.uploadCleanupTicker = 0;
			SpeakerNetworking.cleanupUploads();
			// 待上传条目超时就从播放列表里摘掉（防止元数据垃圾永久挂着） 喵
			PendingImports.tick(event.getServer());
			// 每 5 秒写一次播放进度 / 收信音响登记表，崩溃时最多丢 5 秒 喵
			PlaybackPersistence.save();
			SpeakerRegistry.save();
		}
	}

	@SubscribeEvent
	public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			SpeakerNetworking.removePlayerUploads(player);
		}
	}

	@SubscribeEvent
	public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			// 补发附近正在播放的讲解石会话 + 频道广播 喵
			PlaybackRegistry.syncNear(player);
			BroadcastRegistry.onJoin(player);
		}
	}

	/** 客户端右键方块时打开界面（专用服务端不会加载客户端类） 喵 */
	public static void openSpeakerScreen(BlockPos pos) {
		if (FMLEnvironment.dist.isClient()) {
			com.ginka.explainstone.client.ExplainstoneClient.openScreen(pos);
		}
	}
}
