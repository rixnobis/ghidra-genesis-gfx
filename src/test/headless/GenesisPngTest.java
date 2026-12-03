// Checks the preview's "Save as PNG" on a program prepared by run.sh: the file is the shown image at
// 1:1 (zoom and grid left out), named after the item's address. Writes saved_tilemap.png and
// saved_tilemap_high_transparent.png into the directory given as argument, for oracle.py.
//@category Genesis

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import genesisgfx.GenesisGfx;
import genesisgfx.GenesisGfx.PriorityFilter;
import genesisgfx.GenesisGfxCatalog;
import genesisgfx.GenesisPreviewPanel;
import ghidra.app.script.GhidraScript;

public class GenesisPngTest extends GhidraScript {
	private int failures;

	private void check(String what, boolean ok) {
		println((ok ? "PASS " : "FAIL ") + what);
		failures += ok ? 0 : 1;
	}

	private static boolean same(BufferedImage a, BufferedImage b) {
		if (a == null || b == null || a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
			return false;
		}
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				if ((a.getRGB(x, y) & 0xFFFFFF) != (b.getRGB(x, y) & 0xFFFFFF)) {
					return false;
				}
			}
		}
		return true;
	}

	/** Same pixels including alpha. */
	private static boolean sameArgb(BufferedImage a, BufferedImage b) {
		if (a == null || b == null || a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
			return false;
		}
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				if (a.getRGB(x, y) != b.getRGB(x, y)) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * The saved file against the shown image: transparent exactly where the preview draws its checker,
	 * otherwise opaque with the same colour.
	 */
	private static boolean matchesShown(BufferedImage saved, BufferedImage shown) {
		if (saved == null || shown == null || saved.getWidth() != shown.getWidth() ||
			saved.getHeight() != shown.getHeight()) {
			return false;
		}
		for (int y = 0; y < saved.getHeight(); y++) {
			for (int x = 0; x < saved.getWidth(); x++) {
				int a = saved.getRGB(x, y) >>> 24;
				int c = shown.getRGB(x, y) & 0xFFFFFF;
				boolean checker = c == 0xC0C0C0 || c == 0x808080;
				if (checker ? a != 0 : a != 0xFF || (saved.getRGB(x, y) & 0xFFFFFF) != c) {
					return false;
				}
			}
		}
		return true;
	}

	private static int clear(BufferedImage a) {
		int n = 0;
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				n += (a.getRGB(x, y) >>> 24) == 0 ? 1 : 0;
			}
		}
		return n;
	}

	private BufferedImage save(GenesisPreviewPanel p, File f) throws Exception {
		check("save " + f.getName() + " returns true", p.savePng(f));
		return ImageIO.read(f);
	}

	private BufferedImage render(GenesisPreviewPanel p, int width, boolean transparent, PriorityFilter f) {
		return render(p, width, transparent, f, false);
	}

	private BufferedImage render(GenesisPreviewPanel p, int width, boolean transparent, PriorityFilter f,
			boolean alpha) {
		int[][] lines = new int[4][];
		for (int i = 0; i < 4; i++) {
			lines[i] = p.selectedCram(i) == null ? null : p.selectedCram(i).rgb;
		}
		return GenesisGfx.renderTilemap(GenesisGfx.decodeWords(p.selectedTilemap().bytes), width,
			p.selectedVram().bytes, 0, lines, transparent, f, alpha);
	}

	@Override
	protected void run() throws Exception {
		File out = new File(getScriptArgs()[0]);
		out.mkdirs();
		GenesisPreviewPanel p = new GenesisPreviewPanel();
		p.setCatalog(GenesisGfxCatalog.empty());
		check("nothing shown: no name", p.pngName() == null);
		check("nothing shown: nothing saved", !p.savePng(new File(out, "none.png")) &&
			!new File(out, "none.png").exists());

		p.setCatalog(GenesisGfxCatalog.scan(currentProgram));
		p.follow(toAddr(0x1010));
		p.setMapWidth(16);
		p.setZoom(4);
		p.setGrid(true);
		p.refresh();
		check("tilemap name (" + p.pngName() + ")", "tilemap_00001000.png".equals(p.pngName()));
		BufferedImage got = save(p, new File(out, "saved_tilemap.png"));
		check("saved = shown, 1:1 (" + got.getWidth() + "x" + got.getHeight() + ")", same(got, p.getImage()) &&
			got.getWidth() == 16 * 8);
		check("saved = independent render, width 16", same(got, render(p, 16, false, PriorityFilter.ALL)));
		check("red arm: width 8 render differs", !same(got, render(p, 8, false, PriorityFilter.ALL)));
		check("nothing drawn as a checker: no transparent pixel (" + clear(got) + ")", clear(got) == 0);

		p.setTransparent(true);
		p.setPriorityFilter(PriorityFilter.HIGH);
		BufferedImage high = save(p, new File(out, "saved_tilemap_high_transparent.png"));
		check("high + transparent saved matches the shown image", matchesShown(high, p.getImage()));
		check("high + transparent saved = independent alpha render, alpha included",
			sameArgb(high, render(p, 16, true, PriorityFilter.HIGH, true)));
		BufferedImage shown = p.getImage();
		int checker = 0;
		for (int y = 0; y < shown.getHeight(); y++) {
			for (int x = 0; x < shown.getWidth(); x++) {
				int c = shown.getRGB(x, y) & 0xFFFFFF;
				checker += c == 0xC0C0C0 || c == 0x808080 ? 1 : 0;
			}
		}
		check("transparent pixels (" + clear(high) + ") = checker pixels shown (" + checker + "), nonzero",
			checker > 0 && clear(high) == checker);
		check("red arm: the opaque render differs", !sameArgb(high, render(p, 16, true, PriorityFilter.HIGH)));
		check("red arm: high + transparent differs from all", !same(high, got));

		p.setMode(GenesisPreviewPanel.MODE_TILES);
		check("tiles name (" + p.pngName() + ")", "tiles_00000400.png".equals(p.pngName()));
		BufferedImage tiles = save(p, new File(out, "saved_tiles.png"));
		check("tile sheet saved = shown with index 0 transparent, 1:1 (" + tiles.getWidth() + "x" +
			tiles.getHeight() + ", " + clear(tiles) + " transparent)",
			clear(tiles) > 0 && matchesShown(tiles, p.getImage()) && tiles.getWidth() == 8 * 8);
		println("RESULT " + (failures == 0 ? "PASS" : "FAIL"));
	}
}
