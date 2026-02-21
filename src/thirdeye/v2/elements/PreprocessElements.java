// private static BufferedImage removePaperBackground(BufferedImage src) {
//     int w = src.getWidth();
//     int h = src.getHeight();

//     BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

//     // ---- sample 4 corners to estimate paper color ----
//     Color c1 = new Color(src.getRGB(0, 0), true);
//     Color c2 = new Color(src.getRGB(w - 1, 0), true);
//     Color c3 = new Color(src.getRGB(0, h - 1), true);
//     Color c4 = new Color(src.getRGB(w - 1, h - 1), true);

//     double bgR = (c1.getRed()   + c2.getRed()   + c3.getRed()   + c4.getRed())   / (4.0 * 255.0);
//     double bgG = (c1.getGreen() + c2.getGreen() + c3.getGreen() + c4.getGreen()) / (4.0 * 255.0);
//     double bgB = (c1.getBlue()  + c2.getBlue()  + c3.getBlue()  + c4.getBlue())  / (4.0 * 255.0);

//     double colorTolerance = 0.15;
//     double minBrightnessToRemove = 0.75;

//     for (int y = 0; y < h; y++) {
//         for (int x = 0; x < w; x++) {
//             Color col = new Color(src.getRGB(x, y), true);

//             double r = col.getRed() / 255.0;
//             double g = col.getGreen() / 255.0;
//             double b = col.getBlue() / 255.0;

//             double dr = r - bgR;
//             double dg = g - bgG;
//             double db = b - bgB;
//             double dist = Math.sqrt(dr * dr + dg * dg + db * db);

//             double brightness = 0.299 * r + 0.587 * g + 0.114 * b;

//             boolean looksLikePaper = dist < colorTolerance && brightness >= minBrightnessToRemove;

//             if (looksLikePaper) {
//                 out.setRGB(x, y, 0x00000000); // transparent
//             } else {
//                 out.setRGB(x, y, col.getRGB()); // keep
//             }
//         }
//     }

//     return out;
// }