#include <netdb.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <signal.h>

/********************************************************************
 **                    code for the client                         **
 ********************************************************************/

extern void doClientProt(int s);

void doClient(char *hostname, int port) {
   struct hostent *he = gethostbyname(hostname);
   struct sockaddr_in addr;
   int s;

   if (he == NULL) {
      printf("Unknown host: %s\n", hostname);
      exit(1);
   }

   s = socket(AF_INET, SOCK_STREAM, 0);

   if (s < 0) {
      perror("socket()");
      exit(1);
   }

   addr.sin_family = AF_INET;
   addr.sin_port = htons(port);
   bcopy(he->h_addr, &(addr.sin_addr), he->h_length);

   if (connect(s, (struct sockaddr *) &addr, sizeof(addr)) < 0) {
      perror("connect()");
      exit(1);
   }

   doClientProt(s);
}

/********************************************************************
 **                    code for the server                         **
 ********************************************************************/

extern void doServerProt(int s);

void acceptClient(int serverSock) {
   struct sockaddr_in addr;
   int len = sizeof(addr);
   int clientSock;
   pid_t ret;

   clientSock = accept(serverSock, (struct sockaddr *) &addr, &len);
   if (clientSock < 0) {
      perror("accept()");
      exit(1);
   }

   ret = vfork();
   if (ret == 0) { /* client */
      doServerProt(clientSock);
      exit(0);
   } else if (ret < 0) {
      perror("vfork()");
      exit(1);
   } else {
      return;
   }
}

void childDied(int signo) {
   int status;
   wait(&status);
   return;
}

void doServer(int port) {
   int s;
   struct sockaddr_in addr;

   s = socket(AF_INET, SOCK_STREAM, 0);

   if (s < 0) {
      perror("socket()");
      exit(1);
   }

   addr.sin_family = AF_INET;
   addr.sin_port = htons(port);
   addr.sin_addr.s_addr = INADDR_ANY;

   if (bind(s, (struct sockaddr *) &addr, sizeof(addr)) < 0) {
      perror("bind()");
      exit(1);
   }

   if (listen(s, 5) < 0) {
      perror("listen()");
   }

   signal(SIGCHLD, childDied);

   while (1) {
      acceptClient(s);
   }
}

main(int argc, char *argv[]) {
   if (argc == 3) {  /* client */
      doClient(argv[1], atoi(argv[2]));
   } else if (argc == 2) { /* server */
      doServer(atoi(argv[1]));
   } else {
      printf("Usage: %s serverhost port\n", argv[0]);
      printf("               or\n");
      printf("       pingpong port\n");
   }
}
