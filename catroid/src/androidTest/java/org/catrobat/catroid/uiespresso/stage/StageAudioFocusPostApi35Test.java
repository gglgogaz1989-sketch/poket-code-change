/*
 * Catroid: An on-device visual programming system for Android devices
 * Copyright (C) 2010-2026 The Catrobat Team
 * (<http://developer.catrobat.org/credits>)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * An additional term exception under section 7 of the GNU Affero
 * General Public License, version 3, is available at
 * http://developer.catrobat.org/license_additional_term
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.catrobat.catroid.uiespresso.stage;

import android.os.Build;

import org.catrobat.catroid.R;
import org.catrobat.catroid.content.Project;
import org.catrobat.catroid.content.Script;
import org.catrobat.catroid.content.bricks.PlaySoundBrick;
import org.catrobat.catroid.stage.StageActivity;
import org.catrobat.catroid.uiespresso.util.UiTestUtils;
import org.catrobat.catroid.uiespresso.util.rules.BaseActivityTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

@RunWith(AndroidJUnit4.class)
public class StageAudioFocusPostApi35Test {
	private static final String PROJECT_NAME = "dummyProject";
	private Project project;

	@Rule
	public BaseActivityTestRule<StageActivity> baseActivityTestRule = new
			BaseActivityTestRule<>(StageActivity.class, true, false);

	@Before
	public void setUp() {
		project = UiTestUtils.createDefaultTestProject(PROJECT_NAME);
	}

	@Test
	public void testRequestAndReleaseAudioFocusWithActivityInForeground() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
			Script startScript = UiTestUtils.getDefaultTestScript(project);
			startScript.addBrick(new PlaySoundBrick());
			baseActivityTestRule.launchActivity(null);

			assertTrue(baseActivityTestRule.getActivity().hasAudioFocus());

			pressBack();
			assertFalse(baseActivityTestRule.getActivity().hasAudioFocus());

			onView(withId(R.id.stage_dialog_button_continue)).perform(click());
			assertTrue(baseActivityTestRule.getActivity().hasAudioFocus());
		}
	}

	@Test
	public void testOnlyRequestAudioFocusWithSoundBrick() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
			baseActivityTestRule.launchActivity(null);

			assertFalse(baseActivityTestRule.getActivity().hasAudioFocus());
		}
	}
}
