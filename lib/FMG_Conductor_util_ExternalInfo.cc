#include <netdb.h>
#include <netinet/in.h>
#include <pwd.h>
#include <string.h>
#define __USE_XOPEN
#include <unistd.h>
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

/*
 * Class:     FMG_Conductor_util_ExternalInfo
 * Method:    verifyPassword
 * Signature: (Ljava/lang/String;Ljava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_FMG_Conductor_util_ExternalInfo_verifyPassword
  (JNIEnv *env, jclass thisClass, jstring username, jstring password) {
   // convert username String to char*
   const char *name = env->GetStringUTFChars(username, 0);

   // lookup the entry
   struct passwd * entry = getpwnam(name);
   if (entry == NULL) {
      return JNI_FALSE;  // no such user!!!
   }

   // get the encrypted password
   char * encrypted_passwd = entry->pw_passwd;

   // tell VM I no longer need username
   env->ReleaseStringUTFChars(username, name);

   // convert password String to char*
   const char *candidate_passwd = env->GetStringUTFChars(password, 0);

   // encrypt candidate password
   char salt[3];
   salt[0] = encrypted_passwd[0];
   salt[1] = encrypted_passwd[1];
   salt[2] = '\0';
   char * candidate_encrypted_passwd = crypt(candidate_passwd, salt);

   // tell VM I no longer need password
   env->ReleaseStringUTFChars(password, candidate_passwd);

   // do the two encrypted passowrds match?
   if (strcmp(candidate_encrypted_passwd, encrypted_passwd)==0) {
      return JNI_TRUE;
   } else {
      return JNI_FALSE;
   }
}

/* 
 * Class:     FMG_Conductor_util_ExternalInfo
 * Method:    getUsersID
 * Signature: (Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_FMG_Conductor_util_ExternalInfo_getUsersID
  (JNIEnv *env, jclass thisClass, jstring username) {
   // convert username String to char*
   const char *name = env->GetStringUTFChars(username, 0);

   // lookup the entry
   struct passwd * entry = getpwnam(name);

   // tell VM I no longer need username
   env->ReleaseStringUTFChars(username, name);

   return (jint) (entry->pw_uid);
}

/* 
 * Class:     FMG_Conductor_util_ExternalInfo
 * Method:    getUsersDefaultGroup
 * Signature: (Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_FMG_Conductor_util_ExternalInfo_getUsersDefaultGroup
  (JNIEnv * env, jclass thisClass, jstring username) {
   const char *name = env->GetStringUTFChars(username, 0);

   // lookup the entry
   struct passwd * entry = getpwnam(name);

   // tell VM I no longer need username
   env->ReleaseStringUTFChars(username, name);

   return (jint) (entry->pw_gid);
}

