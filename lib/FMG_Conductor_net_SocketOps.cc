#include <netinet/in.h>
#include <sys/socket.h>
#include "socket_funcs.h"

#include "FMG_Conductor_net_SocketOps.h"

/*
 * Class:     FMG_Conductor_net_SocketOps
 * Method:    shutdownInputStream
 * Signature: (Ljava/io/FileInputStream;)V
 */
JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketOps_shutdownInputStream
  (JNIEnv *env, jclass thisClass, jobject is) {
   jclass isclass = env->GetObjectClass(is);
   jfieldID filedesID = env->GetFieldID(isclass, "fd",
                                        "Ljava/io/FileDescriptor;");
   jobject fdesobj = env->GetObjectField(is, filedesID);

   int fd = getFDfromFileDes(env, fdesobj);

   if (shutdown(fd, 0)<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "shutdown() failed");
      return;
   }
}

/*
 * Class:     FMG_Conductor_net_SocketOps
 * Method:    shutdownOutputStream
 * Signature: (Ljava/io/FileOutputStream;)V
 */
JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketOps_shutdownOutputStream
  (JNIEnv *env, jclass thisClass, jobject os) {
   jclass osclass = env->GetObjectClass(os);
   jfieldID filedesID = env->GetFieldID(osclass, "fd",
                                        "Ljava/io/FileDescriptor;");
   jobject fdesobj = env->GetObjectField(os, filedesID);

   int fd = getFDfromFileDes(env, fdesobj);

   if (shutdown(fd, 1)<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "shutdown() failed");
      return;
   }
}

/*
 * Class:     FMG_Conductor_net_SocketOps
 * Method:    shutdownSock
 * Signature: (Ljava/net/Socket;I)V
 */
JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketOps_shutdownSock
  (JNIEnv *env, jclass thisClass, jobject socket, jint how) {

   int fd = getFDfromSocket(env, socket);

   if (shutdown(fd, how)<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "shutdown() failed");
      return;
   }
}

/*
 * Class:     FMG_Conductor_net_SocketOps
 * Method:    setInputBuffer
 * Signature: (Ljava/net/Socket;I)V
 */
JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketOps_setInputBuffer
  (JNIEnv *env, jclass thisClass, jobject socket, jint size) {

   int fd = getFDfromSocket(env, socket);
   int bufSize = size;  /* Make sure we get the operand type right */

   if (setsockopt(fd, SOL_SOCKET, SO_RCVBUF, &bufSize, sizeof(int))<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "setsockopt(...SO_RCVBUF...) failed");
      return;
   }
}

/*
 * Class:     FMG_Conductor_net_SocketOps
 * Method:    setOutputBuffer
 * Signature: (Ljava/net/Socket;I)V
 */
JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketOps_setOutputBuffer
  (JNIEnv *env, jclass thisClass, jobject socket, jint size) {

   int fd = getFDfromSocket(env, socket);
   int bufSize = size;  /* Make sure we get the operand type right */

   if (setsockopt(fd, SOL_SOCKET, SO_SNDBUF, &bufSize, sizeof(int))<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "setsockopt(...SO_SNDBUF...) failed");
      return;
   }
}
