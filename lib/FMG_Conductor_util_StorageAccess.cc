#include <sys/types.h>
#include <unistd.h>

#include "FMG_Conductor_util_StorageAccess.h"

/*
 * Class:     FMG_Conductor_util_StorageAccess
 * Method:    userCanRead
 * Signature: (Ljava/lang/String;Ljava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_FMG_Conductor_util_StorageAccess_userCanRead
  (JNIEnv *env, jclass thisClass, jstring username, jstring filename) {
// TODO: finish!
   return JNI_TRUE;
}

/*
 * Class:     FMG_Conductor_util_StorageAccess
 * Method:    userCanWrite
 * Signature: (Ljava/lang/String;Ljava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_FMG_Conductor_util_StorageAccess_userCanWrite
  (JNIEnv *env, jclass thisClass, jstring username, jstring filename) {
// TODO: finish!
   return JNI_TRUE;
}

/*
 * Class:     FMG_Conductor_util_StorageAccess
 * Method:    changeOwnership
 * Signature: (Ljava/lang/String;I)Z
 */
JNIEXPORT jboolean JNICALL Java_FMG_Conductor_util_StorageAccess_changeOwnership
  (JNIEnv *env, jclass thisClass, jstring filename, jint uid, jint gid) {
   const char *file = env->GetStringUTFChars(filename, 0);

   int result = chown(file, (uid_t) uid, (gid_t) gid);

   // tell VM I no longer need username
   env->ReleaseStringUTFChars(filename, file);

   if (result != -1) {
      return JNI_TRUE;
   } else {
      return JNI_FALSE;
   }
}
