#include <sys/time.h>
#include <unistd.h>

#include "FMG_Conductor_util_Measure.h"

JNIEXPORT jlong JNICALL 
Java_FMG_Conductor_util_Measure_getTime(JNIEnv *env, jclass thisClass) {
   struct timeval tv;

   gettimeofday(&tv, 0);

   jlong time = ((jlong) tv.tv_sec * 1000L) + ((jlong) tv.tv_usec / 1000L);

   return time;
}

JNIEXPORT jobject JNICALL Java_FMG_Conductor_util_Measure_getTimeOfDay
  (JNIEnv *env, jclass thisClass) {
   struct timeval tv;
   gettimeofday(&tv, 0);

  // now create an object to return
  jclass returnClass = env->FindClass("FMG/Conductor/util/Measure$TimeOfDay");

  if (returnClass == 0) {
      return 0;
  }

  jmethodID constructor = env->GetMethodID(returnClass, "<init>", "(II)V");

  if (constructor == 0) {
      return 0;
  }

  jobject ret = env->NewObject(returnClass, constructor, 
                               tv.tv_sec, tv.tv_usec);

  return ret;
}
