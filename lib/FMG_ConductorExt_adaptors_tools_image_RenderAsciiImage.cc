#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <getopt.h>
#include <errno.h>
#include <fcntl.h>
#include <ctype.h>
#include <sys/time.h>
#include <sys/mman.h>
#include <sys/ioctl.h>
#include <pwd.h>
#include "FMG_ConductorExt_adaptors_tools_image_RenderAsciiImage.h"
#include <aalib.h>

JNIEXPORT jcharArray JNICALL Java_FMG_ConductorExt_adaptors_tools_image_RenderAsciiImage_RenderAscii
(JNIEnv *env, jclass thisClass, jintArray intArray) {
  aa_context *context;
  jcharArray outArray;
  struct aa_renderparams *ascii_parms; // = { 50, 10, 10, AA_FLOYD_S, 0, 0};
  struct aa_hardware_params ascii;
  jint *intArrayElems;
  jint length;
  long width, height;
  unsigned char *image;
  jchar *imgarray;
  int ctr = 0;
  int r,g,b;
  jboolean isCopy = JNI_FALSE;
  printf("Entered library.\n");  
  memcpy(&ascii,&aa_defparams,sizeof(struct aa_hardware_params));
  ascii_parms = aa_getrenderparams();
  length = env->GetArrayLength(intArray);
  printf("length is: %d\n",length);  

  intArrayElems = env->GetIntArrayElements(intArray, &isCopy);
  width = intArrayElems[length-2];
  height = intArrayElems[length-1];
  printf("height: %d width %d\n",height, width);  
  ascii.width = (int) width;
  ascii.height = (int) height;
  context = aa_init(&mem_d, &ascii, NULL);
  printf("got context %x\n",&context);  
  image = (unsigned char *) calloc(length-2, sizeof(char));
  length -=2;


  for(int i=0; i < length; i++)
    image[i] = (char) (intArrayElems[i] & 0xff);

  printf("copying memory...\n");    

  memcpy(aa_image(context),image,length);
  printf("rendering ascii...\n");  
  aa_render(context,ascii_parms,0,0,width,height);
  printf("rendered.\n");  
  height = aa_scrheight(context)/2;
  width = aa_scrwidth(context)/2;
  imgarray = (jchar *)calloc(height*(width+1), sizeof(jchar));
  printf("building char array\n");  

  ctr = 0;
  for (int y = 0; y < height; y++) {
    for (int x = 0; x < width; x++) {
      imgarray[ctr++] = context->textbuffer[x + y * width];
    }
  }

  length = height*width;
  aa_close(context);
  outArray = env->NewCharArray(length);
  env->SetCharArrayRegion(outArray,0,length, imgarray);
  free(image);
  free(imgarray);
  env->ReleaseIntArrayElements(intArray, intArrayElems, 0);
  return outArray;

}




