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

import com.compactorbs.CompactOrbsConfig.HotkeyOptions;
import com.compactorbs.CompactOrbsConfig.TogglePlacement;
import com.compactorbs.CompactOrbsConstants.ConfigGroup;
import static com.compactorbs.CompactOrbsConstants.ConfigGroup.GROUP_NAME;
import com.compactorbs.CompactOrbsConstants.ConfigKeys;
import static com.compactorbs.CompactOrbsConstants.Layout.EDIT_MODE_HIDDEN_OPACITY;
import com.compactorbs.CompactOrbsConstants.RegenMeter;
import com.compactorbs.CompactOrbsConstants.Script;
import com.compactorbs.CompactOrbsConstants.VarClient;
import com.compactorbs.CompactOrbsConstants.VarPlayer;
import com.compactorbs.CompactOrbsConstants.Varbit;
import com.compactorbs.CompactOrbsConstants.Widgets;
import com.compactorbs.CompactOrbsConstants.Widgets.Orb;
import com.compactorbs.widget.TargetWidget;
import com.compactorbs.widget.WidgetManager;
import com.compactorbs.widget.elements.Compass;
import com.compactorbs.widget.elements.Minimap;
import com.compactorbs.widget.elements.Orbs;
import com.compactorbs.widget.layout.HideOrbRegistry;
import com.compactorbs.widget.layout.edit.BindingManager;
import com.compactorbs.widget.layout.edit.DragListener;
import com.compactorbs.widget.layout.edit.DragState;
import com.compactorbs.widget.layout.edit.EditManager;
import com.compactorbs.widget.layout.slot.SlotManager;
import com.compactorbs.widget.layout.slot.SlotRegistry;
import com.compactorbs.widget.overlay.DetachedHandler;
import com.compactorbs.widget.overlay.DetachedMinimap;
import com.compactorbs.widget.overlay.DetachedOrb;
import com.compactorbs.widget.overlay.SnapCorner;
import com.compactorbs.widget.overlay.compact.OrbText;
import com.compactorbs.widget.overlay.compact.PrayerDoseOverlay;
import com.compactorbs.widget.overlay.compact.PrayerFlickOverlay;
import com.compactorbs.widget.overlay.spec.RegenMeterOverlay;
import com.compactorbs.widget.overlay.spec.SpecTrackerListener;
import com.compactorbs.widget.overlay.spec.SpecTrackerOrb;
import com.compactorbs.widget.overlay.spec.SpriteCache;
import com.google.inject.Provides;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.util.Locale;
import java.util.Objects;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.FocusChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.api.events.VarClientIntChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.RuneLiteConfig;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayPosition;

@Slf4j
@PluginDescriptor(
	name = "Compact Orbs",
	description = "More customization options for the Minimap & Orbs.",
	tags = {"compact", "orb", "layout", "hide", "minimap", "resizable", "classic", "modern", "world", "map", "wiki", "swap", "overlay", "fixed", "interface", "floating", "drag", "position", "qol"},
	conflicts = {"Fixed Resizable Hybrid", "Orb Hider", "Minimap Hider", "Movable Orbs", "Interface Layout", "Vicious Bars"}
)
public class CompactOrbsPlugin extends Plugin implements KeyListener
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private CompactOrbsConfig config;

	@Inject
	private CompactOrbsManager manager;

	@Inject
	private KeyManager keyManager;

	@Inject
	private DetachedMinimap detachedMinimap;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private WidgetManager widgetManager;

	@Inject
	private SlotManager slotManager;

	@Inject
	private SlotRegistry slotRegistry;

	@Inject
	private HideOrbRegistry orbRegistry;

	@Inject
	private EditManager editManager;

	@Inject
	private BindingManager bindingManager;

	@Inject
	private DragListener dragListener;

	@Inject
	private DragState dragState;

	@Inject
	private DetachedHandler detachedHandler;

	@Inject
	private SnapCorner snapcorner;

	@Inject
	private MouseManager mouseManager;

	@Inject
	private PluginManager pluginManager;

	@Inject
	private RuneLiteConfig runeLiteConfig;

	@Inject
	private SpecTrackerOrb specTrackerOrb;

	@Inject
	private SpecTrackerListener specTrackerListener;

	@Inject
	private PrayerFlickOverlay prayerFlickOverlay;

	@Inject
	private PrayerDoseOverlay prayerDoseOverlay;

	@Inject
	private SpriteCache spriteCache;

	@Inject
	private RegenMeterOverlay regenMeterOverlay;

	@Override
	protected void startUp() throws Exception
	{
		manager.migrateConfigs();

		//compact-view detached minimap
		overlayManager.add(detachedMinimap);

		//regen meter (core replacement)
		overlayManager.add(regenMeterOverlay);

		//spec tracker (sra qol alternative)
		overlayManager.add(specTrackerOrb);
		clientThread.invoke(() ->
		{
			specTrackerOrb.updateWorn();
			specTrackerOrb.updateByLayout(overlayManager);
		});

		overlayManager.add(prayerFlickOverlay);
		overlayManager.add(prayerDoseOverlay);

		//floating layout
		for (TargetWidget orb : CompactOrbsManager.FLOATING_TARGETS)
		{
			var overlay = new DetachedOrb(client, manager, widgetManager, snapcorner, bindingManager, orb,
				ConfigKeys.OVERLAY_PREFIX + orb.toString(), orb.getComponentId(), orb.getArrayId());

			manager.floatingOverlay.putIfAbsent(overlay.getName(), overlay);
			overlayManager.add(overlay);
		}

		//compact data orb text
		for (TargetWidget orb : Orbs.SWAPPABLE_ORBS)
		{
			var overlay = new OrbText(client, manager, config, orb);
			manager.compactDataOrbs.putIfAbsent(overlay.getName(), overlay);
			overlayManager.add(overlay);
		}

		keyManager.registerKeyListener(this);
		mouseManager.registerMouseListener(dragListener);
		mouseManager.registerMouseListener(specTrackerListener);
		orbRegistry.registerAll();

		clientThread.invoke(manager::startup);
	}

	@Override
	protected void shutDown() throws Exception
	{
		//compact-view detached minimap
		overlayManager.remove(detachedMinimap);

		//regen meter (core replacement)
		overlayManager.remove(regenMeterOverlay);

		//regen meter (sra qol alternative)
		spriteCache.clear();
		specTrackerOrb.redraw();
		overlayManager.remove(specTrackerOrb);

		overlayManager.remove(prayerFlickOverlay);
		overlayManager.remove(prayerDoseOverlay);

		//floating layout
		manager.floatingOverlay.values().forEach(overlay ->
			overlayManager.remove(overlay)
		);
		manager.floatingOverlay.clear();

		//compact data orb text
		manager.compactDataOrbs.values().forEach(overlay ->
			overlayManager.remove(overlay)
		);
		manager.compactDataOrbs.clear();

		snapcorner.clear();
		keyManager.unregisterKeyListener(this);
		mouseManager.unregisterMouseListener(dragListener);
		mouseManager.unregisterMouseListener(specTrackerListener);

		clientThread.invoke(manager::shutdown);
	}

	@Provides
	CompactOrbsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CompactOrbsConfig.class);
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (config.enablePrayerFlickHelper())
		{
			prayerFlickOverlay.onTick();
		}

		if (config.enablePrayerDoseIndicator())
		{
			prayerDoseOverlay.onTick();
		}

		if (manager.firstGameTick)
		{
			manager.ticksSinceSraDecay = RegenMeter.SPEC_REGEN_TICKS;
			manager.ticksSinceRondacheDecay = RegenMeter.SPEC_REGEN_TICKS;
			manager.rondacheCooldownTicks = 0;
			manager.firstGameTick = false;
		}

		manager.updateSpecRegenTimer();
		manager.updateSraStackTimer();
		manager.updateRondacheStackTimer();
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		//sigh
		if (manager.isFloatingActive() && manager.isLoggedIn())
		{
			snapcorner.getPosition(manager.isNativeDragActive);
		}

		//don't check for drag events unless layout editing is enabled
		if (!manager.isEditingLayout || manager.isFloatingActive())
		{
			return;
		}

		//gated by client.getDraggedWidget(), with actual changes only if the dragged widget is expected
		dragListener.updateDrag();

		//onWidgetDrag works, but is finicky
		//ex: moving a widget to 0,0 in bounds, then release the mouse to stop the drag (position updated)
		//grab and drag the same widget, with it's ending position the same as it was before (no change)
		//onWidgetDrag event will not fire -> which would potentially leave things stale (indicators/position)
		//TODO - still unsure if it's just the implementation...
		if (client.getMouseCurrentButton() == 0 && dragState.wasDragging)
		{
			dragListener.finalizeDrag();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.HOPPING ||
			event.getGameState() == GameState.LOGIN_SCREEN ||
			event.getGameState() == GameState.LOGGING_IN)
		{
			manager.onLogout();
		}
		else if (manager.isLoggedIn() && manager.isLoggingIn)
		{
			manager.onLogin();
		}
	}

	@Subscribe(priority = -1.0f)
	public void onScriptPostFired(ScriptPostFired event)
	{
		int scriptId = event.getScriptId();

		//prevent unwanted changes while in edit-mode
		if (manager.isEditingLayout &&
			(scriptId == Script.TOPLEVEL_REDRAW ||
				scriptId == Script.PROC_TOPLEVEL_SUBCHANGE ||
				scriptId == Script.TOPLEVEL_SIDE_CUSTOMIZE ||
				scriptId == Script.WIKI_ICON_INIT ||
				scriptId == Script.WORLD_MAP_UPDATE ||
				scriptId == Script.WIKI_ICON_UPDATE ||
				scriptId == Script.ORBS_UPDATE_STORE ||
				scriptId == Script.ORBS_UPDATE_ACTIVITY))
		{
			widgetManager.remapTargets(
				Orbs.WIKI_ICON_CONTAINER,
				Orbs.STORE_ORB_CONTAINER,
				Orbs.ACTIVITY_ORB_CONTAINER);

			widgetManager.setTargetsHidden(false, Compass.values());

			if (manager.isCompactLayout())
			{
				if (manager.compassFrame != null)
				{
					manager.compassFrame.setHidden(false);
				}
			}
			return;
		}

		switch (scriptId)
		{
			case Script.GRAPHIC_SWAPPER:
				manager.resolveOrbFrameMismatch();
			case Script.ORBS_UPDATE_HEALTH:
			case Script.ORBS_UPDATE_PRAYER:
			case Script.ORBS_UPDATE_RUN:
			case Script.ORBS_UPDATE_SPEC:
				//compact data orbs
				manager.replaceOrbFrame(scriptId);
				if (manager.enableNoClickThrough && scriptId != Script.GRAPHIC_SWAPPER)
				{
					manager.updateNoClickThrough();
				}
				break;

			case Script.TOPLEVEL_SUBCHANGE:
				//ideally for display mode change
				if (manager.isEditingLayout)
				{
					editManager.toggleEditMode(false);
				}

				//probably better to use onResizableChanged, but this works fine
				specTrackerOrb.updateByLayout(overlayManager);
				break;

			case Script.TOPLEVEL_REDRAW:
				manager.rebuildDetachedContainer();
			case Script.TOPLEVEL_RESIZE_CUSTOMIZE:
			case Script.PROC_TOPLEVEL_SUBCHANGE:
			case Script.TOPLEVEL_SIDE_CUSTOMIZE:
				manager.hideLogout();
				manager.updateLogoutXOverlay();
				manager.updateNoClickThrough();
				if (!manager.isFloating())
				{
					manager.hideMinimapOnTabClose(config.hideMinimapWithSidePanel());
				}
				break;

			case Script.ORBS_UPDATE_SPECENERGY:
				if (manager.isEditingLayout && config.hideSpec())
				{
					//prevent the script from setting the opacity back to 25
					widgetManager.setTargetOpacity(Orbs.SPEC_ORB_CONTAINER, EDIT_MODE_HIDDEN_OPACITY);
				}
				//looks like the script might be deleting the noclick child (via script 8086?)
				manager.updateOrbNoClickThrough(Orbs.SPEC_ORB_CONTAINER);

				//clicking the spec button (side panel) needs to also replace the orb frame if enabled
				manager.replaceOrbFrame(scriptId);
				break;

			case Script.ORBS_UPDATE_SPECENERGY_METER:
				if (config.hideSpecEnergyMeter())
				{
					widgetManager.hideSpecEnergyMeter(true);
					manager.updateNoClickThrough();
				}
				break;

			case Script.WORLD_MAP_UPDATE:
				if (manager.hideWorldMap)
				{
					widgetManager.remapTargets(Orbs.WORLD_MAP_CONTAINER);
					return;
				}
			case Script.ORBS_UPDATE_STORE:
			case Script.ORBS_UPDATE_ACTIVITY:
			case Script.WIKI_ICON_INIT:
			case Script.WIKI_ICON_UPDATE:
				//case Script.GRID_MASTER_ORB_UPDATE:
				if (!manager.isMinimapMinimized())
				{
					widgetManager.remapTargetsByScriptId(scriptId, Orbs.values());

					if (!manager.isFloating())
					{
						manager.rebuildDetachedContainer();
						manager.updateNoClickThrough();
					}

					if (scriptId == Script.WIKI_ICON_INIT || scriptId == Script.WIKI_ICON_UPDATE)
					{
						manager.updateWikiBannerVisibility(false);
					}
				}
				break;
		}
	}

	@Subscribe
	public void onScriptPreFired(ScriptPreFired event)
	{
		if (event.getScriptId() == Orbs.WORLD_MAP_TOOLTIP.getScriptId())
		{
			manager.hideWorldMapTooltip();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INV)
		{
			if (config.enablePrayerDoseIndicator())
			{
				prayerDoseOverlay.updatePotionBonus(event.getItemContainer(), client.getItemContainer(InventoryID.WORN));
			}
		}
		else if (event.getContainerId() == InventoryID.WORN)
		{
			specTrackerOrb.updateWorn();

			ItemContainer equipment = event.getItemContainer();
			final boolean hasLightbearer = equipment.contains(ItemID.LIGHTBEARER);
			if (hasLightbearer == manager.isWearingLightbearer)
			{
				return;
			}

			// Lightbearer switch preserves time until next spec regen if <25 ticks remain
			// If unequipping Lightbearer, this will always evaluate to 0
			manager.ticksSinceSpecRegen = Math.max(0, manager.ticksSinceSpecRegen - 25);
			manager.isWearingLightbearer = hasLightbearer;
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getActor() != client.getLocalPlayer() ||
			client.getVarbitValue(Varbit.RONDACHE_STACKS) != 20)
		{
			return;
		}

		Hitsplat hitsplat = event.getHitsplat();

		boolean damageRegistered = hitsplat.isMine() && hitsplat.getHitsplatType() != HitsplatID.BLOCK_ME;
		if (hitsplat.getAmount() > 0 && damageRegistered)
		{
			manager.ticksSinceRondacheDecay = RegenMeter.SPEC_REGEN_TICKS;
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (event.getActor() != client.getLocalPlayer())
		{
			return;
		}

		int animation = event.getActor().getAnimation();

		if (animation == RegenMeter.SRA_ATTACK_ANIM_1 || animation == RegenMeter.SRA_ATTACK_ANIM_2)
		{
			manager.ticksSinceSraDecay = RegenMeter.SPEC_REGEN_TICKS;
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (event.getVarpId() == VarPlayer.CURRENT_SPEC_ENERGY ||
			event.getVarpId() == VarPlayer.SOULREAPER_STACKS ||
			event.getVarbitId() == Varbit.RONDACHE_STACKS)
		{
			manager.updateSpecEnergyValues();

			if (config.showSpecTrackerOrb())
			{
				specTrackerOrb.updateOrb();
			}

			if (event.getVarpId() == VarPlayer.SOULREAPER_STACKS)
			{
				if (manager.currentSraStacks == 0)
				{
					manager.ticksSinceSraDecay = 0;
				}
				else
				{
					manager.ticksSinceSraDecay = RegenMeter.SPEC_REGEN_TICKS;
				}
			}

			if (event.getVarbitId() == Varbit.RONDACHE_STACKS)
			{
				if (manager.lastRondacheStacks > 1 && manager.currentRondacheStacks == 0)
				{
					manager.rondacheCooldownTicks = RegenMeter.RONDACHE_SPEC_COOLDOWN_TICKS;
				}

				manager.lastRondacheStacks = manager.currentRondacheStacks;

				if (manager.currentRondacheStacks == 0)
				{
					manager.ticksSinceRondacheDecay = 0;
				}
				else
				{
					manager.ticksSinceRondacheDecay = RegenMeter.SPEC_REGEN_TICKS;
				}
			}
		}

		switch (event.getVarbitId())
		{
			case Varbit.CUTSCENE_STATUS:
				manager.isCutsceneActive = manager.isCutsceneActive();
				break;

			case Varbit.MINIMAP_TOGGLE:
				manager.setIsMinimapMinimized();
				widgetManager.clearForcedPosition(Orbs.LOGOUT_X_ICON, Orbs.LOGOUT_X_STONE);
				manager.setupCurrentLayout();
				break;

			case Varbit.STORE_ORB_TOGGLE:
			case Varbit.ACTIVITY_ORB_TOGGLE:
				//might need to add other varbit triggers (toggle wiki, toggle data orbs?)
				if (manager.isEditingLayout)
				{
					editManager.toggleEditMode(false);
				}

				if (manager.allowReordering())
				{
					widgetManager.remapTargets(Orbs.values());

					if (config.minimapTogglePlacement() == TogglePlacement.BELOW_MAP)
					{
						manager.updateMinimapToggleButton();
					}
				}
				break;
		}
	}

	@Subscribe
	public void onVarClientIntChanged(VarClientIntChanged event)
	{
		if (event.getIndex() == VarClient.SIDE_PANEL_ID)
		{
			manager.sidePanelToggled();
		}
	}

	@Subscribe(priority = -1.0f)
	public void onWidgetLoaded(WidgetLoaded event)
	{
		int id = event.getGroupId();
		switch (id)
		{
			case Orb.UNIVERSE >> 16:
				manager.setupCurrentLayout();
				manager.hideAllOrbsByConfig();
				manager.hideMinimapOnTabClose(config.hideMinimapWithSidePanel());
				specTrackerOrb.updateWorn();

				manager.buildCompactDataOrbs(false);
				break;

			case Widgets.MinimapOverlay.UNIVERSE >> 16:
				manager.setupMinimapOverlay();
				break;
		}
	}

	@Subscribe(priority = -1.0f)
	public void onConfigChanged(ConfigChanged event)
	{
		String group = event.getGroup();
		String key = event.getKey();

		if (group.equals(ConfigGroup.Core.RUNELITE))
		{
			if (key.equals(ConfigKeys.Core.SNAPCORNER_PREFIX + OverlayPosition.CANVAS_TOP_RIGHT + ConfigKeys.Core.SNAPCORNER_CONFIG_LOCATION))
			{
				//profile swaps will cause the warning to fire, since the config can change without alt being held...
				/*if (!snapcorner.nativeDragWasDetected && manager.isFloating())
				{
					manager.sendDragHotkeyWarning();
				}*/

				String[] location = null;
				if (event.getNewValue() != null)
				{
					location = event.getNewValue().split(":");
				}
				snapcorner.setSnapCornerLocation(location != null ? new Point(Integer.parseInt(location[0]), Integer.parseInt(location[1])) : null);
				snapcorner.nativeDragWasDetected = false;
			}
			else if (key.equals(ConfigKeys.Core.CORNER_OVERLAY_PREFIX + OverlayPosition.CANVAS_TOP_RIGHT + ConfigKeys.Core.SNAPCORNER_CONFIG_PREFERRED_LOCATION))
			{
				String[] location = null;
				if (event.getNewValue() != null)
				{
					location = event.getNewValue().split(":");
				}
				snapcorner.setSnapCornerPreferredLocation(location != null ? new Point(Integer.parseInt(location[0]), Integer.parseInt(location[1])) : null);
			}
			else if (key.equals(ConfigKeys.Core.RESOURCE_PACKS_PLUGIN))
			{
				boolean newValue = Boolean.parseBoolean(event.getNewValue());

				Plugin resourcePacksPlugin = pluginManager.getPlugins().stream()
					.filter(plugin -> Objects.equals(plugin.getName(), "Resource packs"))
					.findFirst()
					.orElse(null);

				if (resourcePacksPlugin == null)
				{
					return;
				}

				clientThread.invokeLater(() -> {
					if (pluginManager.isPluginActive(resourcePacksPlugin) == newValue)
					{
						spriteCache.clear();
						specTrackerOrb.redraw();
						return true;
					}
					else
					{
						// Wait for plugin to startup since at this configChanged call it is not actually initialized
						return pluginManager.isPluginActive(resourcePacksPlugin) == newValue;
					}
				});
			}
		}
		else if (group.equals(ConfigGroup.Hub.RESOURCE_PACKS))
		{
			if (key.equals(ConfigKeys.Hub.SELECTED_HUB_PACK) || key.equals(ConfigKeys.Hub.RESOURCE_PACK))
			{
				clientThread.invokeLater(() -> {
					spriteCache.clear();
					specTrackerOrb.redraw();
				});
			}
		}
		else if (group.equals(ConfigGroup.Core.MINIMAP))
		{
			if (key.equals(ConfigKeys.Core.HIDE_MINIMAP))
			{
				clientThread.invokeLater(() -> manager.hideMinimapOnTabClose(config.hideMinimapWithSidePanel()));
			}
		}
		else if (group.equals(ConfigGroup.Core.WIKI))
		{
			if (key.equals(ConfigKeys.Core.SHOW_WIKI_MINIMAP_BUTTON))
			{
				manager.sendWikiWarning();
				clientThread.invokeLater(() ->
				{
					if (manager.isEditingLayout)
					{
						editManager.toggleEditMode(false);
					}
					widgetManager.remapTargets(Orbs.WIKI_ICON_CONTAINER);
					manager.updateWikiBannerVisibility(false);
					manager.updateCustomChildren();
				});
			}
		}
		else if (group.equals(GROUP_NAME))
		{
			if (slotRegistry.isSwapConfig(key) || orbRegistry.isHideConfig(key))
			{
				if (!manager.isEditingLayout)
				{
					clientThread.invokeLater(() ->
					{
						manager.hideOrbByConfig(key);

						if (!manager.isFixedMode())
						{
							manager.rebuildLayout();
						}
					});
				}
				return;
			}

			if (manager.isEditingLayout && !manager.isUpdatingProfile)
			{
				clientThread.invokeLater(() ->
				{
					if (!key.contains(manager.getCurrentPrefix()))
					{
						editManager.toggleEditMode(false);
					}
				});
			}

			switch (key)
			{
				case ConfigKeys.MINIMAP:
					clientThread.invokeLater(() -> specTrackerOrb.updateByLayout(overlayManager));
					break;

				case ConfigKeys.DETACH_UTILITY_ORBS:
					clientThread.invokeLater(() ->
					{
						manager.isGraphicsReset = false;
						manager.setLastProvider(null);
						detachedHandler.restore(false);
					});
					break;

				case ConfigKeys.COMPASS:
					clientThread.invokeLater(() ->
					{
						if (!manager.isFloating())
						{
							widgetManager.setTargetsHidden(manager.isCompassHidden(), Compass.values());
							widgetManager.remapTargets(Compass.values());
							widgetManager.remapTargets(Orbs.values());
						}
						else
						{
							widgetManager.setTargetsHidden(manager.isMinimapHidden() &&
								manager.isCompassHidden(), Compass.values());
						}
					});
					break;

				case ConfigKeys.MINIMAP_BUTTON_PLACEMENT:
				case ConfigKeys.ENABLE_OVERLAY_TOGGLE_OPTION:
					clientThread.invokeLater(manager::updateMinimapToggleButton);
					break;

				case ConfigKeys.RIGHT_CLICK_TOGGLE_BUTTONS:
					clientThread.invokeLater(manager::updateCustomChildren);
					break;

				case ConfigKeys.ENABLE_ORB_SWAPPING:
				case ConfigKeys.ENABLE_NO_CLICKTHROUGH:
					clientThread.invokeLater(() ->
					{
						if (key.equals(ConfigKeys.ENABLE_NO_CLICKTHROUGH))
						{
							manager.enableNoClickThrough = config.enableNoClickthrough();
						}
						else
						{
							manager.enableOrbSwapping = config.enableOrbSwapping();
							slotManager.update();

							//orb swapping is disabled, rebuilding the layout is unnecessary
							if (manager.isCompactLayout() && manager.isCustomLayout())
							{
								return;
							}

							manager.setupCurrentLayout();
						}

						manager.updateNoClickThrough();

						//apply offset to the xp drop when noclickthrough is active
						if (!manager.isCompactLayout())
						{
							widgetManager.remapTargets(Orbs.XP_DROPS_CONTAINER);
						}
					});
					break;

				case ConfigKeys.ENABLE_MINIMAP_OVERLAY:
					clientThread.invokeLater(() ->
					{
						if (config.detachUtilityOrbs() &&
							(manager.isEditingLayout || manager.hideMinimapOverlay() || detachedHandler.isCached()))
						{
							detachedHandler.restore(false);
						}

						widgetManager.setHidden(Widgets.MinimapOverlay.UNIVERSE, manager.hideMinimapOverlay());
						manager.hideLogout();
						manager.updateLogoutXPosition();
						manager.updateLogoutXOverlay();
					});
					break;

				case ConfigKeys.ENABLE_LOGOUT_X_OVERLAY:
					clientThread.invokeLater(() ->
					{
						manager.hideLogout();
						manager.updateLogoutXPosition();
						manager.updateLogoutXOverlay();
					});
					break;

				case ConfigKeys.HIDE_MINIMAP_WITH_SIDE_PANEL:
					clientThread.invokeLater(() ->
					{
						detachedHandler.setResizedWhileHidden(false);
						manager.hideMinimapOnTabClose(config.hideMinimapWithSidePanel());
					});
					break;

				case ConfigKeys.HIDE_SPEC_ENERGY_METER:
					clientThread.invokeLater(() -> widgetManager.hideSpecEnergyMeter(config.hideSpecEnergyMeter()));
					break;

				case ConfigKeys.SHOW_SPEC_TRACKER_ORB:
				case ConfigKeys.SPEC_TRACKER_ORB_TEXT_COLOR:
				case ConfigKeys.SPEC_TRACKER_ORB_TEXT_SHADOW_COLOR:
				case ConfigKeys.SPEC_TRACKER_ORB_TEXT_SHADOW_STYLE:
				case ConfigKeys.SPEC_QOL_ORB_COLOR:
				case ConfigKeys.SPEC_QOL_ORB_EMPTY_COLOR:
				case ConfigKeys.SPEC_QOL_ORB_REGEN_COLOR:
				case ConfigKeys.SPEC_QOL_SRA_ORB_COLOR:
				case ConfigKeys.SPEC_QOL_SRA_ORB_EMPTY_COLOR:
				case ConfigKeys.SPEC_QOL_SRA_ORB_REGEN_COLOR:
				case ConfigKeys.SPEC_QOL_RONDACHE_ORB_COLOR:
				case ConfigKeys.SPEC_QOL_RONDACHE_ORB_EMPTY_COLOR:
				case ConfigKeys.SPEC_QOL_RONDACHE_ORB_REGEN_COLOR:
					clientThread.invokeLater(() ->
					{
						specTrackerOrb.updateWorn();
						specTrackerOrb.updateByLayout(overlayManager);
					});
					break;

				case ConfigKeys.VERTICAL_Y_ADJUSTMENT:
					clientThread.invokeLater(() ->
					{
						if (manager.isCompactLayout())
						{
							if (manager.applyDetachedOffset())
							{
								widgetManager.remapTargets(Orbs.values());
							}
							else
							{
								widgetManager.remapTargets(Minimap.MODERN_ORBS_CONTAINER, Minimap.CLASSIC_ORBS_CONTAINER,
									Orbs.LOGOUT_X_STONE, Orbs.LOGOUT_X_ICON);
							}

							//compass
							widgetManager.remapTargets(Minimap.MODERN_MAP_MINIMAP, Minimap.CLASSIC_MAP_MINIMAP);
						}
					});
					break;

				case ConfigKeys.ORB_OPTIONS_HP_STYLE:
				case ConfigKeys.ORB_OPTIONS_HP_TEXT_POS:
				case ConfigKeys.ORB_OPTIONS_PRAY_STYLE:
				case ConfigKeys.ORB_OPTIONS_PRAY_TEXT_POS:
				case ConfigKeys.ORB_OPTIONS_RUN_STYLE:
				case ConfigKeys.ORB_OPTIONS_RUN_TEXT_POS:
				case ConfigKeys.ORB_OPTIONS_SPEC_STYLE:
				case ConfigKeys.ORB_OPTIONS_SPEC_TEXT_POS:
					clientThread.invokeLater(() ->
					{
						manager.buildCompactDataOrbs(false);
						manager.updateNoClickThrough();
					});
					break;

				case ConfigKeys.ORB_LAYOUT:
				case ConfigKeys.HORIZONTAL_ANCHOR:
				case ConfigKeys.VERTICAL_ANCHOR:
				case ConfigKeys.DISABLE_REORDERING:
				case ConfigKeys.LEAVE_EMPTY_SPACE:
				case ConfigKeys.SHOW_LAYOUT_WHEN_MINIMAP_IS_HIDDEN:
					clientThread.invokeLater(() ->
					{
						if (!manager.isFixedMode())
						{
							if (key.equals(ConfigKeys.SHOW_LAYOUT_WHEN_MINIMAP_IS_HIDDEN) && !manager.getCurrentLayout().isFloating())
							{
								return;
							}

							//clear positions so they can't be stale on layout swap only
							if (key.equals(ConfigKeys.ORB_LAYOUT))
							{
								widgetManager.clearForcedPosition(CompactOrbsManager.FLOATING_TARGETS);
								widgetManager.clearForcedPosition(Orbs.LOGOUT_X_STONE);
							}

							manager.setupCurrentLayout();
							manager.hideMinimapOnTabClose(config.hideMinimapWithSidePanel());

							//recompute the snapcorner from the configs
							if (key.equals(ConfigKeys.SHOW_LAYOUT_WHEN_MINIMAP_IS_HIDDEN) ||
								key.equals(ConfigKeys.ORB_LAYOUT))
							{
								manager.getSnapCornerConfigs();
							}
						}
					});
					break;
			}
		}
	}

	@Override
	public void resetConfiguration()
	{
		manager.isUpdatingProfile = true;
		clientThread.invoke(() -> manager.reload(true));
	}

	@Subscribe
	public void onProfileChanged(ProfileChanged event)
	{
		manager.migrateConfigs();

		manager.isUpdatingProfile = true;
		clientThread.invoke(() -> {
			spriteCache.clear();
			specTrackerOrb.redraw();
			manager.reload(false);
		});
	}

	@Subscribe
	public void onPluginChanged(PluginChanged event)
	{
		String name = event.getPlugin().getName().toLowerCase(Locale.ROOT);
		switch (name)
		{
			case ConfigGroup.Core.WIKI:
				clientThread.invokeLater(() ->
				{
					if (manager.isEditingLayout)
					{
						editManager.toggleEditMode(false);
					}
					else
					{
						manager.rebuildLayout();
					}
					manager.updateWikiBannerVisibility(false);
				});
				break;

			case ConfigGroup.Core.MINIMAP:
				//keep minimap hidden when the core minimap plugin is toggled (somewhat edge case)
				clientThread.invokeLater(() -> manager.hideMinimapOnTabClose(config.hideMinimapWithSidePanel()));
				break;
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		manager.addCustomMenuEntries(event.getMenuEntry());
	}

	@Override
	public void keyTyped(KeyEvent e)
	{
	}

	@Override
	public void keyPressed(KeyEvent e)
	{
		//will only get set if the native hotkey is a special character (non-special get consumed)
		if (runeLiteConfig.dragHotkey().matches(e))
		{
			manager.isNativeDragActive = true;
		}

		if (manager.isEditingLayout)
		{
			if (e.getKeyCode() == KeyEvent.VK_ESCAPE || config.hotkeyKeybind().matches(e))
			{
				if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
				{
					e.consume();
				}
				clientThread.invokeLater(() -> editManager.toggleEditMode(false));
			}
			return;
		}

		if (!config.hotkeyKeybind().matches(e))
		{
			return;
		}

		//during or after a cutscene, wait until the layout has settled before allowing toggles
		if (manager.isCutsceneActive)
		{
			return;
		}

		//let the hotkey toggle the minimap button in fixed mode if EDIT_MODE is not the selected option
		if (config.toggleOption() == HotkeyOptions.MINIMAP_BUTTON
			|| manager.isFixedMode() && config.toggleOption() != HotkeyOptions.EDIT_MODE)
		{
			manager.saveConfig(ConfigKeys.MINIMAP_TOGGLE_BUTTON, !config.hideMinimapToggle());
			return;
		}

		switch (config.toggleOption())
		{
			case MINIMAP:
				clientThread.invokeLater(() ->
				{
					manager.onMinimapToggle();
					if (manager.minimapButton != null)
					{
						manager.minimapButton.setSpriteId(widgetManager.getSpriteId(!manager.isMinimapHidden()));
					}
				});
				break;

			case DETACHED_MINIMAP:
				manager.saveConfig(ConfigKeys.ENABLE_MINIMAP_OVERLAY, !config.showMinimapInCompactView());
				break;

			case EDIT_MODE:
				clientThread.invokeLater(() -> editManager.toggleEditMode(true));
				break;
		}
	}

	@Override
	public void keyReleased(KeyEvent e)
	{
		if (runeLiteConfig.dragHotkey().matches(e))
		{
			manager.isNativeDragActive = false;
			if (manager.isFloating())
			{
				snapcorner.cornerOverlay = null;
			}
		}
	}

	@Subscribe
	public void onFocusChanged(FocusChanged event)
	{
		if (!event.isFocused() && manager.isNativeDragActive)
		{
			manager.isNativeDragActive = false;
			if (manager.isFloating())
			{
				snapcorner.cornerOverlay = null;
			}
		}
	}
}
