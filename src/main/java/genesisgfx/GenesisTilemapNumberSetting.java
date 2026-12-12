package genesisgfx;

import java.math.BigInteger;

import ghidra.docking.settings.NumberSettingsDefinition;
import ghidra.docking.settings.Settings;

/**
 * A number from 1 to a maximum saved with a defined tilemap and editable from the listing's Data
 * Settings dialog. 0 (or absent) means "not set".
 */
public abstract class GenesisTilemapNumberSetting implements NumberSettingsDefinition {
	private final String key;
	private final int max;
	private final boolean hex;
	private final String name;
	private final String description;

	protected GenesisTilemapNumberSetting(String key, int max, boolean hex, String name, String description) {
		this.key = key;
		this.max = max;
		this.hex = hex;
		this.name = name;
		this.description = description;
	}

	/** The stored number, 0 when unset or out of range. */
	protected int get(Settings settings) {
		Long v = settings == null ? null : settings.getLong(key);
		return v == null || v < 1 || v > max ? 0 : (int) (long) v;
	}

	/** Stores the number; 0 or less clears it. */
	protected void set(Settings settings, int value) {
		if (value <= 0) {
			settings.clearSetting(key);
		}
		else {
			settings.setLong(key, Math.min(value, max));
		}
	}

	@Override
	public long getValue(Settings settings) {
		return get(settings);
	}

	@Override
	public void setValue(Settings settings, long value) {
		set(settings, (int) Math.max(0, Math.min(value, max)));
	}

	@Override
	public BigInteger getMaxValue() {
		return BigInteger.valueOf(max);
	}

	@Override
	public boolean allowNegativeValue() {
		return false;
	}

	@Override
	public boolean isHexModePreferred() {
		return hex;
	}

	@Override
	public String getValueString(Settings settings) {
		int v = get(settings);
		return v == 0 ? "not set" : hex ? "0x" + Integer.toHexString(v) : Integer.toString(v);
	}

	@Override
	public boolean hasValue(Settings settings) {
		return settings.getValue(key) != null;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getStorageKey() {
		return key;
	}

	@Override
	public String getDescription() {
		return description;
	}

	@Override
	public void clear(Settings settings) {
		settings.clearSetting(key);
	}

	@Override
	public void copySetting(Settings src, Settings dest) {
		Long v = src.getLong(key);
		if (v == null) {
			dest.clearSetting(key);
		}
		else {
			dest.setLong(key, v);
		}
	}

	@Override
	public boolean hasSameValue(Settings a, Settings b) {
		return get(a) == get(b);
	}
}
