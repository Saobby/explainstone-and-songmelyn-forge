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
package com.ginka.explainstone.client;

import com.ginka.explainstone.Explainstone;
import com.ginka.explainstone.client.audio.SpeakerAudio;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.sound.SoundEngineLoadEvent;

@EventBusSubscriber(modid = Explainstone.MOD_ID, value = Dist.CLIENT)
public final class ExplainstoneClient {
    private ExplainstoneClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(SpeakerAudio::init);
    }

    /** MC 重建 OpenAL context 后，我们旧的 buffer/source 名字全部失效 喵 */
    @SubscribeEvent
    public static void onSoundEngineLoad(SoundEngineLoadEvent event) {
        SpeakerAudio.onSoundEngineReload();
    }

    /** 右键石头打开界面 喵 */
    public static void openScreen(BlockPos pos) {
        Minecraft.getInstance().setScreen(new SpeakerScreen(pos));
    }
}
