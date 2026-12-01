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

	private BufferedImage save(GenesisPreviewPanel p, File f) throws Exception {
		check("save " + f.getName() + " returns true", p.savePng(f));
		return ImageIO.read(f);
	}

	private BufferedImage render(GenesisPreviewPanel p, int width, boolean transparent, PriorityFilter f) {
		int[][] lines = new int[4][];
		for (int i = 0; i < 4; i++) {
			lines[i] = p.selectedCram(i) == null ? null : p.selectedCram(i).rgb;
		}
		return GenesisGfx.renderTilemap(GenesisGfx.decodeWords(p.selectedTilemap().bytes), width,
			p.selectedVram().bytes, 0, lines, transparent, f);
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

		p.setTransparent(true);
		p.setPriorityFilter(PriorityFilter.HIGH);
		BufferedImage high = save(p, new File(out, "saved_tilemap_high_transparent.png"));
		check("high + transparent saved = independent render",
			same(high, render(p, 16, true, PriorityFilter.HIGH)));
		check("red arm: high + transparent differs from all", !same(high, got));

		p.setMode(GenesisPreviewPanel.MODE_TILES);
		check("tiles name (" + p.pngName() + ")", "tiles_00000400.png".equals(p.pngName()));
		BufferedImage tiles = save(p, new File(out, "saved_tiles.png"));
		check("tile sheet saved = shown, 1:1 (" + tiles.getWidth() + "x" + tiles.getHeight() + ")",
			same(tiles, p.getImage()) && tiles.getWidth() == 8 * 8);
		println("RESULT " + (failures == 0 ? "PASS" : "FAIL"));
	}
}
