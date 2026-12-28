/*
 * Copyright (c) 2025, cue <https://github.com/its-cue>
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

package com.compactorbs;

import com.compactorbs.CompactOrbsConfig.HorizontalAnchor;
import com.compactorbs.CompactOrbsConfig.HotkeyOptions;
import com.compactorbs.CompactOrbsConfig.OrbDisplayMode;
import com.compactorbs.CompactOrbsConfig.OrbTextPosition;
import static com.compactorbs.CompactOrbsConfig.OrbTextPosition.DEFAULT;
import com.compactorbs.CompactOrbsConfig.TogglePlacement;
import com.compactorbs.CompactOrbsConfig.VerticalAnchor;
import com.compactorbs.CompactOrbsConstants.ConfigGroup;
import com.compactorbs.CompactOrbsConstants.ConfigKeys;
import com.compactorbs.CompactOrbsConstants.Layout;
import static com.compactorbs.CompactOrbsConstants.Layout.ORB_HEIGHT;
import static com.compactorbs.CompactOrbsConstants.Layout.ORB_WIDTH;
import com.compactorbs.CompactOrbsConstants.MenuOp;
import com.compactorbs.CompactOrbsConstants.RegenMeter;
import com.compactorbs.CompactOrbsConstants.Script;
import com.compactorbs.CompactOrbsConstants.Sprite;
import com.compactorbs.CompactOrbsConstants.VarClient;
import com.compactorbs.CompactOrbsConstants.VarPlayer;
import com.compactorbs.CompactOrbsConstants.Varbit;
import com.compactorbs.CompactOrbsConstants.Widgets.Classic;
import com.compactorbs.CompactOrbsConstants.Widgets.MinimapOverlay;
import com.compactorbs.CompactOrbsConstants.Widgets.Modern;
import com.compactorbs.util.ChatMessage;
import com.compactorbs.util.MigrateConfig;
import com.compactorbs.util.ValueKey;
import com.compactorbs.widget.TargetWidget;
import com.compactorbs.widget.WidgetManager;
import com.compactorbs.widget.elements.Button;
import com.compactorbs.widget.elements.Compass;
import com.compactorbs.widget.elements.Minimap;
import com.compactorbs.widget.elements.Orbs;
import com.compactorbs.widget.layout.HideOrbConfig;
import com.compactorbs.widget.layout.HideOrbRegistry;
import com.compactorbs.widget.layout.edit.Binding;
import com.compactorbs.widget.layout.edit.BindingManager;
import com.compactorbs.widget.layout.edit.EditManager;
import com.compactorbs.widget.layout.slot.SlotManager;
import com.compactorbs.widget.overlay.DetachedHandler;
import com.compactorbs.widget.overlay.DetachedOrb;
import com.compactorbs.widget.overlay.SnapCorner;
import com.compactorbs.widget.overlay.compact.OrbOptions;
import com.compactorbs.widget.overlay.spec.SpecColorRegistry;
import com.compactorbs.widget.overlay.spec.SpecOrbType;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.BufferProvider;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Point;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.api.widgets.WidgetSizeMode;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.Keybind;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.util.ColorUtil;

@Slf4j
@Singleton
public class CompactOrbsManager
{
	@Inject
	private ChatMessage chatMessage;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private CompactOrbsConfig config;

	@Inject
	private WidgetManager widgetManager;

	@Inject
	private SlotManager slotManager;

	@Inject
	private DetachedHandler detachedHandler;

	@Inject
	private HideOrbRegistry orbHidden;

	@Inject
	private SpecColorRegistry specColors;

	@Inject
	private EditManager editManager;

	@Inject
	private BindingManager bindingManager;

	@Inject
	private SnapCorner snapcorner;

	@Setter
	public BufferProvider lastProvider;

	@Getter
	public double specialPercentage;
	@Getter
	public double sraStackPercentage;
	@Getter
	public double rondacheStackPercentage;

	public boolean firstGameTick;

	public int currentSpecEnergy;
	public int currentSraStacks;
	public int currentRondacheStacks;

	public int ticksSinceSpecRegen;
	public int ticksSinceSraDecay;
	public int ticksSinceRondacheDecay;
	public int rondacheCooldownTicks;
	public int lastRondacheStacks = -1;
	public boolean isWearingLightbearer;

	//tied to related configs
	public boolean hideWorldMap;
	public boolean hideLogoutX;
	public boolean enableNoClickThrough;
	public boolean enableOrbSwapping;

	public boolean isNativeDragActive;
	public boolean isGraphicsReset;
	@Getter
	public boolean isMinimapMinimized;
	public boolean isCutsceneActive;
	public boolean isEditingLayout;

	public boolean wikiPluginBannerExists;

	public boolean isUpdatingProfile;
	public boolean isLoggingIn;
	public boolean detachedMinimapParentIsReady;

	public boolean hasSeenWikiWarning;
	public int warnDragHotkeyAttempts;

	//custom widgets that are owned by compact-orbs
	public Widget compassFrame;
	public Widget minimapButton;
	private Widget overlayCompass;
	private Widget overlayCompassLayer;
	private Widget overlayCompassNoClick;
	private Widget overlayCompassMenuOp;
	private Widget overlayMinimap;
	private Widget overlayMinimapFrame;
	private Widget overlayLogoutXStone;
	private Widget overlayLogoutXIcon;
	private final Map<TargetWidget, Widget> noClickThroughChildren = new HashMap<>();

	public final Set<Integer> tabHiddenOrbs = new HashSet<>();
	public boolean hideOrbOnTabClose;

	public final Map<String, Overlay> floatingOverlay = new HashMap<>();
	public static final TargetWidget[] FLOATING_TARGETS =
		{
			//order matters for snapcorner positioning
			Orbs.LOGOUT_X_ICON,
			Orbs.HP_ORB_CONTAINER,
			Orbs.PRAYER_ORB_CONTAINER,
			Orbs.RUN_ORB_CONTAINER,
			Orbs.SPEC_ORB_CONTAINER,
			Button.MINIMAP_BUTTON_CLASSIC,
			Button.MINIMAP_BUTTON_MODERN,
			Orbs.STORE_ORB_CONTAINER,
			Orbs.ACTIVITY_ORB_CONTAINER,
			Orbs.WORLD_MAP_CONTAINER,
			Orbs.XP_DROPS_CONTAINER,
			Orbs.WIKI_ICON_CONTAINER,
			Minimap.CLASSIC_MAP_MINIMAP,
			Minimap.MODERN_MAP_MINIMAP
		};

	public final Map<String, Overlay> compactDataOrbs = new HashMap<>();

	//on plugin startup
	public void startup()
	{
		if (!isLoggedIn())
		{
			isLoggingIn = true;
		}

		isUpdatingProfile = false;
		isEditingLayout = false;

		hideWorldMap = config.hideWorld();
		hideLogoutX = config.hideLogout();
		enableNoClickThrough = config.enableNoClickthrough();
		enableOrbSwapping = config.enableOrbSwapping();

		getSnapCornerConfigs();

		slotManager.init();

		updateSpecEnergyValues();

		setIsMinimapMinimized();
		createCustomChildren();
		setupCurrentLayout();
		hideAllOrbsByConfig();

		if (config.hideSpecEnergyMeter())
		{
			widgetManager.hideSpecEnergyMeter(true);
		}

		setupMinimapOverlay();
		hideMinimapOnTabClose(config.hideMinimapWithSidePanel());

		buildCompactDataOrbs(false);
	}

	//on plugin shutdown
	public void shutdown()
	{
		if (isEditingLayout)
		{
			//save configs on shutdown
			isUpdatingProfile = false;
			editManager.toggleEditMode(false);
		}

		warnDragHotkeyAttempts = 0;
		hasSeenWikiWarning = false;
		hideWorldMap = false;
		hideLogoutX = false;
		enableNoClickThrough = false;
		isUpdatingProfile = false;
		enableOrbSwapping = false;
		hideOrbOnTabClose = false;
		wikiPluginBannerExists = false;

		bindingManager.clear();
		orbHidden.clear();
		tabHiddenOrbs.clear();

		isGraphicsReset = false;
		isNativeDragActive = false;
		detachedHandler.restore(true);
		detachedHandler.addCoreOverlay();

		buildCompactDataOrbs(true);

		resetVisibility();
		resetPositioning();
		resetNoClickThrough();

		clearCustomChildren();
		slotManager.clear();
	}

	//on config change (profile swap / config reset)
	public void reload(boolean reset)
	{
		getSnapCornerConfigs();

		if (isEditingLayout)
		{
			//do not save configs
			editManager.toggleEditMode(false);
		}

		warnDragHotkeyAttempts = 0;
		hasSeenWikiWarning = false;
		hideWorldMap = config.hideWorld();
		hideLogoutX = config.hideLogout();
		enableNoClickThrough = config.enableNoClickthrough();
		enableOrbSwapping = config.enableOrbSwapping();
		isUpdatingProfile = false;

		//update based on config
		hideAllOrbsByConfig();
		slotManager.update();

		//seems fine...
		if (!isFloating())
		{
			detachedHandler.restore(false);
		}

		if (reset)
		{
			resetSavedPositionConfigs();
			floatingOverlay.values().forEach(overlay ->
			{
				overlay.setPreferredLocation(null);
				overlay.setPosition(OverlayPosition.CANVAS_TOP_RIGHT);

				//clear the config so it sticks
				configManager.unsetConfiguration(ConfigGroup.Core.RUNELITE, overlay.getName() + "_preferredLocation");
			});
		}

		clientThread.invokeLater(this::setupCurrentLayout);
	}

	public void onLogout()
	{
		isLoggingIn = true;
		firstGameTick = true;
		wikiPluginBannerExists = false;
		clearCustomChildren();
		isGraphicsReset = false;
		detachedHandler.setResizedWhileHidden(false);
		detachedHandler.restore(false);
	}

	public void onLogin()
	{
		isLoggingIn = false;
		setIsMinimapMinimized();
		createCustomChildren();
		detachedHandler.setResizedWhileHidden(false);
		sendUpdateNotice();
		updateSpecEnergyValues();
	}

	//for shutdown - reset all hidden widgets to their vanilla state
	private void resetVisibility()
	{
		widgetManager.setTargetsHidden(false, Orbs.values());
		widgetManager.setTargetsHidden(false, Compass.values());
		widgetManager.setTargetsHidden(false, Minimap.values());

		if (isMinimapMinimized)
		{
			widgetManager.setTargetsHidden(true, Minimap.MODERN_MAP_MINIMAP, Minimap.CLASSIC_MAP_MINIMAP);
		}

		hideMinimapOnTabClose(false);
		updateWikiBannerVisibility(true);
		widgetManager.hideSpecEnergyMeter(false);
		widgetManager.setTargetsHidden(hideStonesAndIcons(), Orbs.LOGOUT_X_ICON, Orbs.LOGOUT_X_STONE);
	}

	//for shutdown - reset all widgets back to their mapped vanilla positions
	private void resetPositioning()
	{
		widgetManager.clearForcedPosition(FLOATING_TARGETS);
		widgetManager.clearForcedPosition(Orbs.LOGOUT_X_STONE);

		if (isFixedMode())
		{
			widgetManager.remapTargets(true, Script.FORCE_UPDATE, Orbs.values());
			return;
		}

		widgetManager.remapTargets(true, Script.FORCE_UPDATE, Minimap.values());
		//do not revalidate Orbs.UNIVERSE container
		widgetManager.revalidate(Minimap.CONTAINERS);
		widgetManager.revalidate(Minimap.COMPONENTS);

		widgetManager.remapTargets(true, Script.FORCE_UPDATE, Orbs.values());
		widgetManager.revalidate(Orbs.values());

		widgetManager.remapTargets(true, Script.FORCE_UPDATE, Compass.values());
		widgetManager.revalidate(Compass.values());
	}

	//for shutdown - clear any noClickThrough flags/widgets that might exist
	private void resetNoClickThrough()
	{
		for (TargetWidget orb : Orbs.SWAPPABLE_ORBS)
		{
			widgetManager.setNoClickThrough(orb.getComponentId(), false);
			handleVanillaNoClickThrough(orb, false);
			widgetManager.clearChild(noClickThroughChildren.remove(orb));
		}
	}

	public void setupCurrentLayout()
	{
		createCustomChildren();

		if (isFloatingActive())
		{
			detachedHandler.removeCoreOverlay();
			widgetManager.clearForcedPosition(Minimap.MODERN_MAP_CONTAINER, Minimap.CLASSIC_MAP_CONTAINER);
		}
		else
		{
			detachedHandler.restore(true);
			widgetManager.clearForcedPosition(FLOATING_TARGETS);
			widgetManager.clearForcedPosition(Orbs.LOGOUT_X_STONE);
		}

		rebuildLayout();
	}

	public void rebuildLayout()
	{
		updateCustomChildren();

		if (isFixedMode())
		{
			widgetManager.setHidden(MinimapOverlay.UNIVERSE, true);
			widgetManager.clearForcedPosition(FLOATING_TARGETS);
			widgetManager.remapTargets(Orbs.values());
			return;
		}

		widgetManager.setTargetsHidden(isMinimapHidden() && !isMinimapMinimized, Minimap.COMPONENTS);
		widgetManager.remapTargets(Minimap.values());
		widgetManager.revalidate(Minimap.CONTAINERS);
		widgetManager.revalidate(Minimap.COMPONENTS);

		if (isFloatingActive())
		{
			widgetManager.revalidate(Minimap.ORBS_UNIVERSE);
		}

		final boolean hideCompass = isCompassHidden() && (isCompactLayout() || isFloating() && isMinimapHidden());
		widgetManager.setTargetsHidden(hideCompass, Compass.values());

		widgetManager.remapTargets(!isMinimapHidden(), Script.FORCE_UPDATE, Compass.values());

		widgetManager.remapTargets(Orbs.values());

		if (!isFloating() || !isFloatingActive())
		{
			widgetManager.revalidate(Orbs.WORLD_MAP_CONTAINER, Orbs.WIKI_ICON_CONTAINER, Orbs.LOGOUT_X_ICON, Orbs.LOGOUT_X_STONE);
		}

		updateNoClickThrough();

		//logoutX only exists in the modern-resizable display mode
		if (!isClassicResizable() && !isFixedMode())
		{
			hideLogout();
		}
	}

	//triggered event when the minimap toggle button is clicked (hide/show the minimap)
	public void onMinimapToggle()
	{
		saveConfig(ConfigKeys.MINIMAP, !isMinimapHidden());
		setupCurrentLayout();
		hideMinimapOnTabClose(config.hideMinimapWithSidePanel());
	}

	//extends the container size based on the distance from the detached minimap, and the current compact layout
	public void rebuildDetachedContainer()
	{
		if (applyDetachedOffset())
		{
			Widget container = widgetManager.getMapParent();
			if (container != null)
			{
				if (container.getWidth() != detachedUnionWidth() ||
					container.getHeight() != detachedUnionHeight())
				{
					container.revalidate();
					container.setWidth(detachedUnionWidth());
					container.setHeight(detachedUnionHeight());
				}
			}
		}
	}

	//for onScriptPreFired
	public void hideWorldMapTooltip()
	{
		int id = client.getIntStack()[2];
		int tooltipId = Orbs.WORLD_MAP_TOOLTIP.getComponentId();
		if (id == tooltipId)
		{
			boolean hidden = isCompactLayout() || hideWorldMap;
			widgetManager.setHidden(tooltipId, hidden);
		}
	}

	private boolean isOverlayOrbDetached(TargetWidget target)
	{
		final DetachedOrb overlay = (DetachedOrb) floatingOverlay.get(ConfigKeys.OVERLAY_PREFIX + target);
		return overlay != null && overlay.isDetached();
	}

	//make sure the children that control the noClickThrough function are cleared or exist when necessary
	public void updateNoClickThrough()
	{
		if (isFixedMode())
		{
			return;
		}

		for (TargetWidget orb : Orbs.SWAPPABLE_ORBS)
		{
			updateOrbNoClickThrough(orb);
		}
	}

	public void updateOrbNoClickThrough(TargetWidget target)
	{
		boolean enabled = enableNoClickThrough ||
			(enableOrbSwapping && (isCompactLayout() && !getCurrentLayout().isCustomLayout()));

		boolean vanilla = isFloating() ? !isOverlayOrbDetached(target) : !isMinimapHidden();
		final boolean compact = !getDataOrbStyle(target).isVanilla();

		if (vanilla || compact)
		{
			widgetManager.setNoClickThrough(target.getComponentId(), false);
			handleVanillaNoClickThrough(target, enabled);
		}
		else
		{
			widgetManager.setNoClickThrough(target.getComponentId(), enabled);
			widgetManager.clearChild(noClickThroughChildren.remove(target));
		}
	}

	//TODO
	//in non-compact layouts, delegate the noClickThrough flag to the button widget instead of the layer/backing,
	//since under certain configurations when orb swapping, it may prevent a click where they overlap
	//if noClickThrough is enabled, and the button is hidden - create a noClick child in its place
	private void handleVanillaNoClickThrough(TargetWidget target, boolean noClickThrough)
	{
		Widget layer = client.getWidget(target.getComponentId());
		Widget backing = client.getWidget(target.getBackingId());
		Widget button = client.getWidget(target.getButtonId());
		if (layer == null || backing == null || button == null)
		{
			return;
		}

		widgetManager.setNoClickThrough(backing.getId(), !noClickThrough);
		widgetManager.setNoClickThrough(button.getId(), noClickThrough);

		Widget noClick = noClickThroughChildren.get(target);

		widgetManager.clearChild(noClick);

		if (!noClickThrough || !button.isHidden())
		{
			noClickThroughChildren.remove(target);
			return;
		}

		noClick = widgetManager.createNoClick(layer, button);
		noClick.setNoClickThrough(true);
		noClick.revalidate();
		noClickThroughChildren.put(target, noClick);

	}

	//TODO - test if stale state can happen to the XP orb when hovering into the HP orb in safe mode (poisoned)
	//orb swapping seems to have introduced a possible de-sync under certain configurations, where an orbs backing frame
	//will remain in a hovered state when moving into another orbs bounds (overlapped) while triggering the graphic swapper script (44)
	//before it applied the correct state to the previous orb - to resolve this, ignore non-orb related swaps and reset the stale
	//backing sprite if it exists
	// - test example: swap order [HP, SPEC, RUN, PRAY], default view
	// - hovering RUN -> PRAY = never becomes stale
	// - hovering PRAY -> RUN = can become stale
	public void resolveOrbFrameMismatch()
	{
		if (isCompactLayout() || !enableOrbSwapping)
		{
			return;
		}

		final int id = client.getIntStack()[1] - 1;

		if (!Orbs.isSwappableOrb(id))
		{
			return;
		}

		final Point mouse = client.getMouseCanvasPosition();

		for (TargetWidget target : Orbs.SWAPPABLE_ORBS)
		{
			final Widget backing = client.getWidget(target.getBackingId());
			final Widget button = client.getWidget(target.getButtonId());

			if (backing == null || button == null)
			{
				continue;
			}

			final int spriteId = backing.getSpriteId();
			final boolean hovering = button.getBounds().contains(mouse.getX(), mouse.getY());

			if (!hovering && spriteId == Sprite.FRAME_HOVERED)
			{
				backing.setSpriteId(Sprite.FRAME);
			}
		}
	}

	public OrbDisplayMode getDataOrbStyle(TargetWidget target)
	{
		return OrbOptions.get(target.getComponentId()).getMode().apply(config);
	}

	public OrbTextPosition getDataOrbTextPos(TargetWidget target)
	{
		return OrbOptions.get(target.getComponentId()).getLocation().apply(config);
	}

	private int getOrbBackingByScriptId(int scriptId)
	{
		switch (scriptId)
		{
			case Script.ORBS_UPDATE_HEALTH:
				return Orbs.HP_ORB_CONTAINER.getBackingId();//id - 9;
			case Script.ORBS_UPDATE_PRAYER:
				return Orbs.PRAYER_ORB_CONTAINER.getBackingId();//client.getIntStack()[2] - 1;
			case Script.ORBS_UPDATE_RUN:
				return Orbs.RUN_ORB_CONTAINER.getBackingId();//id - 6;
			case Script.ORBS_UPDATE_SPEC:
			case Script.ORBS_UPDATE_SPECENERGY:
				return Orbs.SPEC_ORB_CONTAINER.getBackingId();//id - 3;
			default:
				return client.getIntStack()[1];
		}
	}

	public void replaceOrbFrame(int scriptId)
	{
		Widget widget = client.getWidget(getOrbBackingByScriptId(scriptId));
		if (widget == null)
		{
			return;
		}

		for (TargetWidget target : Orbs.SWAPPABLE_ORBS)
		{
			if (target.getBackingId() != widget.getId() || getDataOrbStyle(target).isVanilla())
			{
				continue;
			}

			if (widget.getSpriteId() == Sprite.FRAME)
			{
				widget.setSpriteId(Sprite.FRAME_SMALL);
			}
			else if (widget.getSpriteId() == Sprite.FRAME_HOVERED)
			{
				widget.setSpriteId(Sprite.FRAME_SMALL_HOVERED);
			}
		}
	}

	public void buildCompactDataOrbs(boolean reset)
	{
		for (TargetWidget target : Orbs.SWAPPABLE_ORBS)
		{
			final OrbDisplayMode mode = getDataOrbStyle(target);
			final boolean enabled = !reset && !mode.isVanilla();

			final int spriteId = enabled ? Sprite.FRAME_SMALL : Sprite.FRAME;

			final int backingW = enabled ? ORB_HEIGHT : ORB_WIDTH;
			final int backingX = enabled ? ORB_WIDTH - ORB_HEIGHT : 0;

			final int buttonW = enabled ? backingW - 8 : ORB_WIDTH - 8;
			final int buttonX = enabled ? backingX + 4 : 3;
			final int buttonY = enabled ? 4 : 5;

			Widget widget = client.getWidget(target.getComponentId());
			if (widget != null)
			{
				Widget backing = client.getWidget(target.getBackingId());
				if (backing == null)
				{
					return;
				}

				backing.setOriginalWidth(backingW);
				backing.setOriginalX(backingX);
				backing.setSpriteId(spriteId);
				backing.revalidate();

				Widget text = client.getWidget(target.getTextId());
				if (text == null)
				{
					return;
				}

				text.setHidden(enabled);

				Widget button = client.getWidget(target.getButtonId());
				if (button == null)
				{
					return;
				}
				button.setOriginalWidth(buttonW);
				button.setOriginalX(buttonX);
				button.setOriginalY(buttonY);
				button.revalidate();

				Widget icon = client.getWidget(target.getIconId());
				if (icon == null)
				{
					return;
				}

				icon.setHidden(enabled && !getDataOrbStyle(target).showsIcon());
				icon.setOriginalY(reset || !getDataOrbStyle(target).isSmallBoth() || getDataOrbTextPos(target) != DEFAULT ? 4 : 2);
				icon.revalidate();
			}
		}
	}

	public void createCustomChildren()
	{
		Widget parent = widgetManager.getOrbsParent();
		boolean parentChanged = isMinimapMinimized || minimapButton != null && minimapButton.getParent() != parent;
		if (parent == null || parentChanged)
		{
			clearMinimapButton();
			clearCompassFrame();
			return;
		}

		if (minimapButton == null)
		{
			minimapButton = widgetManager.createMinimapButton(parent);
			minimapButton.setAction(MenuOp.OP_INDEX_0, buildToggleOp(isMinimapHidden(), MenuOp.MINIMAP_OP));
			final Widget button = minimapButton;
			minimapButton.setOnOpListener(
				(JavaScriptCallback) e ->
				{
					switch (e.getOp() - 1)
					{
						case MenuOp.OP_INDEX_0:
							if (!isFixedMode())
							{
								onMinimapToggle();
								button.setSpriteId(widgetManager.getSpriteId(!isMinimapHidden()));
							}
							break;

						case MenuOp.EDIT_MODE_OP_INDEX:
							if (isFixedMode())
							{
								editManager.toggleEditMode(true);
							}
							break;
					}
				}
			);
			minimapButton.setOnMouseOverListener((JavaScriptCallback) e -> button.setOpacity(Layout.OPACITY_HOVER));
			minimapButton.setOnMouseLeaveListener((JavaScriptCallback) e -> button.setOpacity(Layout.OPACITY));
		}

		parent = isFixedMode() ? null : client.getWidget(isClassicResizable() ? Classic.COMPASS_PARENT : Modern.COMPASS_PARENT);
		if (parent == null)
		{
			clearCompassFrame();
		}
		else
		{
			if (compassFrame == null)
			{
				compassFrame = widgetManager.createCompassFrame(parent);
			}
		}

		updateCustomChildren();
	}

	private void clearMinimapButton()
	{
		if (minimapButton != null)
		{
			log.debug("removing the minimap toggle button, {} - [{}]:[{}]", minimapButton, minimapButton.getId(), minimapButton.getIndex());
			widgetManager.clearChild(minimapButton);
			minimapButton = null;
		}
	}

	private void clearCompassFrame()
	{
		if (compassFrame != null)
		{
			log.debug("removing the compact compass frame, {} - [{}]:[{}]", compassFrame, compassFrame.getId(), compassFrame.getIndex());
			widgetManager.clearChild(compassFrame);
			compassFrame = null;
		}
	}

	public void updateCustomChildren()
	{
		updateCompassFrameChild();
		updateMinimapToggleButton();
		widgetManager.setHidden(MinimapOverlay.UNIVERSE, hideMinimapOverlay());
		if (!isCompactLayout() && hideMinimapOverlay() && config.detachUtilityOrbs())
		{
			clientThread.invokeLater(() -> detachedHandler.restore(false));
		}
	}

	private void updateCompassFrameChild()
	{
		if (compassFrame == null)
		{
			return;
		}

		boolean hidden = !isMinimapHidden() || isCompassHidden() || isMinimapMinimized();
		if (isEditingLayout)
		{
			boolean visible = isMinimapHidden();
			if (visible)
			{
				hidden = false;
			}
		}
		compassFrame.setHidden(hidden);
	}

	public void updateMinimapToggleButton()
	{
		if (minimapButton == null)
		{
			return;
		}

		minimapButton.setHidden(config.hideMinimapToggle() || isMinimapMinimized());

		if (!config.rightClickToggleButtons() || isFixedMode())
		{
			int index = MenuOp.OP_INDEX_0;
			if (isFixedMode())
			{
				index = MenuOp.EDIT_MODE_OP_INDEX;
			}
			minimapButton.setAction(
				index == MenuOp.OP_INDEX_0
					? MenuOp.EDIT_MODE_OP_INDEX
					: MenuOp.OP_INDEX_0, "");

			minimapButton.setAction(index,
				isFixedMode()
					? buildEditOp(false)
					: buildToggleOp(isMinimapHidden(), MenuOp.MINIMAP_OP));
		}

		minimapButton.setNoClickThrough(!config.rightClickToggleButtons());
		widgetManager.remapTargets(
			Button.MINIMAP_BUTTON_MODERN,
			Button.MINIMAP_BUTTON_CLASSIC,
			Button.MINIMAP_BUTTON_FIXED
		);
	}

	//clear any created children and reset previous parent id
	void clearCustomChildren()
	{
		clearMinimapButton();
		clearCompassFrame();

		configureMinimapOverlayContainer(false);
		final Widget parent = client.getWidget(MinimapOverlay.UNIVERSE);
		if (parent != null)
		{
			parent.deleteAllChildren();
		}

		overlayCompass = null;
		overlayCompassLayer = null;
		overlayCompassNoClick = null;
		overlayCompassMenuOp = null;
		overlayMinimap = null;
		overlayMinimapFrame = null;
		overlayLogoutXStone = null;
		overlayLogoutXIcon = null;
	}

	//initial setup for the minimap overlay
	//@enabled - for startup/shutdown behaviour
	private void configureMinimapOverlayContainer(boolean enabled)
	{
		Widget parent = client.getWidget(MinimapOverlay.UNIVERSE);
		if (parent == null)
		{
			return;
		}

		if (enabled && overlayMinimap != null)
		{
			return;
		}

		if (!enabled)
		{
			parent.setForcedPosition(-1, -1);
			parent.setHidden(false);
		}

		parent.setOriginalWidth(enabled ? Layout.MinimapOverlay.CONTAINER_WIDTH : 0);
		parent.setOriginalHeight(enabled ? Layout.MinimapOverlay.CONTAINER_HEIGHT : 0);
		parent.setWidthMode(enabled ? WidgetSizeMode.ABSOLUTE : WidgetSizeMode.MINUS);
		parent.setHeightMode(enabled ? WidgetSizeMode.ABSOLUTE : WidgetSizeMode.MINUS);
		parent.setXPositionMode(enabled ? WidgetPositionMode.ABSOLUTE_RIGHT : WidgetPositionMode.ABSOLUTE_CENTER);
		parent.setYPositionMode(enabled ? WidgetPositionMode.ABSOLUTE_TOP : WidgetPositionMode.ABSOLUTE_CENTER);
		parent.revalidate();

		detachedMinimapParentIsReady = true;
	}

	//create necessary widgets for the minimap overlay
	private void createMinimapOverlayChildren()
	{
		final Widget parent = client.getWidget(MinimapOverlay.UNIVERSE);
		if (parent == null)
		{
			return;
		}

		for (int index = 0; index < Layout.MinimapOverlay.NO_CLICK_Y.length; index++)
		{
			final Widget mapNoClick = widgetManager.createOverlayNoClick(parent,
				Layout.MinimapOverlay.NO_CLICK_Y[index],
				Layout.MinimapOverlay.NO_CLICK_WIDTH[index],
				Layout.MinimapOverlay.NO_CLICK_HEIGHT[index]
			);
		}

		overlayCompass = widgetManager.createOverlayCompass(parent);
		overlayCompassLayer = widgetManager.createOverlayCompassLayer(parent);
		overlayCompassNoClick = widgetManager.createOverlayCompassNoClick(overlayCompassLayer);
		overlayCompassMenuOp = widgetManager.createOverlayCompassMenuOp(overlayCompassLayer);
		overlayMinimap = widgetManager.createOverlayMinimap(parent);
		overlayMinimapFrame = widgetManager.createOverlayMinimapFrame(parent);
		overlayLogoutXStone = widgetManager.createOverlayLogoutXStone(parent, hideOverlayLogoutX());
		overlayLogoutXIcon = widgetManager.createOverlayLogoutXIcon(parent, hideOverlayLogoutX());
	}

	public void setupMinimapOverlay()
	{
		configureMinimapOverlayContainer(true);
		//removed lambda, seems like it could fire post-shutdown
		if (detachedMinimapParentIsReady)
		{
			createMinimapOverlayChildren();
			detachedMinimapParentIsReady = false;
		}
	}

	public void updateWikiBannerVisibility(boolean unhide)
	{
		Widget container = widgetManager.getTargetWidget(Orbs.WIKI_ICON_CONTAINER);
		if (container == null)
		{
			return;
		}

		Widget banner = widgetManager.getTargetWidget(Orbs.WIKI_VANILLA_CONTAINER);
		if (widgetManager.hasChildren(container))
		{
			banner = container.getChild(0);
		}

		if (banner == null)
		{
			return;
		}

		final boolean hidden;
		if (unhide)
		{
			hidden = false;
		}
		else
		{
			hidden = config.hideWiki() || isTabHidden(orbHidden.getByConfig(ConfigKeys.HIDE_WIKI)) ||
				(isWikiBannerDisabled() && !widgetManager.hasChildren(container));
		}

		banner.setHidden(hidden);
	}

	public String buildEditOp(boolean hidden)
	{
		return (hidden ? MenuOp.SAVE : MenuOp.ENABLE) + " "
			+ (hidden ? MenuOp.CHANGES : MenuOp.EDIT_MODE);
	}

	public String buildToggleOp(boolean hidden, String target)
	{
		return buildMenuOp(hidden ? MenuOp.SHOW : MenuOp.HIDE, target);
	}

	public String buildMenuOp(String action, String target)
	{
		return action + " " + ColorUtil.wrapWithColorTag(target, MenuOp.MENU_TARGET);
	}

	public void addCustomMenuEntries(MenuEntry entry)
	{
		if (entry.getType() != MenuAction.CC_OP)
		{
			return;
		}

		Menu menu = client.getMenu();
		Widget widget = entry.getWidget();
		if (widget == null)
		{
			return;
		}

		if (widget == overlayLogoutXStone)
		{
			menu.createMenuEntry(1)
				.setOption(MenuOp.WORLD_SWITCHER_OP)
				.setDeprioritized(false)
				.setType(MenuAction.RUNELITE)
				.onClick(e ->
				{
					Widget w = client.getWidget(InterfaceID.Worldswitcher.BUTTONS);
					if (w == null)
					{
						client.openWorldHopper();
					}
				});
		}
		else if (widget == minimapButton)
		{
			if (!isFixedMode())
			{
				if (!isEditingLayout)
				{
					if (config.rightClickToggleButtons())
					{
						entry
							.setOption(buildToggleOp(isMinimapHidden(), MenuOp.MINIMAP_OP))
							.setType(MenuAction.CC_OP_LOW_PRIORITY)
							.setDeprioritized(true);
					}

					if (isMinimapHidden() && config.showToggleOnMinimapButton() && !isFloating())
					{
						menu.createMenuEntry(-2)
							.setOption(buildToggleOp(!config.showMinimapInCompactView(), MenuOp.DETACHED_OP))
							.setDeprioritized(config.rightClickToggleButtons())
							.setType(MenuAction.RUNELITE_LOW_PRIORITY)
							.onClick(e ->
								saveConfig(ConfigKeys.ENABLE_MINIMAP_OVERLAY, !config.showMinimapInCompactView())
							);
					}
				}

				int index = isCompactLayout() && config.showToggleOnMinimapButton() ? -3 : -2;
				menu.createMenuEntry(index)
					.setOption(buildEditOp(false))
					.setForceLeftClick(false)
					.setDeprioritized(config.rightClickToggleButtons())
					.setType(MenuAction.RUNELITE_LOW_PRIORITY)
					.onClick(e ->
						editManager.toggleEditMode(true)
					);
			}
		}
	}

	public CompactOrbsLayout getCurrentLayout()
	{
		return config.layout();
	}

	//invert for readability
	public boolean isFixedMode()
	{
		return !client.isResized();
	}

	public boolean isClassicResizable()
	{
		if (!isLoggedIn() || isFixedMode())
		{
			return false;
		}

		final int classicArrangement = 0;
		return client.getVarbitValue(Varbit.RESIZABLE_STONE_ARRANGEMENT) == classicArrangement;
	}

	public boolean isLoggedIn()
	{
		return client.getGameState() == GameState.LOGGED_IN;
	}

	public boolean isCompactLayout()
	{
		return !isFixedMode() && (isMinimapHidden() && !getCurrentLayout().isFloating()) && !isMinimapMinimized();
	}

	public boolean isFloating()
	{
		return getCurrentLayout().isFloating() && !isFixedMode() && !isMinimapMinimized();
	}

	public boolean isFloatingActive()
	{
		return isFloating() && (!showLayoutWhenMinimapIsHidden() || isMinimapHidden());
	}

	public boolean showLayoutWhenMinimapIsHidden()
	{
		return config.showLayoutWhenMinimapIsHidden();
	}

	public boolean isCustomLayout()
	{
		return getCurrentLayout().isCustomLayout() && isCompactLayout();
	}

	public boolean isVanillaCustom()
	{
		return (!isCompactLayout() || !isFloatingActive()) && !isMinimapMinimized();
	}

	public boolean isAnchorLeft()
	{
		return config.horizontalAnchor().isLeft();
	}

	public boolean isAnchorRight()
	{
		return config.horizontalAnchor().isRight();
	}

	public boolean isAnchorTop()
	{
		return config.verticalAnchor().isTop();
	}

	public boolean isAnchorBottom()
	{
		return config.verticalAnchor().isBottom();
	}

	public boolean allowReordering()
	{
		return !config.disableReordering();
	}

	public boolean isMinimapHidden()
	{
		if (isFixedMode())
		{
			return false;
		}

		return config.hideMinimap();
	}

	public boolean isCompassHidden()
	{
		return config.hideCompass();
	}

	public boolean isXpDropHidden()
	{
		return config.hideXp();
	}

	public boolean isWikiHidden()
	{
		return config.hideWiki();
	}

	public boolean isStoreHidden()
	{
		return config.hideStore();
	}

	public TogglePlacement getTogglePlacement()
	{
		return config.minimapTogglePlacement();
	}

	public boolean shouldOffsetXpOrb()
	{
		return !isFixedMode() && (enableNoClickThrough || enableOrbSwapping);
	}

	public boolean hideMinimapToggle()
	{
		return config.hideMinimapToggle();
	}

	public boolean hideMinimapOverlay()
	{
		if (isFloating())
		{
			return true;
		}

		return !(isMinimapOverlayEnabled() && isMinimapHidden() && !isMinimapMinimized()) || isFixedMode();
	}

	public boolean isMinimapOverlayEnabled()
	{
		return config.showMinimapInCompactView();
	}

	public boolean applyDetachedOffset()
	{
		return !isGraphicsReset &&
			!isNativeDragActive &&
			detachedHandler.isCached() &&
			(!hideMinimapOverlay() && detachUtilityOrbs()) &&
			!isEditingLayout;
	}

	public boolean detachUtilityOrbs()
	{
		return config.detachUtilityOrbs();
	}

	public int detachedX()
	{
		return detachedHandler.getDetachedRelX();
	}

	public int detachedY()
	{
		return detachedHandler.getDetachedRelY();
	}

	public int detachedUnionWidth()
	{
		return detachedHandler.getUnionWidth();
	}

	public int detachedUnionHeight()
	{
		return detachedHandler.getUnionHeight();
	}

	public int detachedSnapshotX()
	{
		return detachedSnapshotX(true);
	}

	public int detachedSnapshotY()
	{
		return detachedSnapshotY(true);
	}

	//TODO
	public int detachedSnapshotX(boolean offset)
	{
		if (offset)
		{
			if (isAnchorRight() && getCurrentLayout().isVertical())
			{
				return detachedHandler.getSnapshotRelX() + getCurrentLayout().getRightOffset();
			}
		}
		return detachedHandler.getSnapshotRelX();
	}

	public int detachedSnapshotY(boolean offset)
	{
		if (offset)
		{
			if (isAnchorBottom() && (isCompactLayout() && !isCustomLayout()))
			{
				return detachedHandler.getSnapshotRelY() + getCurrentLayout().getBottomOffset() - clampVerticalY();
			}
		}

		return detachedHandler.getSnapshotRelY();
	}

	//prevent unintended state changes for the logout-x since it is treated as a side icon/stone, i.e. don't unhide when it should be hidden
	public void hideLogout()
	{
		if (isFixedMode() || isMinimapMinimized())
		{
			return;
		}

		boolean hidden = hideLogoutX && !isOverlayLogoutVisible() || hideStonesAndIcons();

		widgetManager.setTargetsHidden(hidden, Orbs.LOGOUT_X_STONE, Orbs.LOGOUT_X_ICON);
	}

	//offset the logout-x instead of using the hidden-flag (similarly to the world map) when the overlays
	//logout-x is visible (retaining the FPS/Ping status offset so it doesn't block the overlays logout-x)
	public void updateLogoutXPosition()
	{
		if (isFixedMode() || isMinimapMinimized())
		{
			return;
		}
		widgetManager.remapTargets(Orbs.LOGOUT_X_STONE, Orbs.LOGOUT_X_ICON);
	}

	public void updateLogoutXOverlay()
	{
		if (overlayLogoutXStone == null || overlayLogoutXIcon == null)
		{
			return;
		}

		widgetManager.syncSprite(overlayLogoutXStone, Modern.LOGOUT_X_STONE);

		overlayLogoutXStone.setHidden(hideOverlayLogoutX());
		overlayLogoutXIcon.setHidden(hideOverlayLogoutX());
	}

	//restrict the overlays logout-x visibility to the same conditions as the original
	private boolean hideOverlayLogoutX()
	{
		if (widgetManager.getOrbsParent() == null)
		{
			return true;
		}

		return !config.showOverlayLogoutX() || isClassicResizable() || hideStonesAndIcons();
	}

	//similar to how the cs2 script hides/shows the logout-x by referencing the containers hidden state
	private boolean hideStonesAndIcons()
	{
		Widget w = client.getWidget(isClassicResizable() ? Classic.SIDE_TOP : Modern.SIDE_MOVABLE);
		if (w == null)
		{
			return false;
		}

		return w.isHidden();
	}

	//use offset-hiding instead of using the hidden-flag for the logout-x
	public boolean offsetLogoutX()
	{
		return isOverlayLogoutVisible() && !isMinimapMinimized();
	}

	boolean isOverlayLogoutVisible()
	{
		return isCompactLayout() &&
			isMinimapOverlayEnabled() && config.showOverlayLogoutX();
	}

	public boolean isActivityOrbDisabled()
	{
		final int activityOrbVisible = 0;
		return client.getVarbitValue(Varbit.ACTIVITY_ORB_TOGGLE) != activityOrbVisible;
	}

	public boolean isStoreOrbDisabled()
	{
		final int storeOrbVisible = 1;
		return client.getVarbitValue(Varbit.STORE_ORB_TOGGLE) != storeOrbVisible;
	}

	public boolean isWikiBannerDisabled()
	{
		final int wikiIconVisible = 0;
		return client.getVarbitValue(Varbit.WIKI_ICON_TOGGLE) != wikiIconVisible;
	}

	public void setIsMinimapMinimized()
	{
		if (!isLoggedIn())
		{
			isMinimapMinimized = false;
			return;
		}

		final int minimapMinimized = 1;
		isMinimapMinimized = client.getVarbitValue(Varbit.MINIMAP_TOGGLE) == minimapMinimized;
	}

	public boolean isCutsceneActive()
	{
		final int cutsceneActive = 1;
		return client.getVarbitValue(Varbit.CUTSCENE_STATUS) == cutsceneActive;
	}

	public boolean isSidePanelHidden()
	{
		if (!isLoggedIn())
		{
			return false;
		}

		final int sidePanelHidden = -1;
		return client.getVarcIntValue(VarClient.SIDE_PANEL_ID) == sidePanelHidden;
	}

	public int getLayoutXOffset()
	{
		return isCompactLayout() && isAnchorRight()
			? getCurrentLayout().getRightOffset() : 0;
	}

	public int getLayoutYOffset()
	{
		return isCompactLayout() && isAnchorBottom()
			? getCurrentLayout().getBottomOffset() : 0;
	}

	public int clampVerticalY()
	{
		int y = 0;
		int limit = 0;

		if (isAnchorBottom() && !isEditingLayout)
		{
			y += config.verticalYAdjustment();

			switch (getCurrentLayout())
			{
				case VERTICAL:
					if (isCompassHidden() && (hideLogoutX || isClassicResizable()))
					{
						limit = 38 + slotManager.getHiddenSize();
					}

					if (y > limit)
					{
						y = limit;
					}
					break;

				case HORIZONTAL:
					if (hideLogoutX || isClassicResizable() || allowReordering() && hideWorldMap)
					{
						limit = 16;
					}
				case HORIZONTAL_WIDE:
					if (y > getCurrentLayout().getBottomOffset() + limit)
					{
						y = getCurrentLayout().getBottomOffset() + limit;
					}
					break;
			}
		}

		return y;
	}

	public void updateSpecRegenTimer()
	{
		final int ticksPerSpecRegen = isWearingLightbearer ? RegenMeter.SPEC_REGEN_TICKS / 2 : RegenMeter.SPEC_REGEN_TICKS;

		//special
		if (currentSpecEnergy == 1000)
		{
			// The recharge doesn't tick when at 100%
			ticksSinceSpecRegen = 0;
		}
		else
		{
			ticksSinceSpecRegen = (ticksSinceSpecRegen + 1) % ticksPerSpecRegen;
		}

		specialPercentage = ticksSinceSpecRegen / (double) ticksPerSpecRegen;
	}

	public void updateSraStackTimer()
	{
		final int ticksPerDecay = RegenMeter.SPEC_REGEN_TICKS;

		if (currentSraStacks == 0)
		{
			ticksSinceSraDecay = 0;
		}
		else
		{
			ticksSinceSraDecay = (ticksSinceSraDecay + 1) % ticksPerDecay;
		}

		sraStackPercentage = ticksSinceSraDecay / (double) ticksPerDecay;
	}

	public void updateRondacheStackTimer()
	{
		final int ticksPerDecay = RegenMeter.SPEC_REGEN_TICKS;

		if (rondacheCooldownTicks > 0)
		{
			rondacheCooldownTicks--;
		}

		if (currentRondacheStacks == 0)
		{
			ticksSinceRondacheDecay = 0;
		}
		else
		{
			ticksSinceRondacheDecay = (ticksSinceRondacheDecay + 1) % ticksPerDecay;
		}

		rondacheStackPercentage = ticksSinceRondacheDecay / (double) ticksPerDecay;
	}

	public double getRondachePercentage()
	{
		if (rondacheCooldownTicks > 0)
		{
			return 1d - rondacheCooldownTicks / (double) RegenMeter.RONDACHE_SPEC_COOLDOWN_TICKS;
		}

		return rondacheStackPercentage;
	}

	public void updateSpecEnergyValues()
	{
		if (!isLoggedIn())
		{
			return;
		}

		currentSpecEnergy = client.getVarpValue(VarPlayer.CURRENT_SPEC_ENERGY);
		currentSraStacks = client.getVarpValue(VarPlayer.SOULREAPER_STACKS);
		currentRondacheStacks = client.getVarbitValue(Varbit.RONDACHE_STACKS);
	}

	public int getSpecOrbEnergyValues(SpecOrbType type)
	{
		switch (type)
		{
			case SRA:
				return currentSraStacks;
			case RONDACHE:
				return currentRondacheStacks;
			default:
				return currentSpecEnergy;
		}
	}

	public double getSpecOrbPercentage(SpecOrbType type)
	{
		switch (type)
		{
			case SRA:
				return getSraStackPercentage();
			case RONDACHE:
				return getRondachePercentage();
			default:
				return getSpecialPercentage();
		}
	}

	public void sidePanelToggled()
	{
		if (isEditingLayout && config.hideMinimapWithSidePanel() && isSidePanelHidden())
		{
			editManager.toggleEditMode(false);
		}

		if (isCompactLayout())
		{
			detachedHandler.onSidePanelChanged();
		}

		hideMinimapOnTabClose(config.hideMinimapWithSidePanel());

		if (config.hideSpecEnergyMeter())
		{
			widgetManager.hideSpecEnergyMeter(true);
			updateNoClickThrough();
		}
	}

	public void hideMinimapOnTabClose(boolean hide)
	{
		if (isFixedMode() || isClassicResizable())
		{
			setHideOrbOnTabClose(false);
			return;
		}

		//wait for the wiki plugin to create its banner
		// - side panel appears to be flagged as 'closed' on world-hop(other?), which will hide the minimap container
		//   and cause the wiki plugin to return early when it tries to create its widget
		if (isWikiPluginConfigEnabled() && !wikiPluginBannerExists)
		{
			Widget container = widgetManager.getTargetWidget(Orbs.WIKI_ICON_CONTAINER);
			if (container == null)
			{
				return;
			}

			if (!widgetManager.hasChildren(container))
			{
				return;
			}

			wikiPluginBannerExists = true;
		}

		updateLogoutXPosition();

		if (isCutsceneActive || isMinimapMinimized() || isMinimapPluginConfigEnabled())
		{
			setHideOrbOnTabClose(false);
			return;
		}

		if (isFloatingActive())
		{
			widgetManager.setHidden(Minimap.MODERN_MAP_MINIMAP.getComponentId(), false);
			widgetManager.setHidden(Minimap.MODERN_ORBS_CONTAINER.getComponentId(), false);

			setHideOrbOnTabClose(hide && isSidePanelHidden());
			return;
		}

		setHideOrbOnTabClose(false);
		final boolean hidden = hide && isCompactLayout() && isSidePanelHidden();

		//only hide the parent not the children (do not use setTargetsHidden/setHidden(target...))
		widgetManager.setHidden(Minimap.MODERN_MAP_MINIMAP.getComponentId(), hidden);
		widgetManager.setHidden(Minimap.MODERN_ORBS_CONTAINER.getComponentId(), hidden);
	}

	public boolean hideMinimapWithSidePanel()
	{
		return config.hideMinimapWithSidePanel();
	}

	private boolean isTabHidden(HideOrbConfig orb)
	{
		if (!hideOrbOnTabClose || isEditingLayout)
		{
			return false;
		}

		for (TargetWidget target : orb.getTargets())
		{
			if (isMinimapHidden() || !snapcorner.minimapInCorner || isFloatingActive() && isOverlayOrbDetached(target))
			{
				return true;
			}
		}
		return false;
	}

	private void setHideOrbOnTabClose(boolean value)
	{
		if (hideOrbOnTabClose == value)
		{
			return;
		}

		hideOrbOnTabClose = value;
		refreshTabHiding();
	}

	public void refreshTabHiding()
	{
		for (HideOrbConfig orb : orbHidden.values())
		{
			refreshOrb(orb);
		}
	}

	private void refreshOrb(HideOrbConfig orb)
	{
		boolean hidden = !isEditingLayout && (orb.getGetter().get() || isTabHidden(orb));

		switch (orb.getConfigKey())
		{
			case ConfigKeys.COMPASS:
				if (isFloating() && isMinimapHidden())
				{
					widgetManager.setTargetsHidden(hidden,
						Minimap.MODERN_MAP_MINIMAP,
						Compass.MODERN_COMPASS,
						Compass.MODERN_COMPASS_OPTIONS
					);
				}
				break;

			case ConfigKeys.HIDE_WORLD:
				hideWorldMap = hidden;

				if (!isFloating() || !isFloatingActive())
				{
					widgetManager.remapTargets(Orbs.WORLD_MAP_CONTAINER);
				}
				else if (hidden)
				{
					widgetManager.clearForcedPosition(Orbs.WORLD_MAP_CONTAINER);
					widgetManager.remapTargets(Orbs.WORLD_MAP_CONTAINER);
				}
				break;

			case ConfigKeys.HIDE_LOGOUT_X:
				hideLogoutX = hidden;
				if (!isClassicResizable())
				{
					hideLogout();
					updateLogoutXPosition();
				}
				break;

			default:
				widgetManager.setTargetsHidden(hidden, orb.getTargets());
				break;
		}
	}

	public void hideAllOrbsByConfig()
	{
		orbHidden.configKeys().forEach(this::hideOrbByConfig);
	}

	public void hideOrbByConfig(String key)
	{
		if (isUpdatingProfile || isEditingLayout)
		{
			return;
		}

		final HideOrbConfig orb = orbHidden.getByConfig(key);
		if (orb == null)
		{
			return;
		}

		refreshOrb(orb);

		if (key.equals(ConfigKeys.HIDE_WIKI))
		{
			sendWikiWarning();
			if (getCurrentLayout().isHorizontal() && isMinimapHidden())
			{
				updateMinimapToggleButton();
			}
		}
		else if (key.equals(ConfigKeys.HIDE_STORE)
			&& config.minimapTogglePlacement() == TogglePlacement.BELOW_MAP
			&& !isMinimapHidden()
			&& isLoggedIn())
		{
			updateMinimapToggleButton();
		}
	}

	public boolean hasGraphicsReset()
	{
		final BufferProvider provider = client.getBufferProvider();
		if (provider == lastProvider)
		{
			return false;
		}

		final boolean reset = lastProvider != null;
		lastProvider = provider;

		return reset;
	}

	public boolean isWikiPluginConfigEnabled()
	{
		return isPluginConfigEnabled(
			ConfigKeys.Core.WIKI_PLUGIN,
			ConfigGroup.Core.WIKI, ConfigKeys.Core.SHOW_WIKI_MINIMAP_BUTTON);
	}

	public boolean isMinimapPluginConfigEnabled()
	{
		return isPluginConfigEnabled(
			ConfigKeys.Core.MINIMAP_PLUGIN,
			ConfigGroup.Core.MINIMAP, ConfigKeys.Core.HIDE_MINIMAP);
	}

	private boolean isPluginConfigEnabled(String pluginKey, String configGroup, String configKey)
	{
		boolean isPluginEnabled = Boolean.TRUE.equals(
			configManager.getConfiguration(ConfigGroup.Core.RUNELITE, pluginKey, Boolean.class));

		boolean isConfigEnabled = Boolean.TRUE.equals(
			configManager.getConfiguration(configGroup, configKey, Boolean.class));

		return isPluginEnabled && isConfigEnabled;
	}

	public void sendUpdateNotice()
	{
		Integer version = configManager.getConfiguration(
			ConfigGroup.GROUP_NAME,
			ConfigKeys.NOTICE_VERSION,
			Integer.class);

		if (version == null || version < ConfigGroup.NOTICE_VERSION)
		{
			//should use sparingly after this (no1 likes spam...)
			final String VERSION_NOTICE =
				" updated to version: " +
					ChatMessage.highlight(ConfigGroup.CURRENT_VERSION) + ": bugfixes(1)";

			final String VERSION_UPDATE = " - the Spec tracker now supports separate positions across; fixed, resizable (vanilla), and compact-view";

			chatMessage.sendMessage(VERSION_NOTICE, true);
			chatMessage.sendMessage(VERSION_UPDATE, false);

			saveConfig(ConfigKeys.NOTICE_VERSION, ConfigGroup.NOTICE_VERSION);
		}
	}

	public void sendDragHotkeyWarning()
	{
		if (isOverlayOrbDetached(Minimap.MODERN_MAP_MINIMAP) ||
			isOverlayOrbDetached(Minimap.CLASSIC_MAP_MINIMAP))
		{
			return;
		}

		if (warnDragHotkeyAttempts < 5)
		{
			final String DRAG_HOTKEY_WARNING =
				"couldn't detect if the " + ChatMessage.highlight("Drag") +
					" hotkey was pressed.";

			chatMessage.sendMessage(DRAG_HOTKEY_WARNING, true);

			warnDragHotkeyAttempts++;
		}
	}

	public void sendWikiWarning()
	{
		if (!hasSeenWikiWarning && isWikiPluginConfigEnabled() && config.hideWiki())
		{
			final String WIKI_WARNING =
				"the " + ChatMessage.highlight("Wiki plugins") +
					" banner has been " + ChatMessage.highlight("hidden");
			chatMessage.sendMessage(WIKI_WARNING, true);

			hasSeenWikiWarning = true;
		}
	}

	public boolean useSavedPosition(Widget widget, int index)
	{
		if ((isCompactLayout() || enableOrbSwapping) && !isCustomLayout())
		{
			return false;
		}

		if (widget == null)
		{
			return false;
		}

		int id = widget.getId();
		int idx = index;
		if (id == Orbs.LOGOUT_X_STONE.getComponentId())
		{
			id = Orbs.LOGOUT_X_ICON.getComponentId();
			idx = Orbs.LOGOUT_X_ICON.getArrayId();
		}

		for (TargetWidget[] targets : EditManager.EDIT_TARGETS)
		{
			boolean classic = targets.length > 1 && isClassicResizable() && targets[1] != null;
			boolean fixed = targets.length > 2 && isFixedMode() && targets[2] != null;

			final TargetWidget target =
				fixed ? targets[2] : classic ? targets[1] : targets[0];

			if (editManager.blockEditing(target))
			{
				continue;
			}

			if (id == target.getComponentId() && idx == target.getArrayId())
			{
				return true;
			}
		}

		return false;
	}

	public void resetTargetsSavedPosition(Binding binding, boolean remap)
	{
		if (isFixedMode())
		{
			clearSavedPosition(binding.getFixed());
			if (binding.getFixed() == null)
			{
				clearSavedPosition(binding.getModern());
				clearSavedPosition(binding.getRelated());
			}
		}
		else
		{
			clearSavedPosition(binding.getClassic());
			clearSavedPosition(binding.getModern());
			clearSavedPosition(binding.getRelated());
		}

		if (remap)
		{
			TargetWidget target = binding.get(this);
			if (target == null)
			{
				return;
			}

			widgetManager.remapTargets(target);

			Widget bound = widgetManager.getTargetWidget(target);
			if (bound != null)
			{
				Widget handler = binding.getHandler();
				if (handler != null)
				{
					int x = editManager.setHandlerX(bound, handler.getParent());
					int y = editManager.setHandlerY(bound, handler.getParent());

					binding.getHandler().setOriginalX(x);
					binding.getHandler().setOriginalY(y);
					binding.getHandler().revalidate();

					if (binding.getRelated() != null)
					{
						Widget related = widgetManager.getTargetWidget(binding.getRelated());
						related.setOriginalX(x);
						related.setOriginalY(y);
						related.revalidate();
					}
				}
			}
		}
	}

	private void clearSavedPosition(TargetWidget target)
	{
		if (target == null)
		{
			return;
		}

		String x = getSavedKey(target, ValueKey.X);
		String y = getSavedKey(target, ValueKey.Y);

		configManager.unsetConfiguration(ConfigGroup.GROUP_NAME, x);
		configManager.unsetConfiguration(ConfigGroup.GROUP_NAME, y);
	}

	//remap should only be false for profile swaps / full config resets
	public void resetAllSavedPositions(boolean remap)
	{
		for (Binding binding : bindingManager.all())
		{
			resetTargetsSavedPosition(binding, remap);
		}

		if (!remap)
		{
			//may be unnecessary since bindings are cleared on the next edit-mode
			bindingManager.clear();
		}
	}

	public void resetSavedPositionConfigs()
	{
		String[] prefixes =
			{
				ConfigKeys.CUSTOM_LAYOUT_PREFIX,
				ConfigKeys.VANILLA_LAYOUT_PREFIX,
				ConfigKeys.FIXED_LAYOUT_PREFIX
			};

		for (TargetWidget[] targets : EditManager.EDIT_TARGETS)
		{
			for (TargetWidget target : targets)
			{
				if (target == null)
				{
					continue;
				}

				for (String prefix : prefixes)
				{
					configManager.unsetConfiguration(ConfigGroup.GROUP_NAME,
						buildSavedKey(prefix, target.getComponentId(), target.getArrayId(), ValueKey.X));

					configManager.unsetConfiguration(ConfigGroup.GROUP_NAME,
						buildSavedKey(prefix, target.getComponentId(), target.getArrayId(), ValueKey.Y));
				}
			}
		}
	}

	public int getSavedPosition(Widget widget, int index, ValueKey key)
	{
		if (isCompactLayout() && !getCurrentLayout().isCustomLayout())
		{
			return -1;
		}
		else if (widget.getId() == Orbs.WORLD_MAP_CONTAINER.getComponentId())
		{
			if (hideWorldMap)
			{
				return -1;
			}
		}
		else if (widget.getId() == Orbs.LOGOUT_X_ICON.getComponentId() ||
			widget.getId() == Orbs.LOGOUT_X_STONE.getComponentId())
		{
			if (hideLogoutX || isSidePanelHidden() && hideMinimapWithSidePanel())
			{
				return -1;
			}
		}

		return readSavedPosition(widget, index, key);
	}

	private int readSavedPosition(Widget widget, int index, ValueKey key)
	{
		int id = widget.getId();
		int idx = index;
		if (id == Orbs.LOGOUT_X_STONE.getComponentId())
		{
			id = Orbs.LOGOUT_X_ICON.getComponentId();
			idx = Orbs.LOGOUT_X_ICON.getArrayId();
		}

		Integer value = configManager.getConfiguration(ConfigGroup.GROUP_NAME, buildSavedKey(getCurrentPrefix(), id, idx, key), Integer.class);
		if (value == null)
		{
			return -1;
		}

		if (id == Button.MINIMAP_BUTTON_CLASSIC.getComponentId() ||
			id == Button.MINIMAP_BUTTON_MODERN.getComponentId())
		{
			if (isFloating() && !showLayoutWhenMinimapIsHidden())
			{
				if (key == ValueKey.Y)
				{
					value += Layout.ORBS_CONTAINER_OFFSET_Y;
				}
			}
		}

		if (applyDetachedOffset() && value != -1)
		{
			if (key == ValueKey.X)
			{
				value += detachedSnapshotX();
			}
			if (key == ValueKey.Y)
			{
				value += detachedSnapshotY();
			}
		}

		return value;
	}

	public void saveCurrentLayoutPosition(Widget bound, Binding binding)
	{
		if (bound == null || binding == null)
		{
			return;
		}

		int x = bound.getOriginalX();
		int y = bound.getOriginalY();

		if (isFixedMode())
		{
			savePosition(binding.getFixed(), x, y);
			if (binding.getFixed() == null)
			{
				savePosition(binding.getModern(), x, y);
			}
			return;
		}

		savePosition(binding.getClassic(), x, y);
		savePosition(binding.getModern(), x, y);
		savePosition(binding.getRelated(), x, y);
	}

	private void savePosition(TargetWidget target, int x, int y)
	{
		if (target != null)
		{
			saveConfig(getSavedKey(target, ValueKey.X), x);
			saveConfig(getSavedKey(target, ValueKey.Y), y);
		}
	}

	private String getSavedKey(TargetWidget target, ValueKey key)
	{
		int id = target.getComponentId();
		int index = target.getArrayId();
		return buildSavedKey(getCurrentPrefix(), id, index, key);
	}

	private String buildSavedKey(String prefix, int componentId, int index, ValueKey key)
	{
		String suffix = key == ValueKey.X ? "_x" : "_y";
		String id = componentId + "_" + index;
		return prefix + id + suffix;
	}

	public String getCurrentPrefix()
	{
		return isCompactLayout() ? ConfigKeys.CUSTOM_LAYOUT_PREFIX :
			!isFixedMode() ? ConfigKeys.VANILLA_LAYOUT_PREFIX : ConfigKeys.FIXED_LAYOUT_PREFIX;
	}

	public <T> void saveConfig(String key, T value)
	{
		configManager.setConfiguration(ConfigGroup.GROUP_NAME, key, value);
	}

	public void migrateConfigs()
	{
		Integer version = configManager.getConfiguration(
			ConfigGroup.GROUP_NAME, ConfigKeys.CONFIG_VERSION, Integer.class);

		if (version == null)
		{
			version = 0;
		}

		if (version < ConfigGroup.CONFIG_VERSION)
		{
			migrateConfigs(
				new MigrateConfig<>(
					"hotkeyToggle",
					ConfigKeys.HOTKEY_KEYBIND,
					Keybind.class,
					Function.identity()
				),
				new MigrateConfig<>(
					"hotkeyMinimap",
					ConfigKeys.HOTKEY_TOGGLE_OPTION,
					Boolean.class,
					enabled ->
					{
						if (enabled)
						{
							return HotkeyOptions.MINIMAP;
						}
						return null;
					}
				),
				new MigrateConfig<>(
					"verticalPosition",
					ConfigKeys.HORIZONTAL_ANCHOR,
					HorizontalAnchor.class,
					HorizontalAnchor::name
				),
				new MigrateConfig<>(
					"horizontalPosition",
					ConfigKeys.VERTICAL_ANCHOR,
					VerticalAnchor.class,
					VerticalAnchor::name
				),
				new MigrateConfig<>(
					"enableVerticalHeightOffset",
					ConfigKeys.VERTICAL_Y_ADJUSTMENT,
					Boolean.class,
					enabled ->
					{
						if (enabled && getCurrentLayout().isVertical())
						{
							//max offset possible from the old config
							return 35;
						}
						return null;
					})
			);

			removeOldConfigs();

			saveConfig(ConfigKeys.CONFIG_VERSION, ConfigGroup.CONFIG_VERSION);
		}
	}

	private void migrateConfigs(MigrateConfig<?, ?>... configs)
	{
		for (MigrateConfig<?, ?> config : configs)
		{
			if (config.write(configManager))
			{
				config.unset(configManager);
			}
		}
	}

	private static final String[] REMOVED_KEYS = {
		//removed in 1.1 (d2f5247)
		"hideToggle",

		//removed in 1.7.5 (e60c595)
		"enableWorldMapOverlay",
		"enableXPDropOverlay",

		//removed in 1.9.0 (83a3a2d)
		"hideCompassButton"
	};

	private void removeOldConfigs()
	{
		for (String key : REMOVED_KEYS)
		{
			configManager.unsetConfiguration(ConfigGroup.GROUP_NAME, key);
		}
	}

	public void getSnapCornerConfigs()
	{
		snapcorner.clear();

		snapcorner.minimapInCorner = configManager.getConfiguration(
			ConfigGroup.Core.RUNELITE, ConfigKeys.Core.FLOATING_MINIMAP_IN_CORNER, java.awt.Point.class) == null;

		snapcorner.setSnapCornerLocation(
			configManager.getConfiguration(
				ConfigGroup.Core.RUNELITE,
				ConfigKeys.Core.SNAPCORNER_PREFIX + OverlayPosition.CANVAS_TOP_RIGHT + ConfigKeys.Core.SNAPCORNER_CONFIG_LOCATION,
				java.awt.Point.class));

		snapcorner.setSnapCornerPreferredLocation(
			configManager.getConfiguration(
				ConfigGroup.Core.RUNELITE,
				ConfigKeys.Core.CORNER_OVERLAY_PREFIX + OverlayPosition.CANVAS_TOP_RIGHT + ConfigKeys.Core.SNAPCORNER_CONFIG_PREFERRED_LOCATION,
				java.awt.Point.class)
		);

		if (isLoggedIn())
		{
			snapcorner.getPosition(false);
		}
	}
}
