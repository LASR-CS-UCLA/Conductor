//package adaptors.http.gif;
package FMG.Conductor.extensions.adaptors.http;

import FMG.Conductor.extensions.adaptors.http.image.*;
//import image.GifImageStreamFilter;
//import image.GifImageStreamConsumer;
//import image.ImageStreamProducer;
import java.awt.image.IndexColorModel;
import java.awt.image.ColorModel;
import java.io.IOException;

public class GifColorReduceFilter extends GifImageStreamFilter {

   private int[] conversion;
   protected int numColors;


    public GifColorReduceFilter(ImageStreamProducer ip) {
       this(ip, 2);
    }

    public GifColorReduceFilter(ImageStreamProducer ip, int num_colors) {
       super(ip);
       numColors = num_colors;
    }


    private int closestIndex (int red, int green, int blue, byte[] colorMap,
                              int numColors) {
       int retVal = 0;
       int best = 256*3;

//System.out.println("Looking for best match for (" + red + ", "
//                                                  + green + ", "
//                                                  + blue + ")");
       for (int i=0; i<numColors; i++) {
          int index = i*3;

//System.out.println("Comparing with (" + colorMap[index] + ", "
//                                      + colorMap[index+1] + ", "
//                                      + colorMap[index+2] + ")");

          int current = Math.abs(red   - (colorMap[ index     ] & 0xFF)) +
                        Math.abs(green - (colorMap[ index + 1 ] & 0xFF)) +
                        Math.abs(blue  - (colorMap[ index + 2 ] & 0xFF));

//System.out.println("Current is " + current + " best = " + best);

          if (current<best) {
             best = current;
             retVal = i;
          }

       }
//System.out.println("Choose " + retVal);
       return retVal;
    }

    public void setColorModel(ColorModel model) throws IOException {

//System.out.println("Filter got setColorModel");

      /* put together a new color map ... use even distribution of grey */
      int greySep = 255/(numColors-1);
      byte[] colorMap = new byte[numColors*3];
      int grey = 0;
      for (int i=0; i<colorMap.length; i=i+3) {
//System.out.println("Grey level " + i/3 + " is " + grey);
         colorMap[i    ] = (byte) (grey);
         colorMap[i + 1] = (byte) (grey);
         colorMap[i + 2] = (byte) (grey);
         grey = grey + greySep;
      }

      /* put together conversion chart by finding the nearset colors in the
         new map */
      int origNumColors = ((IndexColorModel) model).getMapSize();
      conversion = new int[origNumColors];

      for (int i=0; i<origNumColors; i++) {
         conversion[i] = closestIndex(model.getRed(i) & 0xFF, 
                                      model.getGreen(i) & 0xFF, 
                                      model.getBlue(i) & 0xFF, 
                                      colorMap, numColors);
      }

      /* set the new color model based on the new color map */
      IndexColorModel newModel = 
                         new IndexColorModel(8, numColors, colorMap, 0, false);
      c.setColorModel(newModel);
    }

    public void setPixels(int x, int y, int w, int h,
		   byte pixels[], int off, int scansize) throws IOException {
       byte[] newPixels = new byte[ w * h ];
//System.out.println("Filter got setPixels");

       for (int j = 0; j < h; j++) {
          for (int i = 0; i < w; i++) {
//System.out.println("newPixles[" + ((j*w) + i) + 
//                                 "] = pixels[" + ((j*w) + i + off) + "]");
             int index = pixels[(j*w) + i + off] & 0xFF;
             newPixels[(j*w) + i] = (byte) conversion[index];
          }
       }

       c.setPixels(x, y, w, h, newPixels, 0, scansize);
    }


    public void setGraphicsControl(int disposal, int delay, 
                                   int trans_pixel) throws IOException {
//System.out.println("Filter got setGraphicsControl");
       c.setGraphicsControl(disposal, delay, -1);
    }

    public void setHeader(int width, int height, int background, 
                                   int aspect, int num_colors, int color_res)
                                   throws IOException {
//System.out.println("Filter got setHeader");
       c.setHeader(width, height, background, aspect, numColors, color_res);
    }

}
