#include <signal.h>
#include <sys/time.h>
#include <unistd.h>

#define BUFFER_SIZE 10240/2
#define BYTES_TO_PUMP (BUFFER_SIZE * 1000)

#define min(a,b) ((a) < (b) ? (a) : (b))

long getTime() {
   struct timeval tv;
   gettimeofday(&tv, 0);
   return ((long) tv.tv_sec * 1000L) + ((long) tv.tv_usec / 1000L);
}

void handleSignal(int signo) {
   printf("End time: %ld\n", getTime());
   exit(0);
}

/* potential args: chunkSize (in bytes), delay (in msec) */
void doClientProt(int s, int argc, char *argv[]) {
   char buf[BUFFER_SIZE];
   long bytesToGo = BYTES_TO_PUMP;
   long delay = 0;
   int chunkSize = BUFFER_SIZE;
   int i;

   for (i = 0; i < BUFFER_SIZE; i++) {
      buf[i]='a' + i;
   }

   printf("Start time: %ld\n", getTime());
   signal(SIGINT, handleSignal);
   signal(SIGTERM, handleSignal);

   if (argc > 0) {
      chunkSize = atoi(argv[0]);
   }

   if (argc > 1) {
      delay = atol(argv[1]) * 1000;
   }

   if (argc > 2) {
      bytesToGo = atol(argv[2]);
   }

printf("chunkSize is %d, delay is %ld\n",chunkSize, delay);

   write(s, buf, 1);
   while (bytesToGo > 0) {
      int bytesWritten = write(s, buf, min(chunkSize, bytesToGo));
      if (bytesWritten <= 0) {
         printf("Closing on error or premature EOF\n");
         close(s);
         exit(1);
      }
      bytesToGo -= bytesWritten;
//printf("%ld bytes to go\n", bytesToGo);

      if (delay > 0) {
         usleep(delay);
      }
   }

   close(s);
   printf("Start time: %ld\n", getTime());

}

void doServerProt(int s, int argc, char *argv[]) {
   char buf[BUFFER_SIZE];
   long bytesToGo = BYTES_TO_PUMP;
   struct timeval start;
   struct timeval end;
   double totalTime;

   printf("Server protocol starting\n");
   printf("Start time: %ld\n", getTime());

   read(s, buf, 1);
   gettimeofday(&start, 0);
   while (bytesToGo > 0) {
      int bytesReceived = read(s, buf, min(bytesToGo, BUFFER_SIZE));
      if (bytesReceived <= 0) {
         printf("Closing on error or premature EOF\n");
         printf("End time: %ld\n", getTime());
         close(s);
         exit(1);
      }
      bytesToGo -= bytesReceived;
//printf("%ld bytes to go\n", bytesToGo);
   }
   gettimeofday(&end, 0);

   printf("End time: %ld\n", getTime());
   printf("Start time was %ld %ld\n", start.tv_sec, start.tv_usec);
   printf("End time was %ld %ld\n", end.tv_sec, end.tv_usec);
   totalTime = (double) (end.tv_sec - start.tv_sec) + 
                (((double) end.tv_usec - start.tv_usec) / 1000000);
   printf("Transported %ld bytes over %lf seconds", 
          (long) BYTES_TO_PUMP, totalTime);
   printf("Throughput was %lf Kbytes/sec\n", 
                               (BYTES_TO_PUMP / totalTime) / 1024);

}
