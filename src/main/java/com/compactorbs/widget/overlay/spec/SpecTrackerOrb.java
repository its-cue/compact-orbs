/*
 * Copyright (c) 2025, cue <https://github.com/its-cue>
 * Copyright (c) 2025, ldavid432 <https://github.com/ldavid432/gauntlet-loot-popup>
 * Copyright (c) 2024, seacelery <https://github.com/seacelery/soulreaper-axe-qol>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.compactorbs.widget.overlay.spec;

import com.compactorbs.CompactOrbsConfig;
import static com.compactorbs.CompactOrbsConstants.ConfigKeys.OVERLAY_PREFIX;
import com.compactorbs.CompactOrbsConstants.Enum;
import com.compactorbs.CompactOrbsConstants.InventoryId;
import com.compactorbs.CompactOrbsConstants.Sprite;
import com.compactorbs.CompactOrbsConstants.Varbit;
import com.compactorbs.CompactOrbsConstants.Widgets;
import com.compactorbs.CompactOrbsManager;
import com.compactorbs.util.OrbUtil;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.WorldType;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayPosition;

@Slf4j
@Singleton
public class SpecTrackerOrb extends Overlay
{
	@Inject
	private Client client;

	@Inject
	private CompactOrbsManager manager;

	@Inject
	private CompactOrbsConfig config;

	@Inject
	private SpecColorRegistry specColors;

	@Inject
	private SpriteCache spriteCache;

	private final Dimension size = new Dimension();

	private SpecOrbType type;

	private volatile boolean isRendered;
	private volatile BufferedImage orbSnapshot;
	private OrbDisplayMode snapshotMode;
	private double snapshotPercent = -1;
	private boolean redraw = true;

	private static final int WIDTH = 57;
	private static final int HEIGHT = 34;
	public static final int ORB_SIZE = 26;

	private int energy;
	private int displayed;
	private int max;

	private boolean isSraEquipped;
	private boolean isRondacheEquipped;
	private boolean weaponHasSpec;
	private boolean shieldHasSpec;
	private boolean shouldShow;

	@Getter
	@Setter
	private boolean minimapHidden;

	@Getter
	@Setter
	private boolean fixedMode;

	@Getter
	@RequiredArgsConstructor
	public enum OrbDisplayMode
	{
		VANILLA("Original", 27, 4, WIDTH, HEIGHT, 0),
		SMALL_TEXT("Compact (text)", 0, 0, HEIGHT, HEIGHT, 4),
		SMALL_ICON("Compact (icon)", 0, 0, HEIGHT, HEIGHT, 4),
		SMALL_BOTH("Compact (both)", 0, 0, HEIGHT, HEIGHT, 4);

		final String name;
		final int x;
		final int y;
		final int width;
		final int height;
		final int offset;

		@Override
		public String toString()
		{
			return name;
		}

		public boolean isVanilla()
		{
			return this == VANILLA;
		}

		public boolean isSmallBoth()
		{
			return this == SMALL_BOTH;
		}

		public boolean showsIcon()
		{
			return this != SMALL_TEXT;
		}

		public boolean showsText()
		{
			return this != SMALL_ICON;
		}
	}

	@RequiredArgsConstructor
	public enum OrbTextShadowStyle
	{
		VANILLA("Vanilla"),
		OUTLINE("Outline"),
		OUTLINE_THICK("Outline (thick)");

		private final String name;

		@Override
		public String toString()
		{
			return name;
		}
	}

	@Inject
	public SpecTrackerOrb()
	{
		setPriority(Overlay.PRIORITY_LOW);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPosition(OverlayPosition.TOP_LEFT);
		setMovable(true);
		setSnappable(false);
	}

	@Override
	public String getName()
	{
		final String name = OVERLAY_PREFIX + "SPEC_TRACKER_ORB";
		return isFixedMode() ? name + "_fixed" : isMinimapHidden() ? name + "_compact" : name;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showSpecTrackerOrb() || !shouldShow)
		{
			isRendered = false;
			return null;
		}

		final Widget spec = getSpecOrb();
		if (spec == null || spec.isHidden())
		{
			isRendered = false;
			return null;
		}

		final OrbDisplayMode mode = config.displayMode();
		final double percent = config.showTrackerOrbRegenMeter() ? manager.getSpecOrbPercentage(type) : 0;

		//to reduce unnecessary draws per frame, create a snapshot when the regen percentage changes (game tick),
		//varbit/varp updates, or on config change
		if (redraw || orbSnapshot == null || mode != snapshotMode || percent != snapshotPercent)
		{
			orbSnapshot = composeOrb(mode, percent);
			snapshotMode = mode;
			snapshotPercent = percent;
			redraw = false;

			size.setSize(mode.getWidth(), mode.getHeight());
		}

		graphics.drawImage(orbSnapshot, 0, 0, null);
		isRendered = true;
		return size;
	}

	private BufferedImage composeOrb(OrbDisplayMode mode, double percent)
	{
		final BufferedImage image = new BufferedImage(mode.getWidth(), mode.getHeight(), BufferedImage.TYPE_INT_ARGB);
		final Graphics2D g = image.createGraphics();
		try
		{
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			final int x = mode.getX() + mode.getOffset();
			final int y = mode.getY() + mode.getOffset();

			renderFrame(g, mode);
			renderIndicator(g, x, y, specColors.color(type));
			renderEmpty(g, x, y, specColors.emptyColor(type));
			renderRegenMeter(g, x, y, percent, specColors.regenColor(type));
			renderIcon(g, mode, x, y);
			renderText(g, mode);
		}
		finally
		{
			g.dispose();
		}
		return image;
	}

	private void renderFrame(Graphics2D graphics, OrbDisplayMode mode)
	{
		final BufferedImage frame = spriteCache.getImage(mode.isVanilla() ? Sprite.FRAME : Sprite.FRAME_SMALL);
		if (frame != null)
		{
			graphics.drawImage(frame, 0, 0, null);
		}
	}

	private void renderIndicator(Graphics2D graphics, int x, int y, Color color)
	{
		final BufferedImage indicator = spriteCache.getRecoloredImage(Sprite.SPEC_INDICATOR, color);
		if (indicator != null)
		{
			graphics.drawImage(indicator, x, y, ORB_SIZE, ORB_SIZE, null);
		}
	}

	private void renderEmpty(Graphics2D graphics, int x, int y, Color emptyColor)
	{
		final BufferedImage empty = spriteCache.getRecoloredImage(Sprite.EMPTY_INDICATOR, emptyColor);
		if (empty != null)
		{
			OrbUtil.drawEmpty(graphics, empty, x, y, ORB_SIZE, energy, max);
		}
	}

	private void renderRegenMeter(Graphics2D graphics, int x, int y, double percent, Color regenColor)
	{
		if (config.showTrackerOrbRegenMeter())
		{
			OrbUtil.drawRegenArc(graphics, x, y, ORB_SIZE, percent, regenColor);
		}
	}

	private void renderIcon(Graphics2D graphics, OrbDisplayMode mode, int x, int y)
	{
		if (!mode.showsIcon())
		{
			return;
		}

		final BufferedImage icon = spriteCache.getImage(type.getIconId());
		if (icon != null)
		{
			graphics.drawImage(icon, x, y - (mode.isSmallBoth() ? 2 : 0), ORB_SIZE, ORB_SIZE, null);
		}
	}

	private void renderText(Graphics2D graphics, OrbDisplayMode mode)
	{
		if (!mode.showsText())
		{
			return;
		}

		final String value = Integer.toString(displayed);

		graphics.setFont(FontManager.getRunescapeSmallFont());
		final int textWidth = graphics.getFontMetrics().stringWidth(value);

		final int x;
		final int y;
		if (mode.isVanilla())
		{
			x = 4 + (23 - textWidth) / 2;
			y = 10 + (mode.getHeight() / 2);
		}
		else
		{
			x = (mode.getWidth() - textWidth) / 2;
			y = (mode.isSmallBoth() ? 14 : 6) + (mode.getHeight() / 2);
		}

		renderTextShadow(graphics, value, x, y);

		final Color textColor = config.specTrackerOrbTextColor() != null
			? config.specTrackerOrbTextColor()
			: new Color(OrbUtil.calcColor(energy, max, true));

		graphics.setColor(textColor);
		graphics.drawString(value, x, y);
	}

	private void renderTextShadow(Graphics2D graphics, String value, int x, int y)
	{
		final OrbTextShadowStyle style = config.specTrackerOrbTextShadowStyle();
		final Color shadowColor = config.specTrackerOrbTextShadowColor() != null
			? config.specTrackerOrbTextShadowColor()
			: Color.BLACK;

		graphics.setColor(shadowColor);

		//vanilla shadow
		graphics.drawString(value, x + 1, y + 1);

		//outline
		if (style == OrbTextShadowStyle.OUTLINE || style == OrbTextShadowStyle.OUTLINE_THICK)
		{
			graphics.drawString(value, x - 1, y);
			graphics.drawString(value, x + 1, y);
			graphics.drawString(value, x, y - 1);
			graphics.drawString(value, x, y + 1);

			if (style == OrbTextShadowStyle.OUTLINE_THICK)
			{
				graphics.drawString(value, x - 1, y - 1);
				graphics.drawString(value, x + 1, y - 1);
				graphics.drawString(value, x - 1, y + 1);
			}
		}
	}

	public void updateWorn()
	{
		if (!config.showSpecTrackerOrb())
		{
			return;
		}

		int weapon = getWornItemId(EquipmentInventorySlot.WEAPON.getSlotIdx());
		int shield = getWornItemId(EquipmentInventorySlot.SHIELD.getSlotIdx());

		isSraEquipped = weapon
			== ItemID.SOULREAPER || weapon == ItemID.SOULREAPER_AXE_ORN;

		isRondacheEquipped = shield
			== ItemID.RONDACHE;

		weaponHasSpec = hasSpecAttack(weapon);
		shieldHasSpec = hasSpecAttack(shield);

		updateOrb();
	}

	public void updateOrb()
	{
		boolean hasSoulReaperStacks = manager.getSpecOrbEnergyValues(SpecOrbType.SRA) > 0;
		boolean hasRondacheStacks = manager.getSpecOrbEnergyValues(SpecOrbType.RONDACHE) > 0;

		if (hasSoulReaperStacks && !isSraEquipped)
		{
			type = SpecOrbType.SRA;
		}
		else if (isSraEquipped || (isRondacheEquipped && !weaponHasSpec))
		{
			type = SpecOrbType.SPEC;
		}
		else if ((isRondacheEquipped && shieldHasSpec) || hasRondacheStacks)
		{
			type = SpecOrbType.RONDACHE;
		}
		//TODO if DFS gets a special...
		else
		{
			shouldShow = false;
			return;
		}

		energy = manager.getSpecOrbEnergyValues(type);
		displayed = energy / type.getDivisor();
		max = type.getMax();

		shouldShow = true;
		redraw();
	}

	//redraw the orb snapshot
	public void redraw()
	{
		redraw = true;
	}

	private Widget getSpecOrb()
	{
		Widget widget = client.getWidget(Widgets.Orb.SPEC_ORB);

		if (widget == null || widget.isHidden())
		{
			widget = client.getWidget(Widgets.Orb.NO_MAP_SPEC_ORB);
		}

		return widget;
	}

	//from the cs2 - the orb counts as active when on a members world, or in LMS (for f2p)
	//while a worn item has a spec cost
	private boolean hasSpecAttack(int id)
	{
		if (id == -1)
		{
			return false;
		}

		int wornSpecCost = client.getEnum(Enum.SPECIAL_ATTACK_COST).getIntValue(id);

		boolean isMembers = client.getWorldType().contains(WorldType.MEMBERS);
		boolean isInBR = client.getVarbitValue(Varbit.BR_INGAME) != 0;

		return (isMembers || isInBR) && wornSpecCost > 0;
	}

	//get the worn equipment id in the designated slot
	private int getWornItemId(int slot)
	{
		ItemContainer worn = client.getItemContainer(InventoryId.WORN);
		if (worn == null)
		{
			return -1;
		}

		Item equipment = worn.getItem(slot);
		if (equipment == null)
		{
			return -1;
		}

		return equipment.getId();
	}

	//true if the point is over a drawn pixel of the orb snapshot
	public boolean isOverOrb(Point p)
	{
		final BufferedImage image = orbSnapshot;
		if (image == null || !isRendered)
		{
			return false;
		}

		final Rectangle bounds = getBounds();
		final int x = p.x - bounds.x;
		final int y = p.y - bounds.y;

		if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight())
		{
			return false;
		}

		//non-transparent pixel counts as part of the orb
		return (image.getRGB(x, y) >>> 24) != 0;
	}

	//change the overlay based on the current layout (vanilla, compact, or fixed)
	public void updateByLayout(OverlayManager overlayManager)
	{
		if (!config.showSpecTrackerOrb() ||
			(isFixedMode() == manager.isFixedMode() &&
				isMinimapHidden() == manager.isMinimapHidden()))
		{
			return;
		}

		//since positions are saved to the config by name, removing the overlay, updating the state,
		//and re-adding it should load the desired positions via getName()

		overlayManager.remove(this);

		this.setFixedMode(manager.isFixedMode());
		this.setMinimapHidden(manager.isMinimapHidden());

		overlayManager.add(this);
		log.debug("updating Spec tracker: {}", getName());
	}

}
