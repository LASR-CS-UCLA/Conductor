#include <sys/socket.h>
#include <netinet/in.h>
#include "FMG_Conductor_net_ServerSocketControl.h"
#include "util.h"
#include "../IPcept/IPcept.h"

JNIEXPORT void JNICALL Java_FMG_Conductor_net_ServerSocketControl_addProxyPort
  (JNIEnv *env, jclass thisclass, jobject serverSock, jint proxyPort) {
   /* get impl */
   jclass ssclass = env->GetObjectClass(serverSock);
   jfieldID implID = env->GetFieldID(ssclass, "impl", "Ljava/net/SocketImpl;");
   jobject impl = env->GetObjectField(serverSock, implID);

   int fd = getFDfromSocketImpl(env,impl);
//printf("File descriptor is %d\n", fd);

   /* set proxy option */
   int port = ntohs(proxyPort);
   if (setsockopt(fd, SOL_IPCEPT, IPCEPT_INTERCEPT, &port, sizeof(int) ) <0) {
//perror("setsockopt()");
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "setsockopt() failed");
      return;
   }
}
