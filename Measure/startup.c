#include <sys/time.h>
#include <unistd.h>

#include <sys/types.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <netdb.h>

main(int argc, char *argv[]) {
   int s;
   struct sockaddr_in sa;
   int p;
   char buf[100];
   struct hostent *he;

   struct timeval start;
   struct timeval end;
   long splitTime;

   if (argc < 2) {
      printf("%s: host\n", argv[0]);
      exit(1);
   }

   s = socket(AF_INET, SOCK_STREAM, 0);

   if (s < 0) {
      perror("socket()");
      exit(1);
   }

   he = gethostbyname(argv[1]);

   if (he == NULL) {
      printf("Host not found\n");
      exit(1);
   }

   sa.sin_family = AF_INET;
   sa.sin_port = htons(atoi(argv[2]));
   bcopy(he->h_addr, &(sa.sin_addr), he->h_length);

   gettimeofday(&start, 0);

   if (connect(s, (struct sockaddr *) &sa, sizeof(sa)) < 0) {
      perror("connect");
      exit(1);
   }

   gettimeofday(&end, 0);

   splitTime = ((end.tv_sec - start.tv_sec) * 1000000) +
               end.tv_usec - start.tv_usec;

   printf("Connect started at %ld.%06ld\n", start.tv_sec, start.tv_usec);
   printf("Connect took %ld usec\n", splitTime);

   sleep(5);

   close(s);
}
