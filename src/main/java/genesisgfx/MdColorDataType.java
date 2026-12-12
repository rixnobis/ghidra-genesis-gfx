package genesisgfx;

import ghidra.docking.settings.SettingsDefinition;
import ghidra.program.model.data.DataType;
import ghidra.program.model.data.DataTypeManager;

/** One CRAM colour word, 0000 BBB0 GGG0 RRR0. An array of 16 is one palette line. */
public class MdColorDataType extends MdWordDataType {
	static final String NAME = "md_color";
	public static final MdColorDataType dataType = new MdColorDataType();

	public MdColorDataType() {
		this(null);
	}

	public MdColorDataType(DataTypeManager dtm) {
		super(NAME, dtm);
	}

	@Override
	public DataType clone(DataTypeManager dtm) {
		return dtm == getDataTypeManager() ? this : new MdColorDataType(dtm);
	}

	@Override
	public String getDescription() {
		return "Mega Drive CRAM colour (0000 BBB0 GGG0 RRR0)";
	}

	/** The codec the region is stored with; absent means raw. */
	@Override
	protected SettingsDefinition[] getBuiltInSettingsDefinitions() {
		return new SettingsDefinition[] { GenesisCodecSetting.DEF };
	}

	@Override
	public String getDefaultLabelPrefix() {
		return "PAL";
	}

	@Override
	protected String describe(int w) {
		return String.format("#%06X b%d g%d r%d%s", GenesisGfx.wordToRgb(w), GenesisGfx.blue(w),
			GenesisGfx.green(w), GenesisGfx.red(w), GenesisGfx.hasStrayBits(w) ? " !" : "");
	}
}
