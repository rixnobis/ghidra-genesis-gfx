package genesisgfx;

import ghidra.docking.settings.Settings;
import ghidra.program.model.data.BuiltIn;
import ghidra.program.model.data.CategoryPath;
import ghidra.program.model.data.DataTypeManager;
import ghidra.program.model.mem.MemBuffer;
import ghidra.program.model.scalar.Scalar;

/** One big-endian 16-bit word (a CRAM colour or a nametable entry), shown as {@link #describe}. */
public abstract class MdWordDataType extends BuiltIn {
	protected MdWordDataType(String name, DataTypeManager dtm) {
		super(CategoryPath.ROOT, name, dtm);
	}

	/** The listing representation of one word. */
	protected abstract String describe(int word);

	@Override
	public int getLength() {
		return 2;
	}

	@Override
	public String getMnemonic(Settings settings) {
		return getName();
	}

	private static int word(MemBuffer buf) {
		byte[] b = new byte[2];
		if (buf.getBytes(b, 0) != 2) {
			return -1;
		}
		return GenesisGfx.readWord(b, 0);
	}

	@Override
	public Object getValue(MemBuffer buf, Settings settings, int length) {
		int w = word(buf);
		return w < 0 ? null : new Scalar(16, w, false);
	}

	@Override
	public Class<?> getValueClass(Settings settings) {
		return Scalar.class;
	}

	@Override
	public String getRepresentation(MemBuffer buf, Settings settings, int length) {
		int w = word(buf);
		return w < 0 ? "??" : describe(w);
	}
}
