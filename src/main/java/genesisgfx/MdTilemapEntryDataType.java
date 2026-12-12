package genesisgfx;

import ghidra.docking.settings.SettingsDefinition;
import ghidra.program.model.data.DataType;
import ghidra.program.model.data.DataTypeManager;

/** One nametable entry: PCCV HTTT TTTT TTTT. */
public class MdTilemapEntryDataType extends MdWordDataType {
	static final String NAME = "md_tilemap_entry";
	public static final MdTilemapEntryDataType dataType = new MdTilemapEntryDataType();

	public MdTilemapEntryDataType() {
		this(null);
	}

	public MdTilemapEntryDataType(DataTypeManager dtm) {
		super(NAME, dtm);
	}

	@Override
	public DataType clone(DataTypeManager dtm) {
		return dtm == getDataTypeManager() ? this : new MdTilemapEntryDataType(dtm);
	}

	@Override
	public String getDescription() {
		return "Mega Drive tilemap entry (priority, palette line, vflip, hflip, 11-bit tile index)";
	}

	/** The codec the region is stored with (absent means raw) and the map's width, tile set, first tile index and palette. */
	@Override
	protected SettingsDefinition[] getBuiltInSettingsDefinitions() {
		return GenesisTilemapSettings.definitions();
	}

	@Override
	public String getDefaultLabelPrefix() {
		return "MAP";
	}

	@Override
	protected String describe(int w) {
		return GenesisGfx.describeEntry(w);
	}
}
