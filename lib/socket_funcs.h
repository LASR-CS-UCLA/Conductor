#include <jni.h>

extern "C" {
    int getFDfromFileDes(JNIEnv *env, jobject fdes);
    int getFDfromSocketImpl(JNIEnv *env, jobject impl);
    int getFDfromSocket(JNIEnv *env, jobject socket);
    
    int getFDfromDatagramSocketImpl(JNIEnv *env, jobject impl);
    int getFDfromDatagramSocket(JNIEnv *env, jobject socket);
}
