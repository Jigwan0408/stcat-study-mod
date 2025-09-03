package io.stcat.jake48.stcatstudymod.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(
        method = "render",
        at = @At("TAIL")
    )
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;

        // 현재 플레이어가 월드에 접속해 있는 경우에만 실행
        if (client.player != null) {
            // 1. 플레이어 좌표 get
            double x = client.player.getX();
            double y = client.player.getY();
            double z = client.player.getZ();

            // 2. 표시할 문자열 생성 (소수점 첫째 자리까지)
            String coordinates = String.format("x: %.1f y: %.1f z: %.1f", x, y, z);

            int screenWidth = context.getScaledWindowWidth();
            int textWidth = textRenderer.getWidth(coordinates);
            int textHeight = textRenderer.fontHeight; // 텍스트의 높이 (보통 9)

            int padding = 2; // 텍스트와 배경 사이의 여백
            int newX = screenWidth - textWidth - 10;
            int newY = 10;

            // 반투명한 검은색 배경 생성
            context.fill(
                newX - padding,             // 배경의 시작 X (텍스트 시작 X - 여백)
                newY - padding,                 // 배경의 시작 Y (텍스트 시작 Y - 여백)
                newX + textWidth + padding,     // 배경의 끝 X (텍스트 끝 X + 여백)
                newY + textHeight + padding,    // 배경의 끝 Y (텍스트 끝 Y + 여백)
                0x80000000                      // 50% 투명도의 검은색
            );

            // 3. 화면에 좌표 문자열 표시
            context.drawText(
                textRenderer,
                coordinates,
                newX,
                newY,
                0xFFFF55,
                false
            );
        }
    }

}
