#include <sys/time.h>
#include <unistd.h>
#include <sys/types.h>

#include "FMG_Conductor_util_Measure.h"

JNIEXPORT jlong JNICALL 
Java_FMG_Conductor_util_Measure_getTime(JNIEnv *env, jclass thisClass) {
   struct timeval tv;

   gettimeofday(&tv, 0);

   jlong time = ((jlong) tv.tv_sec * 1000L) + ((jlong) tv.tv_usec / 1000L);

   return time;
}
