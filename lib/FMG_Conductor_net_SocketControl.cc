#include <netinet/in.h>
#include <sys/socket.h>
#include "util.h"
#include "../IPcept/IPcept.h"

#include "FMG_Conductor_net_SocketControl.h"

JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketControl_shutdownInputStream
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

JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketControl_shutdownOutputStream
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

JNIEXPORT void JNICALL Java_FMG_Conductor_net_SocketControl_shutdownSock
  (JNIEnv *env, jclass thisClass, jobject socket, jint mode) {

   int fd = getFDfromSocket(env, socket);

   if (shutdown(fd, mode)<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "shutdown() failed");
      return;
   }
}

JNIEXPORT jobject JNICALL Java_FMG_Conductor_net_SocketControl_createUnproxiedSocket
  (JNIEnv *env, jclass thisClass, jobject destAddr, jint destPort, jobject srcAddr, jint srcPort) {
   /* create a new impl */
   jclass implclass = env->FindClass("java/net/PlainSocketImpl");
   jmethodID implinit = env->GetMethodID(implclass, "<init>", "()V");
   jobject impl = env->NewObject(implclass, implinit);

   /* call impl.create(1) */
   jmethodID create = env->GetMethodID(implclass, "create", "(Z)V");
   env->CallVoidMethod(impl, create, JNI_TRUE);

   /* get the fd */
   int fd = getFDfromSocketImpl(env, impl);

   /* set the no_proxy option */
   if (setsockopt(fd, SOL_IPCEPT, IPCEPT_DONT_PROXY, 0, 0)<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "setsockopt() failed");
      return NULL;
   }

   /* call bind if needed */
   if (srcAddr!=NULL) {
      jmethodID bind = env->GetMethodID(implclass, "bind", 
                                        "(Ljava/net/InetAddress;I)V");
      env->CallVoidMethod(impl, bind, srcAddr, srcPort);

      /* if the find throws an exception, report it to the user */
      if (env->ExceptionOccurred()) {
         return NULL;
      }
   }

   /* call connect */
   jmethodID connect = env->GetMethodID(implclass, "connect", 
                                        "(Ljava/net/InetAddress;I)V");
   env->CallVoidMethod(impl, connect, destAddr, destPort);

   /* Catch SocketException, call impl.close() and re-throw */
   jthrowable except = env->ExceptionOccurred();
   if (except != NULL) {
      jmethodID close = env->GetMethodID(implclass, "close", "()V");
      env->CallVoidMethod(impl, close);
      env->Throw(except);
      return NULL;
   }

   /* create a socket with this implementation, and return */
   jclass socketclass = env->FindClass("java/net/Socket");
   jmethodID socketinit = env->GetMethodID(socketclass, "<init>", 
                                           "(Ljava/net/SocketImpl;)V");
   return env->NewObject(socketclass, socketinit, impl);
}

JNIEXPORT jobject JNICALL Java_FMG_Conductor_net_SocketControl_getLocalAddress
  (JNIEnv *env, jclass thisclass, jobject socket) {

   struct sockaddr_in sa;
   socklen_t len = sizeof(sa);

   int fd = getFDfromSocket(env, socket);

   if (getsockname(fd, (struct sockaddr *) &sa, &len) < 0) {
      /* this shouldn't happen */
      perror("getsockname(getLocalAddress)");
      exit(1);
   }

   jclass iaclass = env->FindClass("java/net/InetAddress");
   jmethodID iainit = env->GetMethodID(iaclass, "<init>", "()V");
   jobject ia = env->NewObject(iaclass, iainit);

   jfieldID addrID = env->GetFieldID(iaclass, "address", "I");
   env->SetIntField(ia, addrID, ntohl(sa.sin_addr.s_addr));

   return ia;
}

JNIEXPORT jint JNICALL Java_FMG_Conductor_net_SocketControl_getLocalPort
  (JNIEnv *env, jclass thisclass, jobject socket) {

   struct sockaddr_in sa;
   socklen_t len = sizeof(sa);

   int fd = getFDfromSocket(env, socket);

   if (getsockname(fd, (struct sockaddr *) &sa, &len) < 0) {
      /* this shouldn't happen */
      perror("getsockname(getLocalPort)");
      exit(1);
   }

   return ntohs(sa.sin_port);
}

JNIEXPORT jobject JNICALL Java_FMG_Conductor_net_SocketControl_getPeerAddress
  (JNIEnv *env, jclass thisclass, jobject socket) {

   struct sockaddr_in sa;
   socklen_t len = sizeof(sa);

   int fd = getFDfromSocket(env, socket);

   if (getpeername(fd, (struct sockaddr *) &sa, &len) <0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "getpeername() failed, unconnected socket?");
      return NULL;
   }

   jclass iaclass = env->FindClass("java/net/InetAddress");
   jmethodID iainit = env->GetMethodID(iaclass, "<init>", "()V");
   jobject ia = env->NewObject(iaclass, iainit);

   jfieldID addrID = env->GetFieldID(iaclass, "address", "I");
   env->SetIntField(ia, addrID, ntohl(sa.sin_addr.s_addr));

   return ia;
}

JNIEXPORT jint JNICALL Java_FMG_Conductor_net_SocketControl_getPeerPort
  (JNIEnv *env, jclass thisclass, jobject socket) {

   struct sockaddr_in sa;
   socklen_t len = sizeof(sa);

   int fd = getFDfromSocket(env, socket);

   if (getpeername(fd, (struct sockaddr *) &sa, &len) < 0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "getpeername() failed, unconnected socket?");
      return 0;
   }

   return ntohs(sa.sin_port);
}
