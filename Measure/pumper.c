#include <signal.h>
#include <sys/time.h>
#include <unistd.h>
#include <stdlib.h>

#define BYTES_TO_PUMP 1024000*50

#define READ_SIZE 10240

#define min(a,b) ((a) < (b) ? (a) : (b))

long getTime() {
   struct timeval tv;
   gettimeofday(&tv, 0);
   return (((long) tv.tv_sec % 100L) * 1000000) + ((long) tv.tv_usec);
}

void writeNum(int s, long n) {
   write(s, (char *) &n, sizeof(n));
}

long readNum(s) {
   long n;
   char * buf = (char *) &n;
   int bytesRead = 0;

   while (bytesRead < sizeof(n)) {
      int res = read(s, buf, sizeof(n) - bytesRead);
      if (res < 0) {
         return -1;
      }
      bytesRead += res;
      buf += bytesRead;
   }
   return n;
}

void handleSignal(int signo) {
   printf("Ending on signal %d\n", signo);
   exit(0);
}

void doServerProt(int s, int argc, char *argv[]) {
   long bytesToGo = BYTES_TO_PUMP;
   int chunkSize = readNum(s);
   char buf[chunkSize];
   long delay = readNum(s);
   int i;

   for (i = 0; i < chunkSize; i++) {
      buf[i] = random();
   }

   printf("Starting to serve data (chunk=%d, delay=%ld).\n", chunkSize, delay);
   signal(SIGINT, handleSignal);
   signal(SIGTERM, handleSignal);

   write(s, buf, 1);
   while (bytesToGo > 0) {
//      long preTime = getTime();
      long sleepTime;

      int bytesWritten = write(s, buf, min(chunkSize, bytesToGo));
      if (bytesWritten <= 0) {
         printf("Closing on error or premature EOF\n");
         close(s);
         exit(1);
      }
      bytesToGo -= bytesWritten;
//printf("%ld bytes to go\n", bytesToGo);

//      sleepTime = delay - (getTime() - preTime);
sleepTime = delay;
      if (sleepTime > 0) {
//         printf("sleeping for %ld mics\n", sleepTime);
         usleep(sleepTime);
      } else {
//         printf("Warning, not sleeping\n");
      }
   }

   close(s);
   printf("Done sending data\n");

}

/* potential args: chunkSize (in bytes), delay (in usec) */
void doClientProt(int s, int argc, char *argv[]) {
   char buf[READ_SIZE];
   int chunkSize = 1024;
   int delay = 0;
   long bytesToGo = BYTES_TO_PUMP;
   struct timeval start;
   struct timeval end;

   if (argc > 0) {
      chunkSize = atoi(argv[0]);
   }

   if (argc > 1) {
      delay = atol(argv[1]);
   }

   printf("Chunk size is %d\n", chunkSize);
   printf("Delay is %ld\n", delay);

   writeNum(s, chunkSize);
   writeNum(s, delay);

   read(s, buf, 1);
   printf("Receiving data ...\n");

   gettimeofday(&start, 0);

   while (bytesToGo > 0) {
      int bytesReceived = read(s, buf, READ_SIZE);
      if (bytesReceived <= 0) {
         printf("Closing on error or premature EOF\n");
         close(s);
         exit(1);
      }
      bytesToGo -= bytesReceived;
//printf("%ld bytes to go\n", bytesToGo);
   }
   gettimeofday(&end, 0);

   printf("Finished.");
   printf("Start time was %ld.%06ld\n", start.tv_sec, start.tv_usec);
   printf("End time was %ld.%06ld\n", end.tv_sec, end.tv_usec);
}
