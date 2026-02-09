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

package org.catrobat.catroid.test.mockutils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import org.catrobat.catroid.CatroidApplication;
import org.catrobat.catroid.ProjectManager;
import org.catrobat.catroid.R;
import org.catrobat.catroid.common.ScreenValues;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public final class MockUtil {

	private static boolean isInitialized = false;
	private static File fileDir;
	private static File cacheDir;
	private static final String FILE_DIR_NAME = "fileDir";
	private static final String CACHE_DIR_NAME = "cacheDir";

	private static MockedStatic<CatroidApplication> catroidApplicationMockedStatic;
	private static Context contextMock;
	private static PackageManager packageManagerMock;

	private MockUtil() {
		throw new AssertionError();
	}

	public static void initializeStaticsAndSingletons() {
		if (isInitialized) {
			return;
		}

		try {
			catroidApplicationMockedStatic = Mockito.mockStatic(CatroidApplication.class);
			contextMock = Mockito.mock(Context.class);
			packageManagerMock = Mockito.mock(PackageManager.class);

			// App Context:
			// Lives until JVM shutdown without explicit close
			catroidApplicationMockedStatic.when(CatroidApplication::getAppContext)
					.thenReturn(contextMock);

			// Context:
			when(contextMock.getPackageManager()).thenReturn(packageManagerMock);
			when(contextMock.getPackageName()).thenReturn("testStubPackage");
			when(contextMock.getString(R.string.background)).thenReturn("Background");
			when(contextMock.getString(eq(R.string.look_request_http_error_message), any(), any()))
					.thenReturn("HTTP Error");
			PackageInfo packageInfoStub = new PackageInfo();
			packageInfoStub.versionName = "testStub";
			try {
				when(packageManagerMock.getPackageInfo(any(String.class), anyInt())).thenReturn(packageInfoStub);
			} catch (PackageManager.NameNotFoundException e) {
				throw new RuntimeException(e);
			}

			// ProjectManager:
			if (ProjectManager.getInstance() != null) {
				throw new RuntimeException("ProjectManager instance should be null before initializing MockUtil");
			}
			new ProjectManager(contextMock);

			// Constants and FlavoredConstants:
			File testResourcesDir = new File("src/test/resources");
			fileDir = new File(testResourcesDir, FILE_DIR_NAME);
			cacheDir = new File(testResourcesDir, CACHE_DIR_NAME);
			fileDir.mkdirs();
			cacheDir.mkdirs();
			fileDir.deleteOnExit();
			cacheDir.deleteOnExit();
			when(contextMock.getFilesDir()).thenReturn(fileDir);
			when(contextMock.getCacheDir()).thenReturn(cacheDir);
			Class.forName("org.catrobat.catroid.common.FlavoredConstants");
			Class.forName("org.catrobat.catroid.common.Constants");

			ScreenValues.setToDefaultScreenSize();

			isInitialized = true;
		} catch (Exception e) {
			throw new RuntimeException("Failed to initialize MockUtil", e);
		}
	}

	public static Context getApplicationContextMock() {
		initializeStaticsAndSingletons();
		return contextMock;
	}

	public static void cleanUpFiles() {
		if (!isInitialized) {
			return;
		}

		if (fileDir != null && fileDir.exists()) {
			deleteDirectoryContent(fileDir);
		}
		if (cacheDir != null && cacheDir.exists()) {
			deleteDirectoryContent(cacheDir);
		}
	}

	private static void deleteDirectoryContent(File directory) {
		File[] files = directory.listFiles();
		if (files != null) {
			for (File file : files) {
				if (file.isDirectory()) {
					deleteDirectoryContent(file);
				}
				file.delete();
			}
		}
	}
}
