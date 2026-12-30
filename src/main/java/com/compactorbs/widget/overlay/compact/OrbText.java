/*
 * Copyright (c) 2025, cue <https://github.com/its-cue>
 *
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

package com.compactorbs.widget.overlay.compact;

import com.compactorbs.CompactOrbsConfig;
import com.compactorbs.CompactOrbsConfig.OrbDisplayMode;
import static com.compactorbs.CompactOrbsConfig.OrbTextPosition.DEFAULT;
import static com.compactorbs.CompactOrbsConstants.ConfigKeys.OVERLAY_PREFIX;
import com.compactorbs.CompactOrbsConstants.Layout;
import static com.compactorbs.CompactOrbsConstants.Layout.ORB_HEIGHT;
import static com.compactorbs.CompactOrbsConstants.Layout.ORB_WIDTH;
import com.compactorbs.CompactOrbsManager;
import com.compactorbs.widget.TargetWidget;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

@Slf4j
public class OrbText extends Overlay
{
	private final Client client;
	private final CompactOrbsManager manager;
	private final CompactOrbsConfig config;
	private final TargetWidget target;

	public OrbText(Client client, CompactOrbsManager manager, CompactOrbsConfig config, TargetWidget target)
	{
		this.client = client;
		this.manager = manager;
		this.target = target;
		this.config = config;

		//render above the regen meter
		setPriority(2.0f);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPosition(OverlayPosition.DYNAMIC);
	}

	@Override
	public String getName()
	{
		return OVERLAY_PREFIX + OrbOptions.get(target.getComponentId()).name() + "_TEXT";
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Widget widget = getOrbWidget();
		final Widget text = getOrbTextWidget();
		if (widget == null || widget.isHidden() || text == null || manager.isMinimapMinimized)
		{
			return null;
		}

		final OrbDisplayMode mode = manager.getDataOrbStyle(target);
		if (mode.isVanilla() || !mode.showsText())
		{
			return null;
		}

		graphics.setFont(config.orbOptionsFont().getFont());

		final String value = text.getText();

		int curX = 0;
		int curY = 0;
		//adjust x/y based on the map containers relative pos instead of the orbs
		if (!manager.isFloating() || manager.isFloating() && manager.showLayoutWhenMinimapIsHidden())
		{
			Widget parent = getParent();
			if (parent != null)
			{
				final boolean noOffset = manager.isCompactLayout() || manager.isFixedMode() ||
					(manager.isFloating() && manager.showLayoutWhenMinimapIsHidden() && manager.isMinimapHidden());

				final int offsetY = noOffset ? 0 : Layout.ORBS_CONTAINER_OFFSET_Y;
				final int verticalOffset = manager.isMinimapHidden() ? manager.clampVerticalY() : 0;
				curX = parent.getRelativeX() + manager.getLayoutXOffset();
				curY = parent.getRelativeY() + (manager.getLayoutYOffset() - verticalOffset) + offsetY;
			}
		}

		final int x = curX + widget.getRelativeX() + (ORB_WIDTH - ORB_HEIGHT);
		final int y = curY + widget.getRelativeY();
		final int gap = config.orbOptionsTextOffset();

		final Rectangle bounds = graphics.getFont()
			.createGlyphVector(graphics.getFontRenderContext(), value)
			.getPixelBounds(graphics.getFontRenderContext(), 0, 0);

		int left = x + (mode.getWidth() - bounds.width) / 2;
		int top = y + (mode.getHeight() - bounds.height) / 2;

		switch (manager.getDataOrbTextPos(target))
		{
			case ABOVE:
				top = y - gap - bounds.height;
				break;
			case BELOW:
				top = y + gap + mode.getHeight();
				break;
			case LEFT:
				left = x - gap - bounds.width;
				break;
			case RIGHT:
				left = x + gap + mode.getWidth();
				break;
		}

		if (mode.isSmallBoth() && manager.getDataOrbTextPos(target) == DEFAULT)
		{
			top = y + mode.getHeight() - bounds.height - 3;
		}

		final int textX = left - bounds.x;
		final int textY = top - bounds.y;

		final Color custom = getDataOrbTextColor();
		final boolean useCustom = custom != null && config.enableorbOptionsCustomColors();
		final int color = useCustom ? custom.getRGB() : text.getTextColor();
		final int alpha = useCustom ? custom.getAlpha() : config.orbOptionsTextOpacity();
		final float alphaDivisor = useCustom ? 255f : 100f;

		graphics.setComposite(AlphaComposite.getInstance(
			AlphaComposite.SRC_OVER, alpha / alphaDivisor));

		graphics.setColor(Color.BLACK);
		graphics.drawString(value, textX + 1, textY + 1);

		if (config.enableorbOptionsTextOutline())
		{
			graphics.drawString(value, textX - 1, textY);
			graphics.drawString(value, textX + 1, textY);
			graphics.drawString(value, textX, textY - 1);
			graphics.drawString(value, textX, textY + 1);
		}

		graphics.setColor(new Color(color));
		graphics.drawString(value, textX, textY);

		return new Dimension(bounds.width, bounds.height);
	}

	private Widget getOrbWidget()
	{
		return client.getWidget(target.getComponentId());
	}

	private Widget getOrbTextWidget()
	{
		return client.getWidget(target.getTextId());
	}

	private Widget getParent()
	{
		Widget universe = getOrbWidget().getParent();
		if (universe != null)
		{
			Widget orbs = universe.getParent();
			if (orbs != null)
			{
				//map container
				return orbs.getParent();
			}
		}
		return null;
	}

	private Color getDataOrbTextColor()
	{
		return OrbOptions.get(target.getComponentId()).getColor().apply(config);
	}
}
