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

import static com.compactorbs.CompactOrbsConstants.ConfigGroup.GROUP_NAME;
import com.compactorbs.CompactOrbsConstants.ConfigKeys;
import com.compactorbs.CompactOrbsConstants.Layout;
import static com.compactorbs.CompactOrbsConstants.Layout.ORB_HEIGHT;
import static com.compactorbs.CompactOrbsConstants.Layout.ORB_WIDTH;
import com.compactorbs.widget.elements.Orbs;
import java.awt.Color;
import java.awt.event.KeyEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.FontType;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(GROUP_NAME)
public interface CompactOrbsConfig extends Config
{
	String LINE =
		"<table width='100%' cellpadding='0' cellspacing='0'>" +
			"<tr><td bgcolor='#4D4D4D' style='font-size: 0px; padding-top: 1px'></td></tr></table>";

	enum HorizontalAnchor
	{
		LEFT, RIGHT;

		public boolean isLeft()
		{
			return this == LEFT;
		}

		public boolean isRight()
		{
			return this == RIGHT;
		}
	}

	enum VerticalAnchor
	{
		TOP, BOTTOM;

		public boolean isTop()
		{
			return this == TOP;
		}

		public boolean isBottom()
		{
			return this == BOTTOM;
		}
	}

	@Getter
	@RequiredArgsConstructor
	enum TogglePlacement
	{
		DEFAULT(Layout.DEFAULT_MINIMAP_BUTTON_X, Layout.DEFAULT_MINIMAP_BUTTON_Y),
		ABOVE_XP(Layout.ABOVE_XP_MINIMAP_BUTTON_X, Layout.ABOVE_XP_MINIMAP_BUTTON_Y),
		BELOW_MAP(Layout.BELOW_MAP_MINIMAP_BUTTON_X, Layout.BELOW_MAP_MINIMAP_BUTTON_Y),
		BELOW_X(Layout.BELOW_X_MINIMAP_BUTTON_X, Layout.BELOW_X_MINIMAP_BUTTON_Y);

		private final int x;
		private final int y;
	}

	@Getter
	enum HotkeyOptions
	{
		MINIMAP_BUTTON,
		MINIMAP,
		DETACHED_MINIMAP,
		EDIT_MODE
	}

	@Getter
	@RequiredArgsConstructor
	enum OrbDisplayMode
	{
		VANILLA("Original", 27, 4, ORB_WIDTH, ORB_HEIGHT, 0),
		SMALL_TEXT("Compact (text)", 0, 0, ORB_HEIGHT, ORB_HEIGHT, 4),
		SMALL_ICON("Compact (icon)", 0, 0, ORB_HEIGHT, ORB_HEIGHT, 4),
		SMALL_BOTH("Compact (both)", 0, 0, ORB_HEIGHT, ORB_HEIGHT, 4);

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
	enum OrbTextShadowStyle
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

	@Getter
	enum OrbTextPosition
	{
		DEFAULT,
		ABOVE,
		BELOW,
		LEFT,
		RIGHT
	}

	//visible on the config panel
	@ConfigItem(
		keyName = ConfigKeys.ORB_LAYOUT,
		name = "Layout type",
		description = "Select a preferred layout type: <br>" +
			"-Vertical: arranges the orbs vertically <br>" +
			"-Horizontal: arranges the orbs horizontally, stacked <br>" +
			"-Horizontal-wide: arranges the orbs horizontally, un-stacked <br>" +
			"-Custom: enables user-defined positions (use Edit-mode) <br>" +
			"-Floating: enables individual repositioning using RuneLites native drag (alt)"
		,
		position = 0
	)
	default CompactOrbsLayout layout()
	{
		//let predefined layouts be opt-in now
		return CompactOrbsLayout.FLOATING;
	}

	@ConfigSection(
		name = "Layout Options",
		description = "",
		position = 1
	)
	String layout = "layout";

	@ConfigItem(
		keyName = ConfigKeys.ENABLE_NO_CLICKTHROUGH,
		name = "Prevent orb clickthrough",
		description = "When enabled, this option will prevent clicks from passing through the data orbs",
		section = layout,
		position = 0
	)
	default boolean enableNoClickthrough()
	{
		return false;
	}

	@Range(min = 0, max = 200)
	@ConfigItem(
		keyName = ConfigKeys.VERTICAL_Y_ADJUSTMENT,
		name = "Vertical offset",
		description = "Reduce the vertical position of the current compact-layout by the set value (min: 0, max:200)",
		section = layout,
		position = 1
	)
	default int verticalYAdjustment()
	{
		return 0;
	}

	@ConfigItem(
		keyName = ConfigKeys.VERTICAL_ANCHOR,
		name = "Vertical anchor",
		description = "Dictates where the layout will snap to, and the direction orbs move while reordering",
		section = layout,
		position = 2
	)
	default VerticalAnchor verticalAnchor()
	{
		return VerticalAnchor.BOTTOM;
	}

	@ConfigItem(
		keyName = ConfigKeys.HORIZONTAL_ANCHOR,
		name = "Horizontal anchor",
		description = "Dictates where the layout will snap to, and the direction orbs move while reordering",
		section = layout,
		position = 3
	)
	default HorizontalAnchor horizontalAnchor()
	{
		return HorizontalAnchor.RIGHT;
	}

	@ConfigItem(
		keyName = ConfigKeys.DISABLE_REORDERING,
		name = "Disable orb reordering",
		description = "Disable the reordering logic when orbs are hidden",
		section = layout,
		position = 4
	)
	default boolean disableReordering()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.LEAVE_EMPTY_SPACE,
		name = "Leave empty space",
		description = "Prevent other widgets from shifting towards orbs that have been reordered (preserves a gap between)",
		section = layout,
		position = 5
	)
	default boolean leaveEmptySpace()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.ENABLE_ORB_SWAPPING,
		name = "Enable orb swapping",
		description = "Will allow position swapping for the data orbs (can be modified via edit-mode, and will disable custom saved positions)",
		section = layout,
		position = 6
	)
	default boolean enableOrbSwapping()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_MINIMAP_WITH_SIDE_PANEL,
		name = "Hide orbs with inventory tab",
		description = "Hide the layout when the side panel tab is hidden (only works in resizable-modern)",
		section = layout,
		position = 7
	)
	default boolean hideMinimapWithSidePanel()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.SHOW_LAYOUT_WHEN_MINIMAP_IS_HIDDEN,
		name = "Show layout when maps hidden",
		description = "Prevent `Floating`s native drag positioning while the minimap is visible, similar to the compact layouts. <br>" +
			"Note: Orb swaps and custom positioning are left alone while the minimap is visible.",
		section = layout,
		position = 8
	)
	default boolean showLayoutWhenMinimapIsHidden()
	{
		return false;
	}

	@ConfigSection(
		name = "Orb Options",
		description = "Change the orbs style, text position, and text color.",
		closedByDefault = true,
		position = 2
	)
	String orb = "orb";

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_FONT_TYPE,
		name = "Font",
		description = "Change the font for the orb text, default: RuneScape Small.",
		section = orb,
		position = 0
	)
	default FontType orbOptionsFont()
	{
		return FontType.SMALL;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_TEXT_OPACITY,
		name = "Text opacity",
		description = "Adjust the opacity for all orb text. <br>" +
			"-Note: only applicable if a custom color isn't defined.",
		section = orb,
		position = 1
	)
	default int orbOptionsTextOpacity()
	{
		return 100;
	}

	@Range(max = 12)
	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_TEXT_OFFSET,
		name = "Text offset",
		description = "The gap between the orb and the text when repositioned (compact-only).",
		section = orb,
		position = 2
	)
	default int orbOptionsTextOffset()
	{
		return 2;
	}

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_TEXT_OUTLINE,
		name = "Enable outline",
		description = "Outlines the orbs text",
		section = orb,
		position = 3
	)
	default boolean enableorbOptionsTextOutline()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_USE_CUSTOM_COLORS,
		name = "Use custom colors",
		description = "Overrides the orbs default colors with the color below if applicable.",
		section = orb,
		position = 4
	)
	default boolean enableorbOptionsCustomColors()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hpHeader",
		name = "<html><body style='width: 160px; color: #ffffff;'>" +
			LINE +
			"<div style='text-align: center; margin-top: 4px; margin-bottom: 4px;'><font color='#dc8a00'>Hitpoints</font></div>" +
			LINE +
			"</body></html>",
		description = "",
		section = orb,
		position = 5
	)
	void hpHeader();

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_HP_STYLE,
		name = "Orb style",
		description = "Change the style of the orb.",
		section = orb,
		position = 6
	)
	default OrbDisplayMode dataOrbHPStyle()
	{
		return OrbDisplayMode.VANILLA;
	}

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_HP_TEXT_POS,
		name = "Text position",
		description = "Change the orbs text position (compact-only).",
		section = orb,
		position = 7
	)
	default OrbTextPosition dataOrbHPTextLocation()
	{
		return OrbTextPosition.DEFAULT;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_HP_TEXT_COL,
		name = "Text color",
		description = "Change the orbs text color (compact-only).",
		section = orb,
		position = 8
	)
	default Color dataOrbHPTextColor()
	{
		return null;
	}

	@ConfigItem(
		keyName = "prayHeader",
		name = "<html><body style='width: 160px; color: #ffffff;'>" +
			LINE +
			"<div style='text-align: center; margin-top: 4px; margin-bottom: 4px;'><font color='#dc8a00'>Prayer</font></div>" +
			LINE +
			"</body></html>",
		description = "",
		section = orb,
		position = 9
	)
	void prayHeader();

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_PRAY_STYLE,
		name = "Orb style",
		description = "Change the style of the orb.",
		section = orb,
		position = 10
	)
	default OrbDisplayMode dataOrbPrayStyle()
	{
		return OrbDisplayMode.VANILLA;
	}

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_PRAY_TEXT_POS,
		name = "Text position",
		description = "Change the orbs text position (compact-only).",
		section = orb,
		position = 11
	)
	default OrbTextPosition dataOrbPrayTextLocation()
	{
		return OrbTextPosition.DEFAULT;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_PRAY_TEXT_COL,
		name = "Text color",
		description = "Change the orbs text color (compact-only).",
		section = orb,
		position = 12
	)
	default Color dataOrbPrayTextColor()
	{
		return null;
	}

	@ConfigItem(
		keyName = "prayerFlickHelper",
		name = "Enable flick helper",
		description = "Show the prayer flick helper when praying.",
		section = orb,
		position = 13
	)
	default boolean enablePrayerFlickHelper()
	{
		return false;
	}

	@ConfigItem(
		keyName = "prayerFlickHelperAlwaysOn",
		name = "Always on",
		description = "Show the prayer flick helper regardless of if you're praying or not.",
		section = orb,
		position = 14
	)
	default boolean prayerFlickAlwaysOn()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "prayerFlickHelperColor",
		name = "Flick helper color",
		description = "Color of the flick helper on the prayer orb.",
		section = orb,
		position = 15
	)
	default Color prayerFlickColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		keyName = "prayerDoseIndicator",
		name = "Enable dose indicator",
		description = "Enables the prayer dose indicator.",
		section = orb,
		position = 16
	)
	default boolean enablePrayerDoseIndicator()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "prayerDoseOrbStartColor",
		name = "Dose indicator color",
		description = "Color of the flashing ring around the prayer orb when a potion should be drank.",
		section = orb,
		position = 17
	)
	default Color prayerDoseOrbStartColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		keyName = "prayerOverlayWarning",
		name = "<html><body style='width: 160px; color: #ff0000;'>" +
			"<b><i>Recommended</i></b>: <br>" +
			"&nbsp;In the <b>Prayer</b> plugin settings: <br>" +
			"&nbsp;-Disable <b>Prayer dose indicator</b> <br>" +
			"&nbsp;-Select any flick location besides </br>" +
			"&nbsp;&nbsp;<b>Prayer Orb</b> or <b>Both</b>" +
			"</body></html>",

		description = "",
		section = orb,
		position = 18
	)
	void prayerOverlayWarning();

	@ConfigItem(
		keyName = "runHeader",
		name = "<html><body style='width: 160px; color: #ffffff;'>" +
			LINE +
			"<div style='text-align: center; margin-top: 4px; margin-bottom: 4px;'><font color='#dc8a00'>Run Energy</font></div>" +
			LINE +
			"</body></html>",
		description = "",
		section = orb,
		position = 19
	)
	void runHeader();

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_RUN_STYLE,
		name = "Orb style",
		description = "Change the style of the orb",
		section = orb,
		position = 20
	)
	default OrbDisplayMode dataOrbRunStyle()
	{
		return OrbDisplayMode.VANILLA;
	}

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_RUN_TEXT_POS,
		name = "Text position",
		description = "Change the orbs text position (compact-only)",
		section = orb,
		position = 21
	)
	default OrbTextPosition dataOrbRunTextLocation()
	{
		return OrbTextPosition.DEFAULT;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_RUN_TEXT_COL,
		name = "Text color",
		description = "Change the orbs text color (compact-only)",
		section = orb,
		position = 22
	)
	default Color dataOrbRunTextColor()
	{
		return null;
	}

	@ConfigItem(
		keyName = "specHeader",
		name = "<html><body style='width: 160px; color: #ffffff;'>" +
			LINE +
			"<div style='text-align: center; margin-top: 4px; margin-bottom: 4px;'><font color='#dc8a00'>Spec Energy</font></div>" +
			LINE +
			"</body></html>",
		description = "",
		section = orb,
		position = 23
	)
	void specHeader();

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_SPEC_STYLE,
		name = "Orb style",
		description = "Change the style of the orb",
		section = orb,
		position = 24
	)
	default OrbDisplayMode dataOrbSpecStyle()
	{
		return OrbDisplayMode.VANILLA;
	}

	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_SPEC_TEXT_POS,
		name = "Text position",
		description = "Change the orbs text position (compact-only)",
		section = orb,
		position = 25
	)
	default OrbTextPosition dataOrbSpecTextLocation()
	{
		return OrbTextPosition.DEFAULT;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.ORB_OPTIONS_SPEC_TEXT_COL,
		name = "Text color",
		description = "Change the orbs text color (compact-only)",
		section = orb,
		position = 26
	)
	default Color dataOrbSpecTextColor()
	{
		return null;
	}

	@ConfigSection(
		name = "Toggle Button",
		description = "",
		closedByDefault = true,
		position = 3
	)
	String button = "button";

	@ConfigItem(
		keyName = ConfigKeys.MINIMAP_TOGGLE_BUTTON,
		name = "Hide the toggle button",
		description = "Hide/show the minimap toggle button",
		section = button,
		position = 0
	)
	default boolean hideMinimapToggle()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.RIGHT_CLICK_TOGGLE_BUTTONS,
		name = "Right click the toggle button",
		description = "Deprioritizes the toggle menu so it requires a right-click to interact with",
		section = button,
		position = 1
	)
	default boolean rightClickToggleButtons()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.MINIMAP_BUTTON_PLACEMENT,
		name = "Toggle location",
		description = "Select the desired location of the toggle button while the minimap is visible",
		section = button,
		position = 2
	)
	default TogglePlacement minimapTogglePlacement()
	{
		return TogglePlacement.DEFAULT;
	}

	@ConfigSection(
		name = "Hotkey",
		description = "",
		closedByDefault = true,
		position = 4
	)
	String hotkey = "hotkey";

	@ConfigItem(
		keyName = ConfigKeys.HOTKEY_KEYBIND,
		name = "Keybind",
		description = "Keybind used to toggle the option selected option <br>" +
			"-Warning: a modified is recommended (e.g. Shift, Ctrl, Alt)",
		section = hotkey,
		position = 0
	)
	default Keybind hotkeyKeybind()
	{
		return new Keybind(KeyEvent.VK_INSERT, KeyEvent.SHIFT_DOWN_MASK);
	}

	@ConfigItem(
		keyName = ConfigKeys.HOTKEY_TOGGLE_OPTION,
		name = "Select toggle",
		description = "Select what the hotkey will control",
		section = hotkey,
		position = 1
	)
	default HotkeyOptions toggleOption()
	{
		return HotkeyOptions.MINIMAP_BUTTON;
	}

	@ConfigSection(
		name = "Detached Minimap",
		description = "",
		closedByDefault = true,
		position = 99
	)
	String minimapOverlay = "minimapOverlay";

	@ConfigItem(
		keyName = ConfigKeys.ENABLE_MINIMAP_OVERLAY,
		name = "Show while in compact view",
		description = "Show a functional minimap that is detached from the orbs while in compact view <br>" +
			"Warning: this minimap is not supported by plugins that display overlays on the minimap (names, marker tiles, lines, etc.)",
		section = minimapOverlay,
		position = 0
	)
	default boolean showMinimapInCompactView()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.ENABLE_OVERLAY_TOGGLE_OPTION,
		name = "Show toggle on the minimap button",
		description = "Display an option on the minimap button to hide/show the detached minimap",
		section = minimapOverlay,
		position = 1
	)
	default boolean showToggleOnMinimapButton()
	{
		return true;
	}

	@ConfigItem(
		keyName = ConfigKeys.ENABLE_LOGOUT_X_OVERLAY,
		name = "Show Logout-X",
		description = "Show a functional Logout-X on the detached minimap (only works in resizable-modern) <br>",
		section = minimapOverlay,
		position = 2
	)
	default boolean showOverlayLogoutX()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.DETACH_UTILITY_ORBS,
		name = "Detach utility orbs",
		description = "Position the `utility` orbs around the detached minimap",
		section = minimapOverlay,
		position = 3
	)
	default boolean detachUtilityOrbs()
	{
		return false;
	}

	@ConfigSection(
		name = "Spec Tracker",
		description = "Enable and customize an additional orb, used to track special attack energy or stacks",
		closedByDefault = true,
		position = 100
	)
	String qol = "qol";

	@ConfigItem(
		keyName = ConfigKeys.HIDE_SPEC_ENERGY_METER,
		name = "Hide native spec energy meter",
		description = "Hide the native meter on the Special attack orb",
		section = qol,
		position = 0
	)
	default boolean hideSpecEnergyMeter()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.SHOW_SPEC_REGEN_METER,
		name = "Show spec regen meter",
		description = "Show a ring around the special attack orb. (Disable `Regen Meters` spec. attack meter)",
		section = qol,
		position = 1
	)
	default boolean showSpecRegenMeter()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.APPLY_COLORS_TO_NATIVE_SPEC,
		name = "Apply colors to native spec orb",
		description = "Apply the colors below to the native spec orb. <br>" +
			"When the tracker orb is enabled, colors will be applied regardless for non-energy based specs",
		section = qol,
		position = 2
	)
	default boolean applyColorsToNativeSpec()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.SHOW_SPEC_TRACKER_ORB,
		name = "Show tracker orb",
		description = "Show an additional orb that tracks spec energy state",
		section = qol,
		position = 3
	)
	default boolean showSpecTrackerOrb()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.SHOW_SPEC_TRACKER_REGEN_METER,
		name = "Show tracker regen meter",
		description = "Show a ring around the tracker orb",
		section = qol,
		position = 4
	)
	default boolean showTrackerOrbRegenMeter()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.PREVENT_TRACKER_ORB_CLICKTHROUGH,
		name = "Prevent tracker orb clickthrough",
		description = "Prevents clicks from passing through the tracker orb",
		section = qol,
		position = 5
	)
	default boolean trackerOrbPreventClickThrough()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.SPEC_TRACKER_ORB_TEXT_COLOR,
		name = "Text color",
		description = "Recolor the text displayed on the tracker orb",
		section = qol,
		position = 6
	)
	default Color specTrackerOrbTextColor()
	{
		return null;
	}

	@ConfigItem(
		keyName = ConfigKeys.SPEC_TRACKER_ORB_TEXT_SHADOW_COLOR,
		name = "Text shadow color",
		description = "Recolor the shadow/outline of the text displayed on the tracker orb",
		section = qol,
		position = 7
	)
	default Color specTrackerOrbTextShadowColor()
	{
		return null;
	}

	@ConfigItem(
		keyName = ConfigKeys.SPEC_TRACKER_ORB_TEXT_SHADOW_STYLE,
		name = "Shadow style",
		description = "Show a drop shadow, or outline for the tracker orb text",
		section = qol,
		position = 8
	)
	default OrbTextShadowStyle specTrackerOrbTextShadowStyle()
	{
		return OrbTextShadowStyle.VANILLA;
	}

	@ConfigItem(
		keyName = ConfigKeys.SPEC_TRACKER_ORB_MODE,
		name = "Orb size",
		description = "Show a vanilla sized orb or a compact version",
		section = qol,
		position = 9
	)
	default OrbDisplayMode displayMode()
	{
		return OrbDisplayMode.VANILLA;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_ORB_COLOR,
		name = "Orb color",
		description = "Recolor the orb filler for the native orb",
		section = qol,
		position = 10
	)
	default Color specQoLOrbColor()
	{
		return null;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_ORB_EMPTY_COLOR,
		name = "Orb empty color",
		description = "Recolor the empty background behind the orb filler for the native orb",
		section = qol,
		position = 11
	)
	default Color specQoLOrbEmptyColor()
	{
		return null;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_ORB_REGEN_COLOR,
		name = "Regen color",
		description = "Recolor the regen meter for the native orb",
		section = qol,
		position = 12
	)
	default Color specQoLOrbRegenColor()
	{
		return null;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_SRA_ORB_COLOR,
		name = "Soulreaper axe orb",
		description = "Recolor the orb filler for the Soulreaper axe",
		section = qol,
		position = 13
	)
	default Color specQoLSraOrbColor()
	{
		return new Color(0x8D4BD3);
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_SRA_ORB_EMPTY_COLOR,
		name = "Soulreaper axe empty",
		description = "Recolor the empty background behind the filler for the Soulreaper axe",
		section = qol,
		position = 14
	)
	default Color specQoLSraOrbEmptyColor()
	{
		return null;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_SRA_ORB_REGEN_COLOR,
		name = "Soulreaper axe regen",
		description = "Recolor the regen meter for the Soulreaper axe",
		section = qol,
		position = 15
	)
	default Color specQoLSraOrbRegenColor()
	{
		return new Color(0xcb45e6);
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_RONDACHE_ORB_COLOR,
		name = "Rondache orb",
		description = "Recolor the orb filler for the Rondache",
		section = qol,
		position = 16
	)
	default Color specQoLRondacheOrbColor()
	{
		return new Color(0x5790b5);
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_RONDACHE_ORB_EMPTY_COLOR,
		name = "Rondache empty",
		description = "Recolor the empty background behind the filler for the Rondache",
		section = qol,
		position = 17
	)
	default Color specQoLRondacheOrbEmptyColor()
	{
		return null;
	}

	@Alpha
	@ConfigItem(
		keyName = ConfigKeys.SPEC_QOL_RONDACHE_ORB_REGEN_COLOR,
		name = "Rondache meter",
		description = "Recolor the regen meter for the Rondache",
		section = qol,
		position = 18
	)
	default Color specQoLRondacheOrbRegenColor()
	{
		return new Color(0x94CDF8);
	}

	@ConfigSection(
		name = "Troubleshoot",
		description = "Useful if you're having issues or questions",
		closedByDefault = true,
		position = 200
	)
	String readme = "troubleshoot";

	@ConfigItem(
		keyName = "troubleshootReadMe",
		name = "<html><body style='color: #ffffff;'>" +
			"Please read the plugin page for<br/>" +
			"additional information.<br/>" +
			"<br/>" +
			"-You can access the plugin page by<br/>" +
			"&nbsp;right-clicking the plugin name above<br/>" +
			"&nbsp;and selecting `Support`" +
			"<br/><br/>" + LINE + "<br/>" +
			"If you're experiencing issues,<br/>" +
			"noticing conflicts with other plugins,<br/>" +
			"or need general help, feel free<br/>" +
			"to open an issue on Github.<br/>" +
			"<br/>" +
			"-To open an issue from the plugin<br/>" +
			"&nbsp;page: click the `Feedback & Issues`<br/>" +
			"&nbsp;banner link, or the `Report an issue`<br/>" +
			"&nbsp;link in the top right" +
			"</body></html>",
		description = "",
		position = 0,
		section = readme
	)
	void readme();

	//hidden from the config panel
	@ConfigItem(
		keyName = ConfigKeys.MINIMAP,
		name = "Hide minimap",
		description = "",
		hidden = true
	)
	default boolean hideMinimap()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.COMPASS,
		name = "Hide compass",
		description = "",
		hidden = true
	)
	default boolean hideCompass()
	{
		return false;
	}

	//orb swapping
	@ConfigItem(
		keyName = ConfigKeys.HP_ORB_SLOT,
		name = "Compact HP slot",
		description = "",
		hidden = true
	)
	default Orbs orbInHPSlot()
	{
		return Orbs.HP_ORB_CONTAINER;
	}

	@ConfigItem(
		keyName = ConfigKeys.PRAYER_ORB_SLOT,
		name = "Compact Prayer slot",
		description = "",
		hidden = true
	)
	default Orbs orbInPrayerSlot()
	{
		return Orbs.PRAYER_ORB_CONTAINER;
	}

	@ConfigItem(
		keyName = ConfigKeys.RUN_ORB_SLOT,
		name = "Compact Run slot",
		description = "",
		hidden = true
	)
	default Orbs orbInRunSlot()
	{
		return Orbs.RUN_ORB_CONTAINER;
	}

	@ConfigItem(
		keyName = ConfigKeys.SPECIAL_ORB_SLOT,
		name = "Compact Spec slot",
		description = "",
		hidden = true
	)
	default Orbs orbInSpecialSlot()
	{
		return Orbs.SPEC_ORB_CONTAINER;
	}

	@ConfigItem(
		keyName = ConfigKeys.HP_ORB_SLOT_VANILLA,
		name = "Vanilla HP slot",
		description = "",
		hidden = true
	)
	default Orbs orbInHpSlotVanilla()
	{
		return Orbs.HP_ORB_CONTAINER;
	}

	@ConfigItem(
		keyName = ConfigKeys.PRAYER_ORB_SLOT_VANILLA,
		name = "Vanilla Prayer slot",
		description = "",
		hidden = true
	)
	default Orbs orbInPrayerSlotVanilla()
	{
		return Orbs.PRAYER_ORB_CONTAINER;
	}

	@ConfigItem(
		keyName = ConfigKeys.RUN_ORB_SLOT_VANILLA,
		name = "Vanilla Run slot",
		description = "",
		hidden = true
	)
	default Orbs orbInRunSlotVanilla()
	{
		return Orbs.RUN_ORB_CONTAINER;
	}

	@ConfigItem(
		keyName = ConfigKeys.SPECIAL_ORB_SLOT_VANILLA,
		name = "Vanilla Spec slot",
		description = "",
		hidden = true
	)
	default Orbs orbInSpecialSlotVanilla()
	{
		return Orbs.SPEC_ORB_CONTAINER;
	}

	//orb hiding
	@ConfigItem(
		keyName = ConfigKeys.HIDE_HP,
		name = "Hide Hp",
		description = "",
		hidden = true
	)
	default boolean hideHp()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_PRAYER,
		name = "Hide Prayer",
		description = "",
		hidden = true
	)
	default boolean hidePray()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_RUN,
		name = "Hide Run",
		description = "",
		hidden = true
	)
	default boolean hideRun()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_SPEC,
		name = "Hide Special",
		description = "",
		hidden = true
	)
	default boolean hideSpec()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_XP,
		name = "Hide XP",
		description = "",
		hidden = true
	)
	default boolean hideXp()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_WORLD,
		name = "Hide World Map",
		description = "",
		hidden = true
	)
	default boolean hideWorld()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_STORE,
		name = "Hide Store",
		description = "",
		hidden = true
	)
	default boolean hideStore()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_ACTIVITY,
		name = "Hide Activity Advisor",
		description = "",
		hidden = true
	)
	default boolean hideActivity()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_WIKI,
		name = "Hide Wiki banner",
		description = "",
		hidden = true
	)
	default boolean hideWiki()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_LOGOUT_X,
		name = "Hide Logout-X",
		description = "",
		hidden = true
	)
	default boolean hideLogout()
	{
		return false;
	}

	@ConfigItem(
		keyName = ConfigKeys.HIDE_GRID,
		name = "Hide Grid Master (Legacy)",
		description = "",
		hidden = true
	)
	default boolean hideGrid()
	{
		return false;
	}

}
