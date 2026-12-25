package com.gmail.rohzek.divegear.render;

import com.gmail.rohzek.divegear.armor.SArmor;
import com.gmail.rohzek.divegear.lib.ConfigurationManager;
import com.gmail.rohzek.divegear.lib.Reference;
import com.gmail.rohzek.divegear.lib.TankUpgrades;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
//? if <1.21.6 {
import net.minecraft.client.gui.LayeredDraw;
//?}
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/**
 * HUD layer: remaining air/coolant text plus the first-person helmet
 * glass overlay.
 *
 * Colors must be ARGB. Since 1.21.6 GuiGraphics.drawString honors the
 * alpha channel, so an RGB color like 0xFFFFFF renders fully
 * transparent (this is why the counter vanished on 1.21.8+, the first
 * stable target past 1.21.6). Every color here carries explicit alpha.
 */
//? if >=1.21.6 {
/*public class AirCounter implements net.neoforged.neoforge.client.gui.GuiLayer
*///?} else {
public class AirCounter implements LayeredDraw.Layer
//?}
{
	public static AirCounter INSTANCE = new AirCounter();
	
	public void onRegisterOverlays(RegisterGuiLayersEvent event) 
	{
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "overlay"), INSTANCE);
    }
	
	@SuppressWarnings("resource")
	@Override
	public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) 
	{
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		
		if(player == null || player.isSpectator())
		{
			return;
		}

		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
		ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
		boolean waterHelmet = head.getItem() == SArmor.DIVE_HELMET.get()
				|| head.getItem() == SArmor.DIVE_HELMET_LIGHTS.get();
		boolean netherHelmet = head.getItem() == SArmor.NETHER_DIVE_HELMET.get()
				|| head.getItem() == SArmor.NETHER_DIVE_HELMET_LIGHTS.get();
		boolean waterTank = chest.getItem() == SArmor.DIVE_CHEST.get();
		boolean netherTank = chest.getItem() == SArmor.NETHER_DIVE_CHEST.get();

		if(ConfigurationManager.GENERAL.helmetOverlay.get()
				&& minecraft.options.getCameraType().isFirstPerson()
				&& (waterHelmet || netherHelmet))
		{
			renderHelmetOverlay(guiGraphics, minecraft, netherHelmet,
					(waterTank || netherTank) ? chest : ItemStack.EMPTY);
		}
		
		if(ConfigurationManager.GENERAL.consumeAir.get() && ConfigurationManager.GENERAL.displayAirRemaining.get() && !player.isCreative()) 
		{
			if(waterTank || netherTank) 
			{
				Font font = minecraft.font;
				long milliseconds = TankUpgrades.remainingMs(chest);
		        long minutes = (milliseconds / 1000) / 60;
		        long seconds = (milliseconds / 1000) % 60;
		        String output = ": " + minutes + ":" + (seconds < 10 ? "0" + seconds : seconds); 
		        
		        String display;
		        int color;
		        if(milliseconds <= 0) 
		        { 
		        	display = I18n.get(waterTank
		        			? "display.simpledivegear.airempty"
		        			: "display.simpledivegear.coolantempty");
		        	color = 0xFFDB8786;
		        }
		        else
		        { 
		        	display = I18n.get(waterTank
		        			? "display.simpledivegear.airleft"
		        			: "display.simpledivegear.coolantleft") + output;
		        	color = 0xFFFFFFFF;
		        }
				
				guiGraphics.drawString(font, display, getXCenter(minecraft, font, display), getYCenter(minecraft), color);
			}
		}
	}

	/**
	 * Subtle glass-helmet frame: darkened edges, a bright inner rim,
	 * corner brackets, and a faint tint. Drawn with plain fills so it
	 * works on every version's GUI pipeline. When the tank is low the
	 * frame tints red and pulses (if the warning is enabled).
	 */
	private void renderHelmetOverlay(GuiGraphics guiGraphics, Minecraft minecraft,
			boolean nether, ItemStack chest)
	{
		int width = minecraft.getWindow().getGuiScaledWidth();
		int height = minecraft.getWindow().getGuiScaledHeight();
		double opacity = ConfigurationManager.GENERAL.helmetOverlayOpacity.get() / 100.0;
		if(opacity <= 0)
		{
			return;
		}

		boolean lowCharge = false;
		if(!chest.isEmpty() && ConfigurationManager.GENERAL.consumeAir.get()
				&& ConfigurationManager.GENERAL.helmetOverlayLowAirWarning.get())
		{
			int capacity = TankUpgrades.capacityMs(chest);
			lowCharge = capacity > 0 && TankUpgrades.remainingMs(chest) * 4 <= capacity;
		}

		int frameRgb = nether ? 0x2A1408 : 0x0A1E26;
		int rimRgb = nether ? 0xFF9A3C : 0x9ADBE8;
		if(lowCharge)
		{
			frameRgb = 0x3A0A0A;
			rimRgb = 0xFF4444;
		}

		double pulse = lowCharge
				? 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 180.0)
				: 1.0;
		int frameAlpha = (int) Math.round(150 * opacity * pulse);
		int rimAlpha = (int) Math.round(110 * opacity * pulse);
		int tintAlpha = (int) Math.round((nether ? 26 : 18) * opacity);
		int frame = (frameAlpha << 24) | frameRgb;
		int rim = (rimAlpha << 24) | rimRgb;
		int tint = (tintAlpha << 24) | (nether ? 0xFF8C3A : 0x7FC4D8);

		// Faint glass tint over the whole view
		guiGraphics.fill(0, 0, width, height, tint);

		int edgeX = Math.max(6, width / 28);
		int edgeY = Math.max(6, height / 28);
		// Frame edges
		guiGraphics.fill(0, 0, width, edgeY, frame);
		guiGraphics.fill(0, height - edgeY, width, height, frame);
		guiGraphics.fill(0, 0, edgeX, height, frame);
		guiGraphics.fill(width - edgeX, 0, width, height, frame);
		// Inner rim highlight
		guiGraphics.fill(edgeX, edgeY, width - edgeX, edgeY + 1, rim);
		guiGraphics.fill(edgeX, height - edgeY - 1, width - edgeX, height - edgeY, rim);
		guiGraphics.fill(edgeX, edgeY, edgeX + 1, height - edgeY, rim);
		guiGraphics.fill(width - edgeX - 1, edgeY, width - edgeX, height - edgeY, rim);
		// Corner brackets
		int bracket = Math.max(14, width / 18);
		int thick = Math.max(2, edgeX / 3);
		guiGraphics.fill(edgeX, edgeY, edgeX + bracket, edgeY + thick, rim);
		guiGraphics.fill(edgeX, edgeY, edgeX + thick, edgeY + bracket, rim);
		guiGraphics.fill(width - edgeX - bracket, edgeY, width - edgeX, edgeY + thick, rim);
		guiGraphics.fill(width - edgeX - thick, edgeY, width - edgeX, edgeY + bracket, rim);
		guiGraphics.fill(edgeX, height - edgeY - thick, edgeX + bracket, height - edgeY, rim);
		guiGraphics.fill(edgeX, height - edgeY - bracket, edgeX + thick, height - edgeY, rim);
		guiGraphics.fill(width - edgeX - bracket, height - edgeY - thick, width - edgeX, height - edgeY, rim);
		guiGraphics.fill(width - edgeX - thick, height - edgeY - bracket, width - edgeX, height - edgeY, rim);
	}
	
	int getXCenter(Minecraft mc, Font font, String display) 
	{
		if(ConfigurationManager.GENERAL.airRemainingCustomLocation.get()) 
		{
			return ConfigurationManager.GENERAL.airDisplayCustomX.get();
		}
		
		return (mc.getWindow().getGuiScaledWidth() - font.width(display)) / 2;
	}
	
	int getYCenter(Minecraft mc) 
	{
		if(ConfigurationManager.GENERAL.airRemainingCustomLocation.get()) 
		{
			return ConfigurationManager.GENERAL.airDisplayCustomY.get();
		}
		
		return mc.getWindow().getGuiScaledHeight() - ConfigurationManager.GENERAL.airDisplayVerticalAlignment.get();
	}
}
