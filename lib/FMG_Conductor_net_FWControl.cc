#include <net/if.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <netinet/ip_fw.h>
#include <string.h>

#include "FMG_Conductor_net_FWControl.h"


void controlProxy(JNIEnv *env, int op, int destPort, int proxyPort, int isTCP) {
   struct ip_fw firewall;

   bzero(&firewall, sizeof(firewall));

   firewall.fw_src.s_addr = 0;
   firewall.fw_dst.s_addr = 0;
   firewall.fw_smsk.s_addr = 0;
   firewall.fw_dmsk.s_addr = 0;
   firewall.fw_flg = IP_FW_F_ACCEPT | IP_FW_F_REDIR;
   if (isTCP) {
      firewall.fw_flg |= IP_FW_F_TCP;
   } else {
      firewall.fw_flg |= IP_FW_F_UDP;
   }

   firewall.fw_nsp = 0;
   firewall.fw_ndp = 1;

   firewall.fw_pts[0] = destPort;
   firewall.fw_pts[1] = proxyPort;

   int s = socket(AF_INET, SOCK_RAW, IPPROTO_RAW);

   if (s<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "Couldn't create socket");
      return;
   }

   if (setsockopt(s, IPPROTO_IP, op, 
                  (char *) &firewall, sizeof(firewall)) < 0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "setsockopt() failed");
      return;
   }
}

JNIEXPORT void JNICALL Java_FMG_Conductor_net_FWControl_addProxy
  (JNIEnv *env, jclass thisclass, jint destPort, jint proxyPort, 
   jboolean isTCP) {
   controlProxy(env, IP_FW_APPEND_IN, destPort, proxyPort, isTCP);
}

JNIEXPORT void JNICALL Java_FMG_Conductor_net_FWControl_delProxy
  (JNIEnv *env, jclass thisclass, jint destPort, jint proxyPort, 
   jboolean isTCP) {
   controlProxy(env, IP_FW_DELETE_IN, destPort, proxyPort, isTCP);
}

JNIEXPORT void JNICALL Java_FMG_Conductor_net_FWControl_resetInputFW
  (JNIEnv *env, jclass thisclass) {
   int buf = 0;
   int s = socket(AF_INET, SOCK_RAW, IPPROTO_RAW);

   if (s<0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "Couldn't create socket");
      return;
   }

   if (setsockopt(s, IPPROTO_IP, IP_FW_FLUSH_IN, 
                     (char *) &buf, sizeof(buf)) < 0) {
      jclass excl = env->FindClass("java/io/IOException");
      env->ThrowNew(excl, "setsockopt() failed");
      return;
   }
}
