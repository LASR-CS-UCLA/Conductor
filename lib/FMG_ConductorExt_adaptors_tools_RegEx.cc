#include "FMG_ConductorExt_adaptors_tools_RegEx.h"

#include <regex.h>
#include <stdlib.h>

#define ERR_BUF_SIZE 100
char errbuf[ERR_BUF_SIZE];

/*
 * Class:     FMG_ConductorExt_adaptors_tools_RegEx
 * Method:    doRegComp
 * Signature: (Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_FMG_ConductorExt_adaptors_tools_RegEx_doRegComp
  (JNIEnv * env, jobject thisObj, jstring regex) {
   regex_t * pregP = (regex_t *) malloc(sizeof(regex_t));

   const char *regex_chars = env->GetStringUTFChars(regex, 0);

   int result = regcomp(pregP, regex_chars, REG_NOSUB);

   env->ReleaseStringUTFChars(regex, regex_chars);

   if (result != 0) {
      // create a string describing the error
      regerror(result, pregP, errbuf, ERR_BUF_SIZE);

      // throw an exception
      jclass excl = env->FindClass(
                      "FMG/ConductorExt/adaptors/tools/RegExException");
      env->ThrowNew(excl, errbuf);
      return 0;
   }

   return (jint) pregP;
}

/*
 * Class:     FMG_ConductorExt_adaptors_tools_RegEx
 * Method:    doRegExec
 * Signature: (ILjava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_FMG_ConductorExt_adaptors_tools_RegEx_doRegExec
  (JNIEnv *env, jobject thisObj, jint pregP_jint, jstring target) {
   regex_t * pregP = (regex_t *) pregP_jint;

   const char *target_chars = env->GetStringUTFChars(target, 0);

   int result = regexec(pregP, target_chars, 0, NULL, 0);

   env->ReleaseStringUTFChars(target, target_chars);

   if (result == 0) {
      return JNI_TRUE;
   } else if (result == REG_NOMATCH) {
      return JNI_FALSE;
   } else {
      // create a string describing the error
      regerror(result, pregP, errbuf, ERR_BUF_SIZE);

      // throw an exception
      jclass excl = env->FindClass(
                      "FMG/ConductorExt/adaptors/tools/RegExException");
      env->ThrowNew(excl, errbuf);
      return 0;
   }
}

/*
 * Class:     FMG_ConductorExt_adaptors_tools_RegEx
 * Method:    freeMem
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_FMG_ConductorExt_adaptors_tools_RegEx_freeMem
  (JNIEnv *env, jobject thisObj, jint pregP_jint) {
   regex_t * pregP = (regex_t *) pregP_jint;

   free(pregP);
}
