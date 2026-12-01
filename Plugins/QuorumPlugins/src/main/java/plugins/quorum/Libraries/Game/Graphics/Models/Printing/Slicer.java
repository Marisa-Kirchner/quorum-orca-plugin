package plugins.quorum.Libraries.Game.Graphics.Models.Printing;

import quorum.Libraries.Containers.Number32BitArray_;
import quorum.Libraries.Containers.Integer32BitArray_;
import quorum.Libraries.Containers.Number32BitArray;
import quorum.Libraries.Containers.Integer32BitArray;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

public class Slicer {
	public java.lang.Object me_ = null;

	// #### CONSTANTS ####
	public static final String WINDOWS = "Windows";
	public static final String MAC = "Mac";
	public static final String LINUX = "Linux";
	// public static final String SLICER_LIB_FOLDER = "QuorumSlicer";

	// #### VARIABLES ####
	private static boolean isLoaded = false;
	// private static File loadedLibrary = null;
	public final Map<String, String> overrideSettings = new LinkedHashMap<>();

	// #### C++ FUNCTIONS ####
	private static native String SliceOrca(float[] vertices, int[] indices, 
		String settings, String filament, String outputFolder, String gcode,
		String[] keys, String[] values);
	private static native String checkSetting(String key, String value);
	private static native String getDefault(String key);
	
	// #### FUNCTION DEFINITIONS ####

	// ---- Loading Library ----
	private static String GetOS() {
		String os = System.getProperty("os.name", "");

		if (os.startsWith("Windows")) 
			return WINDOWS;
		if (os.startsWith("Mac OS X"))
			return MAC;
		if (os.startsWith("Linux"))
			return LINUX;

		// OrcaSlicer can't run on anything else
		throw new RuntimeException("Error: OrcaSlicer only works on Windows, Mac, or Linux.");
	}

	private static String GetLibraryName(String os) {
		if (os.equals(WINDOWS))
			return "QuorumSlicer.dll";
		else if (os.equals(MAC))
			return "libQuorumSlicer.dylib";
		else
			return "libQuorumSlicer.so";
	}

	// TODO
	private static void LoadLibrary() {
		if (isLoaded == true) {
			return;
		}

		String os = GetOS();
		String libraryName = GetLibraryName(os);
		File library; // TODO need to set

		try {
			System.load(library.getAbsolutePath());
		} 
		catch (UnsatisfiedLinkError e) {
			throw new RuntimeException("Error: Could not load the library.");
		}

		loadedLibrary = library;
		isLoaded = true;
	}

	// ---- Slicing Funcitons ----

	public String SliceJava(Number32BitArray_ vertices, Integer32BitArray_ indices, 
		String settings, String filament, String outputFolder, String gcode) {

		float[] ver = Floats(vertices);
		int[] ind = Ints(indices);

		if (ver.length == 0 || ind.length == 0) {
			throw new RuntimeException("Error: There are no vertices or indices.");
		}

		LoadLibrary();

		String[] keys = overrideSettings.keySet().toArray(new String[0]);
		String[] values = overrideSettings.values().toArray(new String[0]);

		// Call C++
		try {
			return SliceOrca(ver, ind, settings, filament, outputFolder, gcode, keys, values);
		}
		catch (UnsatisfiedLinkError error) {
			throw new RuntimeException("Error: The library is out of date. ", error);
		}
	}

	public String SetSettingJava(String key, String value) {
		LoadLibrary();

		String result = checkSetting(key, value);

		if (result.isEmpty()) {
			overrideSettings.put(key, value);
		}

		return result;
	}

	public String GetSetting(String key) {
		LoadLibrary();

		String setting = overrideSettings.get(key);
		
		if (setting != null) {
			return setting;
		}
		else {
			return getDefault(key);
		}
	}

	public void ClearSetting(String key) {
		overrideSettings.remove(key);
	}

	// ---- Helper Functions ----

	// Convert Quorum Number32BitArray into Java float array
	private static float[] Floats(Number32BitArray_ array) {
		if (array == null) {
			return new float[0];
		}

		float[] result = ((Number32BitArray) array).plugin_.floats;
		if (result == null) {
			return new float[0];
		}
		else {
			return result;
		}
	}

	// Convert Quorum Integer32BitArray into Java integer array
	private static int[] Ints(Integer32BitArray_ array) {
		if (array == null) {
			return new int[0];
		}

		int[] result = ((Integer32BitArray) array).plugin_.ints;
		if (result == null) {
			return new int[0];
		}
		else {
			return result;
		}
	}


} /* End of Slicer Class */
