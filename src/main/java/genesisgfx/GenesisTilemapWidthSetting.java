package genesisgfx;

import ghidra.docking.settings.Settings;

/**
 * Width of a defined tilemap in cells. Saved with the data in the program and editable from the
 * listing's Data Settings dialog. 0 (or absent) means "not set": the preview guesses.
 */
public class GenesisTilemapWidthSetting extends GenesisTilemapNumberSetting {
	public static final String KEY = "genesis_tilemap_width";
	public static final int MAX = 512;
	public static final GenesisTilemapWidthSetting DEF = new GenesisTilemapWidthSetting();

	private GenesisTilemapWidthSetting() {
		super(KEY, MAX, false, "Width (cells)",
			"Width of this tilemap in cells; 0 means not set (the preview guesses)");
	}

	/** The stored width in cells, 0 when unset or out of range. */
	public int getWidth(Settings settings) {
		return get(settings);
	}

	/** Stores the width; 0 or less clears it. */
	public void setWidth(Settings settings, int width) {
		set(settings, width);
	}
}
