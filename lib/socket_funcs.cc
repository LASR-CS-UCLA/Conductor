#include "socket_funcs.h"

int getFDfromFileDes(JNIEnv *env, jobject fdes) {
    jclass fdesclass = env->GetObjectClass(fdes);
    jfieldID fdID = env->GetFieldID(fdesclass, "fd", "I");
#ifdef JDK1_2
    return env->GetIntField(fdes, fdID);
#else
    return env->GetIntField(fdes, fdID) - 1;
#endif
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


int getFDfromDatagramSocketImpl(JNIEnv *env, jobject impl)
{
    jclass implclass = env->GetObjectClass(impl);
    jfieldID filedesID = env->GetFieldID(implclass, "fd", 
        "Ljava/io/FileDescriptor;");
    jobject fdesobj = env->GetObjectField(impl, filedesID);
    
    return getFDfromFileDes(env, fdesobj);
}


int getFDfromDatagramSocket(JNIEnv *env, jobject socket)
{
    jclass sockclass = env->GetObjectClass(socket);
    jfieldID implID = env->GetFieldID(sockclass, "impl", 
        "Ljava/net/DatagramSocketImpl;");
    jobject impl = env->GetObjectField(socket, implID);
    
    return getFDfromSocketImpl(env, impl);
}
