#include <unistd.h>
#include <signal.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <netinet/in.h>
/*#include <netinet/ip_fw.h>*/

#include "IPcept.h"

#define BUFSIZE 10240

int fwDestPort = 0;
int fwProxyPort = 0;

/*
void controlFirewall(int op, int destPort, int proxyPort, int isTCP) {
   struct ip_fw firewall;
   int s;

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

   s = socket(AF_INET, SOCK_RAW, IPPROTO_RAW);

   if (s<0) {
      perror("socket()");
      exit(1);
   }

   if (setsockopt(s, IPPROTO_IP, op,
                  (char *) &firewall, sizeof(firewall)) < 0) {
      perror("setsockopt()");
      exit(1);
   }
}
*/

void childDied(int signo) {
   int status;
   wait(&status);
   return;
}

/*
firewallCleanup() {
   if (fwDestPort != 0) {
      controlFirewall(IP_FW_DELETE_IN, fwDestPort, fwProxyPort, 1);
   }
}

void handleFailure(int signo) {
   firewallCleanup();
   exit(1);
}

void prepareForSignals() {
   signal(SIGCHLD, childDied);
   signal(SIGINT, handleFailure);
   signal(SIGTERM, handleFailure);
}
*/

void handleFlow(int in, int out) {
   char buf[BUFSIZE];
   int len;

   while ((len = read(in, buf, BUFSIZE)) > 0) {
      if (write(out, buf, len) < len) {
         printf("problem with write");
         exit(0);
      }
   }
   shutdown(out, 1);
   exit(0);
}

void handleConnection(int serverSocket, int localIntercept) {
   struct sockaddr_in name;
   int len = sizeof (name);
   int in;
   int out;
   pid_t res;
   char *bytes;

   in = accept(serverSocket, (struct sockaddr *) &name, &len);
   if (in < 0) {
      perror("accept()");
/*      firewallCleanup();*/
      exit(1);
   }

   /* create a process to handle this connection */
   res = fork();
   if (res > 0) {
      close(in);
      return;         /* parent */
   } else if (res < 0) {
      perror("fork()");   /* failure */
/*      firewallCleanup();*/
      exit(1);
   }

   /* I'm in the child */
   close(serverSocket);

   bytes = (char *) &name.sin_addr;
   printf("Intecepted connection from %d.%d.%d.%d (%d) to ", 
          0xFF & bytes[0], 0xFF & bytes[1], 
          0xFF & bytes[2], 0xFF & bytes[3], ntohs(name.sin_port));

   /* find out the intended destination */
   if (getsockname(in, (struct sockaddr *) &name, &len) < 0) {
      perror("getsockname()");
      exit(1);
   }

   bytes = (char *) &name.sin_addr;
   printf("%d.%d.%d.%d (%d)\n",
          0xFF & bytes[0], 0xFF & bytes[1], 
          0xFF & bytes[2], 0xFF & bytes[3], ntohs(name.sin_port));

   /* connect to the intended destination */
   out = socket(AF_INET, SOCK_STREAM, 0);

   if (out < 0) {
      perror("socket()");
      exit(1);
   }

   if (localIntercept) {
      if (setsockopt(out, SOL_IPCEPT, IPCEPT_DONT_PROXY, 0, 0) < 0) {
         perror("setsockopt()");
         printf("Is IPcept loaded?\n");
         exit(1);
      }
   }

   if (connect(out, (struct sockaddr *) &name, len) < 0) {
      perror("connect()");
      exit(1);
   }

   /* create a process to handle each direction of flow */
   res = fork();
   if (res > 0) {
      handleFlow(out, in);    /* parent */
      /* does not return */
      printf("This shouldn't happen.\n");
   } else if (res < 0) {
      perror("fork()");   /* failure */
      exit(1);
   }

   handleFlow(in, out);  /* child */
   /* does not return */
   printf("This shouldn't happen.\n");
}

int handleArgs(int argc, char *argv[], int *port, int *localIntercept, 
                                                     int *fwIntercept) {
   int i;

   if (argc < 2) {
      return -1;
   }

   for (i=1; i<argc; i++) {
      if (argv[i][0] == '-') {
         int j = 1;
         while (argv[i][j]!='\0') {
            if (argv[i][j] == 'l') {
               *localIntercept = 1;
            } else if (argv[i][j] == 'f') {
               *fwIntercept = 1;
            } else {
               return -1;
            }
            j++;
         }
      } else {
         *port = atoi(argv[i]);
      }
   }
   return 0;
}

int bindServer() {
   int s;
   struct sockaddr_in addr;

   s = socket(AF_INET, SOCK_STREAM, 0);
   if (s < 0) {
      perror("socket()");
      exit(1);
   }

   addr.sin_family = AF_INET;
   addr.sin_addr.s_addr = INADDR_ANY;
   addr.sin_port = 0;

   if (bind(s, &addr, sizeof(addr)) < 0) {
      perror("bind()");
      exit(1);
   }

   if (listen(s, 5) < 0) {
      perror("listen()");
      exit(1);
   }

   return s;
}

void setupLocalIntercept(int s, int port) {
   printf("Configuring IPcept to intercept port %d\n", port);

   port = htons(port);

   if (setsockopt(s, SOL_IPCEPT, IPCEPT_INTERCEPT, &port, sizeof(int)) < 0) {
      perror("setsockopt()");
      printf("Is IPcept loaded?\n");
      exit(1);
   }
}

/*
void setupFirewallIntercept(int s, int port) {
   struct sockaddr_in addr;
   int len = sizeof(addr);

   printf("Configuring IP firewall to intercept port %d\n", port);

   if (getsockname(s, (struct sockaddr *) &addr, &len)<0) {
      perror("getsockname()");
      exit(1);
   }

   fwDestPort = port;
   fwProxyPort = ntohs(addr.sin_port);
   controlFirewall(IP_FW_APPEND_IN, fwDestPort, fwProxyPort, 1);
}
*/

void usage() {
   printf("Usage: transprox [-l] [-f] port\n");
}

main(int argc, char* argv[]) {
   int localIntercept = 0;
   int fwIntercept = 0;
   int port;
   int serverSocket;

   if ((getuid() != 0) && (geteuid() != 0)) {
      printf("You must be root to run this program\n");
      exit(1);
   }

   if (handleArgs(argc,argv, &port, &localIntercept, &fwIntercept) < 0) {
      usage();
      exit(1);
   }

   if ((localIntercept == 0) && (fwIntercept == 0)) {
      printf("You must use either -l or -f\n");
      exit(1);
   }

   serverSocket = bindServer();

/*   prepareForSignals();  */

   if (localIntercept) {
      setupLocalIntercept(serverSocket, port);
   }

   if (fwIntercept) {
/*      setupFirewallIntercept(serverSocket, port);  */
/*      printf("This is no longer supported"); */
      struct sockaddr_in name;
      int len;

      if (getsockname(serverSocket, (struct sockaddr *) &name, &len) < 0) {
         perror("getsockname()");
         exit(1);
      }

      printf("Local port is %d\n", ntohs(name.sin_port));
   }

   printf("Waiting for connections\n");
   while (1) {
      handleConnection(serverSocket, localIntercept);
   }
}
