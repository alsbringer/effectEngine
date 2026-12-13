package core;
import java.util.Arrays;
import java.awt.image.BufferedImage;

public class Canvas {
    private final int width, height;
    private final int[] pixels;
    private final BufferedImage image;

    public Canvas(int width, int height) {
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB); // Ubah baris ini
    }


    public int getWidth() {
        return  this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int[] getPixels() {
        return pixels;
    }

    public void clear(int color) {
        Arrays.fill(pixels, color);
    }


    public void setPixel(int x, int y, int color) {
        if(x < 0 || y < 0 || x >= width || y >= height) {
            return ;
        }

        this.pixels[y*width+x] = color;
    }

    public BufferedImage toImage() {
        this.image.setRGB(0, 0, this.width, this.height, this.pixels, 0, this.width);
        return image;
    }

    public void savePNG(String filePath) {
        try {
            javax.imageio.ImageIO.write(toImage(), "PNG", new java.io.File(filePath));
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

}