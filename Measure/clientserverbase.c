#include <netdb.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <signal.h>

/********************************************************************
 **                    code for the client                         **
 ********************************************************************/

extern void doClientProt(int s, int argc, char *argv[]);

void doClient(char *hostname, int port, int argc, char *argv[]) {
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

   doClientProt(s, argc, argv);
}

/********************************************************************
 **                    code for the server                         **
 ********************************************************************/

extern void doServerProt(int s, int argc, char *argv[]);

void acceptClient(int serverSock, int argc, char *argv[]) {
   struct sockaddr_in addr;
   int len = sizeof(addr);
   int clientSock;
   pid_t ret;

   clientSock = accept(serverSock, (struct sockaddr *) &addr, &len);
   if (clientSock < 0) {
      perror("accept()");
      exit(1);
   }

   ret = fork();
   if (ret == 0) { /* client */
printf("client closing %d\n", serverSock);
      close(serverSock);
      doServerProt(clientSock, argc, argv);
      exit(0);
   } else if (ret < 0) {
      perror("vfork()");
      exit(1);
   } else {  /* server */
printf("server closing %d\n", clientSock);
      close(clientSock);
      return;
   }
}

void childDied(int signo) {
   int status;
   wait(&status);
   return;
}

void doServer(int port, int argc, char *argv[]) {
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
      acceptClient(s, argc, argv);
   }
}

usage(char *progname) {
   printf("Usage: %s -c serverhost port [client-args]\n", progname);
   printf("               or\n");
   printf("       %s -s port [server-args]\n", progname);
}

main(int argc, char *argv[]) {
   if (argc < 3) {
      usage(argv[0]);
      exit(1);
   }

   if (strcmp(argv[1], "-c") == 0) {            /* client */
      doClient(argv[2], atoi(argv[3]), argc-4, argv+4);
   } else if (strcmp(argv[1], "-s") == 0) {       /* server */
      doServer(atoi(argv[2]), argc-3, argv+3);
   } else {
      usage(argv[0]);
      exit(1);
   }
}
