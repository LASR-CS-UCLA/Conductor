#include "util.h"

int getFDfromFileDes(JNIEnv *env, jobject fdes) {
   jclass fdesclass = env->GetObjectClass(fdes);
   jfieldID fdID = env->GetFieldID(fdesclass, "fd", "I");
   return env->GetIntField(fdes, fdID) - 1;
}

int getFDfromSocketImpl(JNIEnv *env, jobject impl) {
   jclass implclass = env->GetObjectClass(impl);
   jfieldID filedesID = env->GetFieldID(implclass, "fd", 
                                        "Ljava/io/FileDescriptor;");
   jobject fdesobj = env->GetObjectField(impl, filedesID);

   return getFDfromFileDes(env, fdesobj);
}

int getFDfromSocket(JNIEnv *env, jobject socket) {
   jclass sockclass = env->GetObjectClass(socket);
   jfieldID implID = env->GetFieldID(sockclass, "impl", 
                                     "Ljava/net/SocketImpl;");
   jobject impl = env->GetObjectField(socket, implID);

   return getFDfromSocketImpl(env, impl);
}
