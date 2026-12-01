package dev.movingcastle.thaumicconcilium.client;

/**
 * Pure layout numbers of the two extra recipe-page looks (S3-1), no client classes so a GameTest can check them. The original
 * ({@code PolishedInfusionGUI}, 1.7.10) laid its pages out from the page's left edge plus a header line {@code y}; the host's pages
 * are laid out from the page centre ({@code cx}, {@code cy}). The original's page was 112 wide, so its centre was {@code x + 56}, and
 * its header line sits where the host's label does ({@code cy - 104}); every number below is the original's, shifted to that centre.
 */
public final class BookPageLayout {
    private BookPageLayout() {
    }

    /** The label colour of both pages (original 5263440, the host's recipe label colour, opaque). */
    public static final int LABEL_COLOR = 0xFF505050;
    /** Header line of the page: the host's label row (original {@code y}). */
    public static final int HEADER_DY = -104;

    // ---- Polished infusion (original :1371-1383). The result stays where the host draws it (cx-8, cy-85).
    public static final int POLISH_RESULT_DY = -85;
    /** Aspect tag: 52 px right of the result (original x+100 vs x+48). */
    public static final int POLISH_TAG_DX = -8 + 52;
    /** Crystal picture: its top-left is (tag x - 64, tag y - 63) at half scale of the 256 texture (original translate x+72+2*start, y-70). */
    public static final int CRYSTAL_DX = -64;
    public static final int CRYSTAL_DY = -63;

    // ---- Void Permeation (original :1112-1215)
    /** Rift picture top-left relative to (cx, header line): original (x+start-10, y+15) with start+x = centre-56. */
    public static final int RIFT_PIC_DX = -66;
    public static final int RIFT_PIC_DY = 15;
    public static final int RIFT_RESULT_DX = 27;   // original x+83+start, y+73
    public static final int RIFT_CATALYST_DX = -43; // original x+13+start, y+73
    public static final int RIFT_ITEM_DY = 73;
    public static final int PER_ROW = 5;

    public static int headerY(int cy) {
        return cy + HEADER_DY;
    }

    /** Rows above the first (original {@code (n-1)/5}). */
    public static int rows(int count) {
        return (count - 1) / PER_ROW;
    }

    /** Top-left of aspect tag {@code index} of {@code count} (original :1129-1161: five a row, a short last row shifted right). */
    public static int[] riftAspectCell(int cx, int cy, int index, int count) {
        int rows = rows(count);
        int shift = (PER_ROW - count % PER_ROW) * 10;
        int sx = cx - 48;
        int sy = headerY(cy) + 164 - 10 * rows;
        int mxx = index / PER_ROW >= rows && (rows > 1 || count < PER_ROW) ? 1 : 0;
        return new int[] {sx + index % PER_ROW * 20 + shift * mxx, sy + index / PER_ROW * 20};
    }

    public static int[] polishTag(int cx, int cy) {
        return new int[] {cx + POLISH_TAG_DX, cy + POLISH_RESULT_DY};
    }

    public static int[] crystalPicture(int cx, int cy) {
        int[] tag = polishTag(cx, cy);
        return new int[] {tag[0] + CRYSTAL_DX, tag[1] + CRYSTAL_DY};
    }

    public static int[] riftPicture(int cx, int cy) {
        return new int[] {cx + RIFT_PIC_DX, headerY(cy) + RIFT_PIC_DY};
    }

    public static int[] riftResult(int cx, int cy) {
        return new int[] {cx + RIFT_RESULT_DX, headerY(cy) + RIFT_ITEM_DY};
    }

    public static int[] riftCatalyst(int cx, int cy) {
        return new int[] {cx + RIFT_CATALYST_DX, headerY(cy) + RIFT_ITEM_DY};
    }
}
