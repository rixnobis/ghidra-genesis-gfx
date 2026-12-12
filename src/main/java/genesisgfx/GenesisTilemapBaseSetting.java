package genesisgfx;

import ghidra.docking.settings.Settings;

/**
 * First tile index of a defined tilemap: the VRAM tile number its tile set is loaded at. Saved with the data in the program and editable from the
 * listing's Data Settings dialog. 0 (or absent) means "not set", which is also the default index.
 */
public class GenesisTilemapBaseSetting extends GenesisTilemapNumberSetting {
	public static final String KEY = "genesis_tilemap_base_tile";
	public static final int MAX = 0x7ff;
	public static final GenesisTilemapBaseSetting DEF = new GenesisTilemapBaseSetting();

	private GenesisTilemapBaseSetting() {
		super(KEY, MAX, true, "First tile index",
			"VRAM tile index the tilemap's tile set is loaded at; 0 means not set");
	}

	/** The stored first tile index, 0 when unset or out of range. */
	public int getBase(Settings settings) {
		return get(settings);
	}

	/** Stores the first tile index; 0 or less clears it. */
	public void setBase(Settings settings, int base) {
		set(settings, base);
	}
}
