package nangorblast.map.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import nangorblast.map.GameMap;

public class MapRenderer {
    public List<String> render(GameMap map, SpriteBatch batch) {
        char[][] grid = map.snapshotSymbols();
        List<Sprite> ordered = new ArrayList<>(batch.sprites());
        ordered.sort(Comparator.comparing(Sprite::layer));
        for (Sprite s : ordered) {
            if (map.inBounds(s.position())) {
                grid[s.position().y()][s.position().x()] = s.symbol();
            }
        }
        List<String> lines = new ArrayList<>(grid.length);
        for (char[] row : grid) {
            lines.add(new String(row));
        }
        return lines;
    }

    public List<String> render(GameMap map) {
        return render(map, new SpriteBatch());
    }
    public String toGridText(List<String> lines) {
        StringBuilder sb = new StringBuilder("    ");
        int width = lines.isEmpty() ? 0 : lines.get(0).length();
        for (int x = 1; x <= width; x++) {
            sb.append(String.format("%3d", x));
        }
        sb.append(System.lineSeparator());
        String border = "    +" + "--+".repeat(width);
        sb.append(border).append(System.lineSeparator());
        for (int y = 0; y < lines.size(); y++) {
            sb.append(String.format("%3d |", y + 1));
            for (char c : lines.get(y).toCharArray()) {
                sb.append(' ').append(c).append('|');
            }
            sb.append(System.lineSeparator()).append(border).append(System.lineSeparator());
        }
        return sb.toString();
    }
}
