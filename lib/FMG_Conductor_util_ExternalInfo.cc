#include <netdb.h>
#include <netinet/in.h>
#include <pwd.h>
#include "FMG_Conductor_util_ExternalInfo.h"

/*
 * Class:     FMG_Conductor_util_ExternalInfo
 * Method:    doServiceLookup
 * Signature: (Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_FMG_Conductor_util_ExternalInfo_doServiceLookup
  (JNIEnv *env, jclass thisClass, jstring serviceName) {

   // convert String to char*
   const char *name = env->GetStringUTFChars(serviceName, 0);

   // lookup the entry
   struct servent * entry = getservbyname(name, "tcp");

   // tell VM I no longer need "name"
   env->ReleaseStringUTFChars(serviceName, name);

   // return the results
   if (entry == NULL) {
      return -1;
   } else {
      return ntohs(entry->s_port);
   }
}

/*
 * Class:     FMG_Conductor_util_ExternalInfo
 * Method:    getUserHome
 * Signature: (Ljava/lang/String;)Ljava/lang/String;
 */
JNIEXPORT jstring JNICALL Java_FMG_Conductor_util_ExternalInfo_getUserHomedir
  (JNIEnv *env, jclass thisClass, jstring username) {
   // convert String to char*
   const char *name = env->GetStringUTFChars(username, 0);

   // lookup the entry
   struct passwd * entry = getpwnam(name);

   // tell VM I no longer need "name"
   env->ReleaseStringUTFChars(username, name);

   if (entry == NULL) {
      // return null
      return 0;
   }

   return env->NewStringUTF(entry->pw_dir);
}
