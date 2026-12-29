/*
 * Copyright (c) 2017, Adam <Adam@sigterm.info>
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
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.time.Duration;
import java.time.Instant;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.Prayer;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public class PrayerFlickOverlay extends Overlay
{
	private final Client client;
	private final CompactOrbsConfig config;

	private boolean prayersActive = false;
	private Instant startOfLastTick = Instant.now();

	@Inject
	private PrayerFlickOverlay(Client client, CompactOrbsConfig config)
	{
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		this.client = client;
		this.config = config;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.enablePrayerFlickHelper() || (!prayersActive && !config.prayerFlickAlwaysOn()))
		{
			return null;
		}

		Widget prayerIndicator = client.getWidget(InterfaceID.Orbs.PRAYER_INDICATOR);
		if (prayerIndicator == null || prayerIndicator.isHidden())
		{
			prayerIndicator = client.getWidget(InterfaceID.OrbsNomap.PRAYER_INDICATOR);
		}
		if (prayerIndicator == null || prayerIndicator.isHidden())
		{
			return null;
		}

		Rectangle2D bounds = prayerIndicator.getBounds().getBounds2D();
		if (bounds.getX() <= 0)
		{
			return null;
		}

		int orbInnerHeight = (int) bounds.getHeight();
		int orbInnerWidth = (int) bounds.getWidth();

		int orbInnerX = (int) bounds.getX();
		int orbInnerY = (int) bounds.getY();

		double t = getTickProgress();

		int xOffset = (int) Math.round((1 - Math.cos(t)) / 2 * (orbInnerWidth - 1));
		int indicatorHeight = 2 * (int) Math.round(Math.sin(t) * orbInnerHeight / 2);

		int yOffset = (orbInnerHeight - indicatorHeight) / 2;

		graphics.setColor(config.prayerFlickColor());
		graphics.fillRect(orbInnerX + xOffset, orbInnerY + yOffset, 1, indicatorHeight);
		return null;
	}

	private double getTickProgress()
	{
		long timeSinceLastTick = Duration.between(startOfLastTick, Instant.now()).toMillis();
		float tickProgress = (timeSinceLastTick % Constants.GAME_TICK_LENGTH) / (float) Constants.GAME_TICK_LENGTH;
		return tickProgress * Math.PI;
	}

	private boolean isAnyPrayerActive()
	{
		for (Prayer pray : Prayer.values())
		{
			if (client.getVarbitValue(pray.getVarbit()) == 1)
			{
				return true;
			}
		}

		return false;
	}

	public void onTick()
	{
		prayersActive = isAnyPrayerActive();
		startOfLastTick = Instant.now();
	}
}
